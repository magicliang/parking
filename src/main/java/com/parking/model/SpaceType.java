package com.parking.model;

/**
 * 停车位类型枚举
 */
public enum SpaceType {
    COMPACT("紧凑型"),
    REGULAR("标准型"),
    LARGE("大型");

    private final String description;

    SpaceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}