package com.wcw.demo.model.dto;

import java.time.LocalDateTime;

// 流量表，与 Python 清洗后的数据对接
public class TrafficCountsDto {
    private String cameraName;
    private LocalDateTime ts;
    private String side;
    private Integer cnt;

    public String getCameraName() {
        return cameraName;
    }

    public void setCameraName(String cameraName) {
        this.cameraName = cameraName;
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

    public Integer getCnt() {
        return cnt;
    }

    public void setCnt(Integer cnt) {
        this.cnt = cnt;
    }
}
