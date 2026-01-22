package com.wcw.demo.mapper;

import com.wcw.demo.model.Camera;
import com.wcw.demo.model.TrafficCounts;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TrafficCountsMapper {
    @Insert("INSERT INTO traffic_counts(camera_id, ts, side, vehicle_cnt)" +
    "VALUES(#{cameraId}, #{ts}, #{side}, #{vehicleCnt})")
    void insert(TrafficCounts trafficCounts);

    @Select("SELECT traffic_counts.id, traffic_counts.camera_id as cameraId, camera.name AS cameraName, ts, traffic_counts.side, vehicle_cnt as vehicleCnt " +
            "FROM traffic_counts " +
            "JOIN camera ON camera.id = traffic_counts.camera_id;")
    List<TrafficCounts> findAll();

    List<TrafficCounts> findByOptions(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("loc") String loc);
}