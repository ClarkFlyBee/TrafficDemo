package com.wcw.demo.controller;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wcw.demo.common.ApiResponse;
import com.wcw.demo.model.TrafficCounts;
import com.wcw.demo.service.DataService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/traffic-counts")
public class TrafficCountsController {
    private final DataService service;
    public TrafficCountsController(DataService service) {
        this.service = service;
    }

    @PostMapping("/upload")
    public ApiResponse<Integer> upload(@RequestPart MultipartFile file) throws Exception {
        int n = service.uploadTrafficCounts(file);
        return ApiResponse.success(n);
    }

    @PostMapping("/upload-batch")
    public ApiResponse<Integer> uploadBatch(@RequestPart MultipartFile[] files) throws Exception {
        int n = service.uploadTrafficCountsBatch(files);
        return ApiResponse.success(n);
    }

    @GetMapping("/download")
    public ApiResponse<List<TrafficCounts>> downloadTrafficCounts(@RequestParam(required = false)
                                                                  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)LocalDateTime start,
                                                         @RequestParam(required = false)
                                                                  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)LocalDateTime end,
                                                         @RequestParam(required = false) String location) throws Exception {
        // return ApiResponse.success(service.downloadTrafficCounts());
        return ApiResponse.success(service.downloadTrafficCountsByOptions(start, end, location));
        // return ApiResponse.success(service.downloadTrafficCountsBetweenDatetime(start, end).size());
    }
}
