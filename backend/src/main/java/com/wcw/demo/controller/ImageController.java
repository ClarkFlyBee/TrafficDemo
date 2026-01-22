package com.wcw.demo.controller;

import com.wcw.demo.model.ImageMeta;
import com.wcw.demo.service.ImageService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/images")
public class ImageController {
    private final ImageService imageService;

    // 使用构造函数注入
    public ImageController(ImageService imageService){
        this.imageService = imageService;
    }

    @PostMapping
    public Map<String, String> upload(@RequestParam MultipartFile file, @RequestParam(defaultValue = "") List<String> tags) throws Exception {
        String id = imageService.upload(file, tags);
        return Map.of("id", id);
    }

    @GetMapping
    public List<ImageMeta> list(){
        return imageService.list();
    }

    @GetMapping("/{id}")
    public void download(@PathVariable String id, HttpServletResponse response) throws Exception {
        imageService.download(id, response);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) throws Exception {
        imageService.delete(id);
    }

}
