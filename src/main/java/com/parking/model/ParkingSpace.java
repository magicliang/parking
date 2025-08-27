package com.parking.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Objects;

/**
 * 停车位实体类
 */
@Entity
@Table(name = "parking_space")
public class ParkingSpace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "停车位编号不能为空")
    @Column(name = "space_number", unique = true, nullable = false)
    private String spaceNumber;

    @NotNull(message = "停车位类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "space_type", nullable = false)
    private SpaceType spaceType;

    @NotNull(message = "停车位状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SpaceStatus status;

    // 默认构造函数
    public ParkingSpace() {
        this.status = SpaceStatus.AVAILABLE;
    }

    // 构造函数
    public ParkingSpace(String spaceNumber, SpaceType spaceType) {
        this.spaceNumber = spaceNumber;
        this.spaceType = spaceType;
        this.status = SpaceStatus.AVAILABLE;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public SpaceStatus getStatus() {
        return status;
    }

    public void setStatus(SpaceStatus status) {
        this.status = status;
    }

    // 业务方法
    public boolean isAvailable() {
        return SpaceStatus.AVAILABLE.equals(this.status);
    }

    public void occupy() {
        this.status = SpaceStatus.OCCUPIED;
    }

    public void release() {
        this.status = SpaceStatus.AVAILABLE;
    }

    public boolean canAccommodate(VehicleType vehicleType) {
        SpaceType requiredType = vehicleType.getRequiredSpaceType();
        
        // 大型停车位可以停放所有车辆
        if (this.spaceType == SpaceType.LARGE) {
            return true;
        }
        
        // 标准停车位可以停放摩托车和汽车
        if (this.spaceType == SpaceType.REGULAR) {
            return requiredType == SpaceType.COMPACT || requiredType == SpaceType.REGULAR;
        }
        
        // 紧凑型停车位只能停放摩托车
        return this.spaceType == SpaceType.COMPACT && requiredType == SpaceType.COMPACT;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParkingSpace that = (ParkingSpace) o;
        return Objects.equals(id, that.id) && Objects.equals(spaceNumber, that.spaceNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, spaceNumber);
    }

    @Override
    public String toString() {
        return "ParkingSpace{" +
                "id=" + id +
                ", spaceNumber='" + spaceNumber + '\'' +
                ", spaceType=" + spaceType +
                ", status=" + status +
                '}';
    }
}