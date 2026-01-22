package com.wcw.demo.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioConfig {
    @Bean
    // 构造 Minio 对象
    public MinioClient minioClient(@Value("${minio.endpoint}") String endpoint,
                                   @Value("${minio.accessKey}") String ak,
                                   @Value("${minio.secretKey}") String sk) {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(ak, sk)
                .build();
    }

    @Bean
    // 初始化 Bucket
    public CommandLineRunner initBucket(MinioClient minioClient, @Value("${minio.bucket}") String bucket) {
        return args -> {
            // 检查是否存在 Bucket
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucket).build());
            // 如果不存在，创建一下
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                System.out.println("Bucket Make success.");
                System.out.println("Bucket " + bucket + " is created.");
            }
        };
    }
}
