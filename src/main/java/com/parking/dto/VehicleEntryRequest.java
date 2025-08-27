package com.parking.dto;

import com.parking.model.VehicleType;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 车辆进入请求DTO
 */
public class VehicleEntryRequest {

    @NotBlank(message = "车牌号不能为空")
    private String licensePlate;

    @NotNull(message = "车辆类型不能为空")
    private VehicleType vehicleType;

    // 默认构造函数
    public VehicleEntryRequest() {
    }

    // 构造函数
    public VehicleEntryRequest(String licensePlate, VehicleType vehicleType) {
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
    }

    // Getters and Setters
    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    @Override
    public String toString() {
        return "VehicleEntryRequest{" +
                "licensePlate='" + licensePlate + '\'' +
                ", vehicleType=" + vehicleType +
                '}';
    }
}