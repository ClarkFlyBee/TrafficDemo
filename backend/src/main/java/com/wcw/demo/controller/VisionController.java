package com.wcw.demo.controller;

import com.wcw.demo.service.VisionService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/vision")
public class VisionController {

    @Resource
    private VisionService visionService;

    // 1. 支持 url 参数
    @GetMapping("/describe")
    public String describe(@RequestParam String imageUrl,
                           @RequestParam(defaultValue = "描述这张图片") String prompt){
        return visionService.describeImage(imageUrl, prompt, true);
    }

    // 2. 支持 multipart/form-data 上传
    @PostMapping("/describe")
    public String describeByFile(@RequestParam MultipartFile image,
                                 @RequestParam(defaultValue = "描述这张图片") String prompt) {
        try {
            // 把文件转 base64
            String base64 = java.util.Base64.getEncoder()
                    .encodeToString(image.getBytes());
            // 拼成 data:image/png;base64,xxx 格式
            String dataUrl = "data:" + image.getContentType() + ";base64," + base64;
            return visionService.describeImage(dataUrl, prompt, false);
        } catch (Exception e) {
            throw new RuntimeException("图片处理失败", e);
        }
    }

}
