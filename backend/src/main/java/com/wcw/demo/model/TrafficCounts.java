package com.wcw.demo.model;

import java.time.LocalDateTime;

public class TrafficCounts {
    private Long id;
    private Long cameraId;
    private String cameraName;
    private Double latitude;
    private Double longitude;
    private LocalDateTime ts;
    private String side;   // inbound outbound
    private Integer vehicleCnt;

    public TrafficCounts(){}
    public TrafficCounts(Long cameraId, LocalDateTime ts, String side, Integer vehicleCnt) {
        this.cameraId = cameraId;
        this.ts = ts;
        this.side = side;
        this.vehicleCnt = vehicleCnt;
    }
    public TrafficCounts(Long id, Long cameraId, String cameraName, Double latitude, Double longitude, LocalDateTime ts, String side, Integer vehicleCnt) {
        this.id = id;
        this.cameraId = cameraId;
        this.cameraName = cameraName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.ts = ts;
        this.side = side;
        this.vehicleCnt = vehicleCnt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCameraId() {
        return cameraId;
    }

    public void setCameraId(Long cameraId) {
        this.cameraId = cameraId;
    }

    public LocalDateTime getTs() {
        return ts;
    }

    public void setTs(LocalDateTime ts) {
        this.ts = ts;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public Integer getVehicleCnt() {
        return vehicleCnt;
    }

    public void setVehicleCnt(Integer vehicleCnt) {
        this.vehicleCnt = vehicleCnt;
    }

    public String getCameraName() {
        return cameraName;
    }

    public void setCameraName(String cameraName) {
        this.cameraName = cameraName;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}
