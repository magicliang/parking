package com.parking.service;

import com.parking.model.*;
import com.parking.repository.ParkingSpaceRepository;
import com.parking.repository.ParkingTicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 停车场服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("停车场服务单元测试")
class ParkingLotServiceUnitTest {

    @Mock
    private ParkingSpaceRepository parkingSpaceRepository;

    @Mock
    private ParkingTicketRepository parkingTicketRepository;

    @Mock
    private FeeCalculatorService feeCalculatorService;

    @InjectMocks
    private ParkingLotService parkingLotService;

    private Vehicle testVehicle;
    private ParkingSpace testSpace;
    private ParkingTicket testTicket;

    @BeforeEach
    void setUp() {
        testVehicle = new Vehicle("京A12345", VehicleType.CAR);
        testSpace = new ParkingSpace("A001", SpaceType.REGULAR);
        testSpace.setId(1L);
        
        testTicket = new ParkingTicket("京A12345", 1L, VehicleType.CAR);
        testTicket.setTicketId(1L);
        testTicket.setEntryTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("车辆成功进入停车场")
    void testVehicleEnterSuccess() {
        // 准备测试数据
        when(parkingTicketRepository.findActiveTicketByLicensePlate("京A12345"))
            .thenReturn(Optional.empty());
        when(parkingSpaceRepository.findAvailableSpacesByType(SpaceType.REGULAR))
            .thenReturn(Arrays.asList(testSpace));
        when(parkingSpaceRepository.save(any(ParkingSpace.class)))
            .thenReturn(testSpace);
        when(parkingTicketRepository.save(any(ParkingTicket.class)))
            .thenReturn(testTicket);

        // 执行测试
        ParkingTicket result = parkingLotService.enterParkingLot(testVehicle);

        // 验证结果
        assertNotNull(result);
        assertEquals("京A12345", result.getLicensePlate());
        assertEquals(1L, result.getSpaceId());
        
        // 验证方法调用
        verify(parkingSpaceRepository).save(testSpace);
        verify(parkingTicketRepository).save(any(ParkingTicket.class));
        assertEquals(SpaceStatus.OCCUPIED, testSpace.getStatus());
    }

    @Test
    @DisplayName("车辆已在停车场内，不能重复进入")
    void testVehicleAlreadyInParkingLot() {
        // 准备测试数据
        when(parkingTicketRepository.findActiveTicketByLicensePlate("京A12345"))
            .thenReturn(Optional.of(testTicket));

        // 执行测试并验证异常
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            parkingLotService.enterParkingLot(testVehicle);
        });

        assertTrue(exception.getMessage().contains("车辆已在停车场内"));
        
