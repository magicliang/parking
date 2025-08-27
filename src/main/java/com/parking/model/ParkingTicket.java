package com.parking.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 停车票实体类
 */
@Entity
@Table(name = "parking_ticket")
public class ParkingTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ticketId;

    @NotBlank(message = "车牌号不能为空")
    @Column(name = "license_plate", nullable = false)
    private String licensePlate;

    @NotNull(message = "停车位ID不能为空")
    @Column(name = "space_id", nullable = false)
    private Long spaceId;

    @NotNull(message = "进入时间不能为空")
    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;

    @Column(name = "exit_time")
    private LocalDateTime exitTime;

    @Column(name = "fee", precision = 10, scale = 2)
    private BigDecimal fee;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false)
    private VehicleType vehicleType;

    // 默认构造函数
    public ParkingTicket() {
    }

    // 构造函数
    public ParkingTicket(String licensePlate, Long spaceId, VehicleType vehicleType) {
        this.licensePlate = licensePlate;
        this.spaceId = spaceId;
        this.vehicleType = vehicleType;
        this.entryTime = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public Long getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(Long spaceId) {
        this.spaceId = spaceId;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    // 业务方法
    public boolean isActive() {
        return exitTime == null;
    }

    public void checkout(BigDecimal calculatedFee) {
        this.exitTime = LocalDateTime.now();
        this.fee = calculatedFee;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParkingTicket that = (ParkingTicket) o;
        return Objects.equals(ticketId, that.ticketId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ticketId);
    }

    @Override
    public String toString() {
        return "ParkingTicket{" +
                "ticketId=" + ticketId +
                ", licensePlate='" + licensePlate + '\'' +
                ", spaceId=" + spaceId +
                ", entryTime=" + entryTime +
                ", exitTime=" + exitTime +
                ", fee=" + fee +
                ", vehicleType=" + vehicleType +
                '}';
    }
}