package com.wcw.demo.service;

import com.wcw.demo.model.ImageMeta;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImageService {

    String upload(MultipartFile file, List<String> tags) throws Exception;
    void delete(String id);
    void download(String id, HttpServletResponse response) throws Exception;
    List<ImageMeta> list();

}
