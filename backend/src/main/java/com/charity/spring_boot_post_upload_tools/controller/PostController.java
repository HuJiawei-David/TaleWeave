// PostController.java
package com.charity.spring_boot_post_upload_tools.controller;

import com.charity.spring_boot_post_upload_tools.exception.ServiceException;
import com.charity.spring_boot_post_upload_tools.model.Post;
import com.charity.spring_boot_post_upload_tools.service.PostService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import com.mongodb.client.gridfs.model.GridFSFile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/post")
@CrossOrigin(origins = "*")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    /**
     * 上传新的帖子，包括标题、描述和音频文件
     */
    @PostMapping("/upload")
    public ResponseEntity<String> uploadNewPost(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("file") MultipartFile file) {
        try {
            postService.uploadPost(title, description, file);
            return ResponseEntity.status(HttpStatus.CREATED).body("Post uploaded successfully");
        } catch (ServiceException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Failed to upload post: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error: " + e.getMessage());
        }
    }

    /**
     * 根据帖子ID获取音频文件
     */
    @GetMapping("/audio/{id}")
    public ResponseEntity<InputStreamResource> getAudioFile(@PathVariable String id) {
        try {
            Post post = postService.getPostById(id);
            String audioFileId = post.getAudioFileId();

            // 查找文件
            GridFSFile file = gridFsTemplate.findOne(new Query(Criteria.where("_id").is(audioFileId)));

            if (file == null) {
                throw new ServiceException("Audio file not found");
            }

            // 获取文件内容
            GridFsResource resource = gridFsTemplate.getResource(file);

            // 确保返回的内容类型匹配
            MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
            if (resource.getContentType() != null) {
                mediaType = MediaType.parseMediaType(resource.getContentType());
            }

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header("Content-Disposition", "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(new InputStreamResource(resource.getInputStream()));
        } catch (IOException e) {
            throw new ServiceException("Error retrieving audio file: " + e.getMessage());
        }
    }

}
