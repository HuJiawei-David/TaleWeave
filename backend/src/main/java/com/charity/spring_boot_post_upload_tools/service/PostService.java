// PostService.java
package com.charity.spring_boot_post_upload_tools.service;

import com.charity.spring_boot_post_upload_tools.exception.ServiceException;
import com.charity.spring_boot_post_upload_tools.model.Post;
import com.charity.spring_boot_post_upload_tools.repository.PostRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private GridFsTemplate gridFsTemplate;

    /**
     * 获取所有帖子
     */
    public List<Post> getAllPost() {
        return postRepository.findAll();
    }

    /**
     * 上传帖子，包括标题、描述和音频文件
     */
    public Post uploadPost(String title, String description, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ServiceException("File is empty");
        }

        // 存储文件到 GridFS
        ObjectId fileId = gridFsTemplate.store(
                file.getInputStream(),
                file.getOriginalFilename(),
                file.getContentType()
        );

        // 创建帖子并存储到数据库
        Post newPost = new Post();
        newPost.setTitle(title);
        newPost.setDescription(description);
        newPost.setAudioFileId(fileId.toString());

        return postRepository.save(newPost);
    }


    /**
     * 根据ID获取帖子
     */
    public Post getPostById(String id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Post not found"));
    }
}
