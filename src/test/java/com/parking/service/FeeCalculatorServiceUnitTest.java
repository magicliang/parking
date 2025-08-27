package com.parking.service;

import com.parking.model.ParkingTicket;
import com.parking.model.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 费用计算服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("费用计算服务单元测试")
class FeeCalculatorServiceUnitTest {

    @InjectMocks
    private FeeCalculatorService feeCalculatorService;

    private LocalDateTime baseTime;

    @BeforeEach
    void setUp() {
        baseTime = LocalDateTime.of(2023, 12, 1, 10, 0, 0);
    }

    @Test
    @DisplayName("免费时间内停车不收费")
    void testFreeParking() {
        // 停车10分钟
        LocalDateTime exitTime = baseTime.plusMinutes(10);
        BigDecimal fee = feeCalculatorService.calculateFee(baseTime, exitTime, VehicleType.CAR);
        
        assertEquals(BigDecimal.ZERO, fee);
    }

    @Test
    @DisplayName("基础费用时间内停车")
    void testBaseFeeParking() {
        // 停车1小时
        LocalDateTime exitTime = baseTime.plusHours(1);
        BigDecimal fee = feeCalculatorService.calculateFee(baseTime, exitTime, VehicleType.CAR);
        
        assertEquals(new BigDecimal("5.00"), fee);
    }

    @Test
    @DisplayName("基础费用边界测试 - 2小时")
    void testBaseFeeEdgeCase() {
        // 停车2小时
        LocalDateTime exitTime = baseTime.plusHours(2);
        BigDecimal fee = feeCalculatorService.calculateFee(baseTime, exitTime, VehicleType.CAR);
        
        assertEquals(new BigDecimal("5.00"), fee);
    }

    @Test
    @DisplayName("超时费用计算")
    void testOvertimeFee() {
        // 停车3小时
        LocalDateTime exitTime = baseTime.plusHours(3);
        BigDecimal fee = feeCalculatorService.calculateFee(baseTime, exitTime, VehicleType.CAR);
        
        // 基础费用5元 + 1小时超时费用3元 = 8元
        assertEquals(new BigDecimal("8.00"), fee);
    }

    @Test
    @DisplayName("摩托车折扣测试")
    void testMotorcycleDiscount() {
        // 停车3小时
        LocalDateTime exitTime = baseTime.plusHours(3);
        BigDecimal fee = feeCalculatorService.calculateFee(baseTime, exitTime, VehicleType.MOTORCYCLE);
        
        // (基础费用5元 + 1小时超时费用3元) * 0.8 = 6.40元
        assertEquals(new BigDecimal("6.40"), fee);
    }

    @Test
    @DisplayName("卡车加价测试")
    void testTruckSurcharge() {
        // 停车3小时
        LocalDateTime exitTime = baseTime.plusHours(3);
        BigDecimal fee = feeCalculatorService.calculateFee(baseTime, exitTime, VehicleType.TRUCK);
        
        // (基础费用5元 + 1小时超时费用3元) * 1.5 = 12.00元
        assertEquals(new BigDecimal("12.00"), fee);
    }

    @Test
    @DisplayName("每日最高费用限制")
    void testMaxDailyFee() {
        // 停车24小时
        LocalDateTime exitTime = baseTime.plusHours(24);
        BigDecimal fee = feeCalculatorService.calculateFee(baseTime, exitTime, VehicleType.CAR);
        
        // 不超过每日最高费用50元
        assertEquals(new BigDecimal("50.00"), fee);
    }

    @Test
    @DisplayName("卡车每日最高费用限制")
    void testTruckMaxDailyFee() {
        // 停车24小时
        LocalDateTime exitTime = baseTime.plusHours(24);
        BigDecimal fee = feeCalculatorService.calculateFee(baseTime, exitTime, VehicleType.TRUCK);
        
        // 卡车费用也不超过每日最高费用50元（因为1.5倍后仍会被限制）
        assertEquals(new BigDecimal("50.00"), fee);
    }

    @Test
    @DisplayName("不足1小时按1小时计算")
    void testRoundUpHour() {
        // 停车2小时30分钟
        LocalDateTime exitTime = baseTime.plusHours(2).plusMinutes(30);
        BigDecimal fee = feeCalculatorService.calculateFee(baseTime, exitTime, VehicleType.CAR);
        
        // 按3小时计算：基础费用5元 + 1小时超时费用3元 = 8元
        assertEquals(new BigDecimal("8.00"), fee);
    }

    @Test
    @DisplayName("使用停车票计算费用")
    void testCalculateFeeWithTicket() {
        ParkingTicket ticket = new ParkingTicket("京A12345", 1L, VehicleType.CAR);
        ticket.setEntryTime(baseTime);
        ticket.setExitTime(baseTime.plusHours(3));
        
        BigDecimal fee = feeCalculatorService.calculateFee(ticket);
        
        assertEquals(new BigDecimal("8.00"), fee);
    }

    @Test
    @DisplayName("预估停车费用")
    void testEstimateFee() {
        BigDecimal estimatedFee = feeCalculatorService.estimateFee(baseTime, 5, VehicleType.CAR);
        
        // 5小时：基础费用5元 + 3小时超时费用9元 = 14元
        assertEquals(new BigDecimal("14.00"), estimatedFee);
    }

    @Test
    @DisplayName("异常情况 - 进入时间为空")
    void testNullEntryTime() {
        assertThrows(IllegalArgumentException.class, () -> {
            feeCalculatorService.calculateFee(null, baseTime, VehicleType.CAR);
        });
    }

    @Test
    @DisplayName("异常情况 - 离开时间为空")
    void testNullExitTime() {
        assertThrows(IllegalArgumentException.class, () -> {
            feeCalculatorService.calculateFee(baseTime, null, VehicleType.CAR);
        });
    }

    @Test
    @DisplayName("异常情况 - 离开时间早于进入时间")
    void testExitTimeBeforeEntryTime() {
        LocalDateTime exitTime = baseTime.minusHours(1);
        
        assertThrows(IllegalArgumentException.class, () -> {
            feeCalculatorService.calculateFee(baseTime, exitTime, VehicleType.CAR);
        });
    }

    @Test
    @DisplayName("异常情况 - 停车票进入时间为空")
    void testTicketWithNullEntryTime() {
        ParkingTicket ticket = new ParkingTicket("京A12345", 1L, VehicleType.CAR);
        ticket.setEntryTime(null);
        
        assertThrows(IllegalArgumentException.class, () -> {
            feeCalculatorService.calculateFee(ticket);
        });
    }

    @Test
    @DisplayName("获取费用规则说明")
    void testGetFeeRules() {
        String rules = feeCalculatorService.getFeeRules();
        
        assertNotNull(rules);
        assertTrue(rules.contains("免费时间"));
        assertTrue(rules.contains("基础费用"));
        assertTrue(rules.contains("超时费用"));
        assertTrue(rules.contains("每日最高"));
        assertTrue(rules.contains("车辆折扣"));
    }
}