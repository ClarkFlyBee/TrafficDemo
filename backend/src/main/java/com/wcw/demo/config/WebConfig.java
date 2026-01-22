package com.wcw.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    public WebConfig() { System.out.println("WebConfig loaded"); }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // 允许访问的接口形式
                .allowedOrigins("*")               // 允许的来源
                .allowedMethods("*")               // 允许的 HTTP 方法
                .allowedHeaders("*");              // 允许的请求头
    }
}
