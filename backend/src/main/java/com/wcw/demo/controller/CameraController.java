package com.wcw.demo.controller;

import com.wcw.demo.common.ApiResponse;
import com.wcw.demo.service.DataService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/camera")
public class CameraController {
    private final DataService service;
    public CameraController(DataService service) {
        this.service = service;
    }

    @PostMapping("/upload")
    public ApiResponse<Integer> upload(@RequestParam MultipartFile file) throws Exception {
        int n = service.uploadCamera(file);
        return ApiResponse.success(n);
    }
}
