package com.wcw.demo.repository;

import com.wcw.demo.model.ImageMeta;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ImageMetaRespository extends MongoRepository<ImageMeta, String> {
    // 继承 MongoRepository<实体类, ID>
    // 自动实现 CRUD 操作
    // 简化查询开发
    // 支持分页和排序
    // 减少样板代码
}
