package com.wcw.demo.service.impl;

import com.wcw.demo.model.ImageMeta;
import com.wcw.demo.repository.ImageMetaRespository;
import com.wcw.demo.service.ImageService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.*;
import jakarta.servlet.http.HttpServletResponse;
import org.simpleframework.xml.core.Validate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.ErrorResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.UUID;

@Service
public class ImageServiceImpl implements ImageService {

    private final MinioClient minioClient;
    private final ImageMetaRespository imageMetaRespository;
    @Value("${minio.bucket}") private String bucket;

    // 手动创建构造函数
    public ImageServiceImpl(MinioClient minioClient, ImageMetaRespository imageMetaRespository) {
        this.minioClient = minioClient;
        this.imageMetaRespository = imageMetaRespository;
    }

    @Override
    public String upload(MultipartFile file, List<String> tags) throws Exception{
        String fileName = UUID.randomUUID().toString() + "." + file.getOriginalFilename();
        minioClient.putObject(
                PutObjectArgs
                        .builder()
                        .bucket(bucket)
                        .object(fileName)
                        .stream(file.getInputStream(),
                                file.getSize(),
                                -1)
                        .contentType(file.getContentType())
                        .build());
        ImageMeta imageMeta = new ImageMeta();
        imageMeta.setBucket(bucket);
        imageMeta.setFileName(fileName);
        imageMeta.setTags(tags);
        imageMeta.setSize(file.getSize());
        return imageMetaRespository.save(imageMeta).getId();
    }

    @Override
    public void delete(String id) {
        ImageMeta imageMeta = imageMetaRespository.findById(id).orElseThrow();
        try{
            minioClient.removeObject(
                    RemoveObjectArgs
                            .builder()
                            .bucket(imageMeta.getBucket())
                            .object(imageMeta.getFileName())
                            .build());
        } catch (ErrorResponseException e) {
            if (!"NoSuchKey".equals(e.errorResponse().code())){
                throw new RuntimeException("MinIO 删除对象失败", e);
            }
        } catch (InsufficientDataException | InternalException | InvalidKeyException | InvalidResponseException |
                 IOException | NoSuchAlgorithmException | ServerException | XmlParserException e) {
            throw new RuntimeException("MinIO 操作异常", e);
        }
        imageMetaRespository.delete(imageMeta);
    }

    @Override
    public void download(String id, HttpServletResponse response) throws Exception{
        ImageMeta imageMeta = imageMetaRespository.findById(id).orElseThrow();
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"" + imageMeta.getFileName() + "\"");
        try (InputStream inputStream = minioClient.getObject(
                GetObjectArgs
                        .builder()
                        .bucket(imageMeta.getBucket())
                        .object(imageMeta.getFileName())
                        .build())) {
            inputStream.transferTo(response.getOutputStream());
        }
    }

    @Override
    public List<ImageMeta> list(){
        return imageMetaRespository.findAll();
    }

}
