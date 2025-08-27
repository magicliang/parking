package com.parking.model;

/**
 * 停车位状态枚举
 */
public enum SpaceStatus {
    AVAILABLE("可用"),
    OCCUPIED("已占用"),
    MAINTENANCE("维护中");

    private final String description;

    SpaceStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}