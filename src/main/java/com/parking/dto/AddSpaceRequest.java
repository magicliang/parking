package com.parking.dto;

import com.parking.model.SpaceType;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 添加停车位请求DTO
 */
public class AddSpaceRequest {

    @NotBlank(message = "停车位编号不能为空")
    private String spaceNumber;

    @NotNull(message = "停车位类型不能为空")
    private SpaceType spaceType;

    // 默认构造函数
    public AddSpaceRequest() {
    }

    // 构造函数
    public AddSpaceRequest(String spaceNumber, SpaceType spaceType) {
        this.spaceNumber = spaceNumber;
        this.spaceType = spaceType;
    }

    // Getters and Setters
    public String getSpaceNumber() {
        return spaceNumber;
    }

    public void setSpaceNumber(String spaceNumber) {
        this.spaceNumber = spaceNumber;
    }

    public SpaceType getSpaceType() {
        return spaceType;
    }

    public void setSpaceType(SpaceType spaceType) {
        this.spaceType = spaceType;
    }

    @Override
    public String toString() {
        return "AddSpaceRequest{" +
                "spaceNumber='" + spaceNumber + '\'' +
                ", spaceType=" + spaceType +
                '}';
    }
}