package com.parking.service;

import com.parking.model.ParkingTicket;
import com.parking.model.VehicleType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 停车费用计算服务
 */
@Service
public class FeeCalculatorService {

    // 费用常量
    private static final BigDecimal BASE_FEE = new BigDecimal("5.00");  // 前2小时基础费用
    private static final BigDecimal HOURLY_FEE = new BigDecimal("3.00"); // 每小时费用
    private static final BigDecimal MAX_DAILY_FEE = new BigDecimal("50.00"); // 每日最高费用
    private static final int FREE_MINUTES = 15; // 免费时间（分钟）
    private static final int BASE_HOURS = 2; // 基础费用包含的小时数

    /**
     * 计算停车费用
     * 
     * @param ticket 停车票
     * @return 停车费用
     */
    public BigDecimal calculateFee(ParkingTicket ticket) {
        if (ticket.getEntryTime() == null) {
            throw new IllegalArgumentException("进入时间不能为空");
        }

        LocalDateTime exitTime = ticket.getExitTime() != null ? 
            ticket.getExitTime() : LocalDateTime.now();

        return calculateFee(ticket.getEntryTime(), exitTime, ticket.getVehicleType());
    }

    /**
     * 计算停车费用
     * 
     * @param entryTime 进入时间
     * @param exitTime 离开时间
     * @param vehicleType 车辆类型
     * @return 停车费用
     */
    public BigDecimal calculateFee(LocalDateTime entryTime, LocalDateTime exitTime, VehicleType vehicleType) {
        if (entryTime == null || exitTime == null) {
            throw new IllegalArgumentException("进入时间和离开时间不能为空");
        }

        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException("离开时间不能早于进入时间");
        }

        Duration duration = Duration.between(entryTime, exitTime);
        long totalMinutes = duration.toMinutes();

        // 免费时间内不收费
        if (totalMinutes <= FREE_MINUTES) {
            return BigDecimal.ZERO;
        }

        // 计算总小时数（不足1小时按1小时计算）
        long totalHours = (totalMinutes + 59) / 60; // 向上取整

        BigDecimal fee;

        if (totalHours <= BASE_HOURS) {
            // 基础费用时间内
            fee = BASE_FEE;
        } else {
            // 超过基础时间，计算额外费用
            long extraHours = totalHours - BASE_HOURS;
            BigDecimal extraFee = HOURLY_FEE.multiply(new BigDecimal(extraHours));
            fee = BASE_FEE.add(extraFee);
        }

        // 应用车辆类型折扣
        fee = applyVehicleTypeDiscount(fee, vehicleType);

        // 不超过每日最高费用
        if (fee.compareTo(MAX_DAILY_FEE) > 0) {
            fee = MAX_DAILY_FEE;
        }

        return fee;
    }

    /**
     * 应用车辆类型折扣
     * 
     * @param baseFee 基础费用
     * @param vehicleType 车辆类型
     * @return 折扣后费用
     */
    private BigDecimal applyVehicleTypeDiscount(BigDecimal baseFee, VehicleType vehicleType) {
        switch (vehicleType) {
            case MOTORCYCLE:
                // 摩托车8折
                return baseFee.multiply(new BigDecimal("0.8"));
            case CAR:
                // 汽车无折扣
                return baseFee;
            case TRUCK:
                // 卡车1.5倍费用
                return baseFee.multiply(new BigDecimal("1.5"));
            default:
                return baseFee;
        }
    }

    /**
     * 预估停车费用
     * 
     * @param entryTime 进入时间
     * @param estimatedHours 预估停车小时数
     * @param vehicleType 车辆类型
     * @return 预估费用
     */
    public BigDecimal estimateFee(LocalDateTime entryTime, int estimatedHours, VehicleType vehicleType) {
        LocalDateTime estimatedExitTime = entryTime.plusHours(estimatedHours);
        return calculateFee(entryTime, estimatedExitTime, vehicleType);
    }

    /**
     * 获取费用计算规则说明
     * 
     * @return 费用规则说明
     */
    public String getFeeRules() {
        return String.format(
            "停车费用计算规则：\n" +
            "1. 免费时间：%d分钟内免费\n" +
            "2. 基础费用：前%d小时收费%.2f元\n" +
            "3. 超时费用：每小时%.2f元\n" +
            "4. 每日最高：%.2f元\n" +
            "5. 车辆折扣：摩托车8折，汽车无折扣，卡车1.5倍",
            FREE_MINUTES, BASE_HOURS, BASE_FEE, HOURLY_FEE, MAX_DAILY_FEE
        );
    }
}