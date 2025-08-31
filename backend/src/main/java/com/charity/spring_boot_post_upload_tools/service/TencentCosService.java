package com.charity.spring_boot_post_upload_tools.service;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.region.Region;
import org.springframework.beans.factory.annotation.Value; // 导入 @Value
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Objects;

@Service
public class TencentCosService {

    // 使用 @Value 注解从 application.properties 读取配置
    @Value("${tencent.cos.secretId}")
    private String secretId;

    @Value("${tencent.cos.secretKey}")
    private String secretKey;

    @Value("${tencent.cos.bucketName}")
    private String bucketName;

    @Value("${tencent.cos.regionName}")
    private String regionName;

    private COSClient initCosClient() {
        COSCredentials cred = new BasicCOSCredentials(secretId, secretKey);
        ClientConfig clientConfig = new ClientConfig(new Region(regionName));
        return new COSClient(cred, clientConfig);
    }

    public String uploadFile(MultipartFile file) throws IOException, CosClientException {
        COSClient cosClient = initCosClient();
        String fileUrl = "";

        File convertedFile = convertMultiPartToFile(file);
        String key = "uploads/" + System.currentTimeMillis() + "_" + file.getOriginalFilename();

        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, key, convertedFile);
            PutObjectResult putObjectResult = cosClient.putObject(putObjectRequest);

            fileUrl = "https://" + bucketName + ".cos." + regionName + ".myqcloud.com/" + key;
        } catch (CosClientException e) {
            throw e;
        } finally {
            convertedFile.delete();
            cosClient.shutdown();
        }

        return fileUrl;
    }

    private File convertMultiPartToFile(MultipartFile file) throws IOException {
        String originalFilename = Objects.requireNonNull(file.getOriginalFilename());
        String[] filenameParts = originalFilename.split("\\.");
        String prefix = filenameParts[0];
        String suffix = "." + filenameParts[filenameParts.length - 1];
        File convFile = File.createTempFile(prefix + "_", suffix);
        FileOutputStream fos = new FileOutputStream(convFile);
        fos.write(file.getBytes());
        fos.close();
        return convFile;
    }
}