        // 验证没有调用保存方法
        verify(parkingSpaceRepository, never()).save(any());
        verify(parkingTicketRepository, never()).save(any());
    }

    @Test
    @DisplayName("没有可用停车位")
    void testNoAvailableSpace() {
        // 准备测试数据
        when(parkingTicketRepository.findActiveTicketByLicensePlate("京A12345"))
            .thenReturn(Optional.empty());
        when(parkingSpaceRepository.findAvailableSpacesByType(any()))
            .thenReturn(Collections.emptyList());
        when(parkingSpaceRepository.findAvailableSpacesForVehicleType(any()))
            .thenReturn(Collections.emptyList());

        // 执行测试并验证异常
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            parkingLotService.enterParkingLot(testVehicle);
        });

        assertTrue(exception.getMessage().contains("没有可用的停车位"));
    }

    @Test
    @DisplayName("车辆成功离开停车场")
    void testVehicleExitSuccess() {
        // 准备测试数据
        testTicket.setExitTime(null); // 确保是活跃状态
        when(parkingTicketRepository.findById(1L))
            .thenReturn(Optional.of(testTicket));
        when(feeCalculatorService.calculateFee(testTicket))
            .thenReturn(new BigDecimal("10.00"));
        when(parkingTicketRepository.save(any(ParkingTicket.class)))
            .thenReturn(testTicket);
        when(parkingSpaceRepository.findById(1L))
            .thenReturn(Optional.of(testSpace));
        when(parkingSpaceRepository.save(any(ParkingSpace.class)))
            .thenReturn(testSpace);

        // 执行测试
        ParkingTicket result = parkingLotService.exitParkingLot(1L);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getExitTime());
        assertEquals(new BigDecimal("10.00"), result.getFee());
        
        // 验证停车位状态
        verify(parkingSpaceRepository).save(testSpace);
        assertEquals(SpaceStatus.AVAILABLE, testSpace.getStatus());
    }

    @Test
    @DisplayName("停车票不存在")
    void testTicketNotFound() {
        // 准备测试数据
        when(parkingTicketRepository.findById(999L))
            .thenReturn(Optional.empty());

        // 执行测试并验证异常
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            parkingLotService.exitParkingLot(999L);
        });

        assertTrue(exception.getMessage().contains("停车票不存在"));
    }

    @Test
    @DisplayName("停车票已失效")
    void testTicketAlreadyExpired() {
        // 准备测试数据
        testTicket.setExitTime(LocalDateTime.now()); // 设置为已离开状态
        when(parkingTicketRepository.findById(1L))
            .thenReturn(Optional.of(testTicket));

        // 执行测试并验证异常
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            parkingLotService.exitParkingLot(1L);
        });

        assertTrue(exception.getMessage().contains("停车票已失效"));
    }

    @Test
    @DisplayName("通过车牌号离开停车场")
    void testExitByLicensePlate() {
        // 准备测试数据
        testTicket.setExitTime(null);
        when(parkingTicketRepository.findActiveTicketByLicensePlate("京A12345"))
            .thenReturn(Optional.of(testTicket));
        when(parkingTicketRepository.findById(1L))
            .thenReturn(Optional.of(testTicket));
        when(feeCalculatorService.calculateFee(testTicket))
            .thenReturn(new BigDecimal("10.00"));
        when(parkingTicketRepository.save(any(ParkingTicket.class)))
            .thenReturn(testTicket);
        when(parkingSpaceRepository.findById(1L))
            .thenReturn(Optional.of(testSpace));

        // 执行测试
        ParkingTicket result = parkingLotService.exitParkingLotByLicensePlate("京A12345");

        // 验证结果
        assertNotNull(result);
        assertEquals("京A12345", result.getLicensePlate());
    }

    @Test
    @DisplayName("通过车牌号离开 - 未找到活跃停车票")
    void testExitByLicensePlateNotFound() {
        // 准备测试数据
        when(parkingTicketRepository.findActiveTicketByLicensePlate("京A99999"))
            .thenReturn(Optional.empty());

        // 执行测试并验证异常
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            parkingLotService.exitParkingLotByLicensePlate("京A99999");
        });

        assertTrue(exception.getMessage().contains("未找到活跃的停车票"));
    }

    @Test
    @DisplayName("获取停车场状态")
    void testGetParkingLotStatus() {
        // 准备测试数据
        when(parkingSpaceRepository.count()).thenReturn(20L);
        when(parkingSpaceRepository.countAvailableSpaces()).thenReturn(15L);
        when(parkingSpaceRepository.countOccupiedSpaces()).thenReturn(5L);
        when(parkingTicketRepository.countActiveTickets()).thenReturn(5L);

        // 执行测试
        ParkingLotService.ParkingLotStatus status = parkingLotService.getParkingLotStatus();

        // 验证结果
        assertEquals(20L, status.getTotalSpaces());
        assertEquals(15L, status.getAvailableSpaces());
        assertEquals(5L, status.getOccupiedSpaces());
        assertEquals(5L, status.getActiveTickets());
        assertEquals(25.0, status.getOccupancyRate(), 0.01);
    }

    @Test
    @DisplayName("添加停车位成功")
    void testAddParkingSpaceSuccess() {
        // 准备测试数据
        when(parkingSpaceRepository.findBySpaceNumber("B001"))
            .thenReturn(Optional.empty());
        
        ParkingSpace newSpace = new ParkingSpace("B001", SpaceType.REGULAR);
        when(parkingSpaceRepository.save(any(ParkingSpace.class)))
            .thenReturn(newSpace);

        // 执行测试
        ParkingSpace result = parkingLotService.addParkingSpace("B001", SpaceType.REGULAR);

        // 验证结果
        assertNotNull(result);
        assertEquals("B001", result.getSpaceNumber());
        assertEquals(SpaceType.REGULAR, result.getSpaceType());
        
        verify(parkingSpaceRepository).save(any(ParkingSpace.class));
    }

    @Test
    @DisplayName("添加停车位 - 编号已存在")
    void testAddParkingSpaceAlreadyExists() {
        // 准备测试数据
        when(parkingSpaceRepository.findBySpaceNumber("A001"))
            .thenReturn(Optional.of(testSpace));

        // 执行测试并验证异常
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            parkingLotService.addParkingSpace("A001", SpaceType.REGULAR);
        });

        assertTrue(exception.getMessage().contains("停车位编号已存在"));
        verify(parkingSpaceRepository, never()).save(any());
    }

    @Test
    @DisplayName("摩托车可以使用更大的停车位")
    void testMotorcycleCanUseLargerSpace() {
        // 准备测试数据
        Vehicle motorcycle = new Vehicle("京A54321", VehicleType.MOTORCYCLE);
        ParkingSpace largeSpace = new ParkingSpace("C001", SpaceType.LARGE);
        largeSpace.setId(2L);
        
        when(parkingTicketRepository.findActiveTicketByLicensePlate("京A54321"))
            .thenReturn(Optional.empty());
        when(parkingSpaceRepository.findAvailableSpacesByType(SpaceType.COMPACT))
            .thenReturn(Collections.emptyList());
        when(parkingSpaceRepository.findAvailableSpacesForVehicleType(SpaceType.COMPACT))
            .thenReturn(Arrays.asList(largeSpace));
        when(parkingSpaceRepository.save(any(ParkingSpace.class)))
            .thenReturn(largeSpace);
        when(parkingTicketRepository.save(any(ParkingTicket.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // 执行测试
        ParkingTicket result = parkingLotService.enterParkingLot(motorcycle);

        // 验证结果
        assertNotNull(result);
        assertEquals(2L, result.getSpaceId());
        assertEquals(VehicleType.MOTORCYCLE, result.getVehicleType());
    }
}