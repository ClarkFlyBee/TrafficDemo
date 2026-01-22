package com.wcw.demo.mapper;

import com.wcw.demo.model.Camera;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CameraMapper {
    @Insert("INSERT INTO camera(name, latitude, longitude, direction, side)" +
    "VALUES(#{name}, #{latitude}, #{longitude}, #{direction}, #{side})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Camera camera);

    @Select("SELECT id, name, camera.latitude, camera.longitude, camera.direction, side FROM camera WHERE name = #{name}")
    Camera findByName(String name);

    @Select("SELECT id, name, camera.latitude, camera.longitude, camera.direction, camera.side FROM camera")
    List<Camera> findAll();
}
