package com.wcw.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/predict")
public class TestController {
    @GetMapping()
    public List<Prediction> predict(@RequestParam(defaultValue = "road1") String roadId) throws Exception {
        Random random = new Random();
        return List.of(
                new Prediction(LocalDateTime.now().minusMinutes(15), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(14), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(13), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(12), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(11), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(10), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(9), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(8), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(7), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(6), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(5), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(4), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(3), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(2), random.nextInt(20)),
                new Prediction(LocalDateTime.now().minusMinutes(1), random.nextInt(20)),
                new Prediction(LocalDateTime.now(), 16)
        );
    }

    public record Prediction(LocalDateTime time, int value){}
}
