package com.parking.model;

/**
 * 车辆类型枚举
 */
public enum VehicleType {
    MOTORCYCLE("摩托车"),
    CAR("汽车"),
    TRUCK("卡车");

    private final String description;

    VehicleType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据车辆类型获取适合的停车位类型
     */
    public SpaceType getRequiredSpaceType() {
        switch (this) {
            case MOTORCYCLE:
                return SpaceType.COMPACT;
            case CAR:
                return SpaceType.REGULAR;
            case TRUCK:
                return SpaceType.LARGE;
            default:
                return SpaceType.REGULAR;
        }
    }
}