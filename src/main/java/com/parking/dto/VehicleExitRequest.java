package com.parking.dto;

import javax.validation.constraints.NotBlank;

/**
 * 车辆离开请求DTO
 */
public class VehicleExitRequest {

    @NotBlank(message = "车牌号不能为空")
    private String licensePlate;

    // 默认构造函数
    public VehicleExitRequest() {
    }

    // 构造函数
    public VehicleExitRequest(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    // Getters and Setters
    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    @Override
    public String toString() {
        return "VehicleExitRequest{" +
                "licensePlate='" + licensePlate + '\'' +
                '}';
    }
}