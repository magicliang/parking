package com.parking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.dto.VehicleEntryRequest;
import com.parking.dto.VehicleExitRequest;
import com.parking.model.ParkingTicket;
import com.parking.model.VehicleType;
import com.parking.service.ParkingLotService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 车辆控制器单元测试
 */
@WebMvcTest(VehicleController.class)
@DisplayName("车辆控制器单元测试")
class VehicleControllerUnitTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ParkingLotService parkingLotService;

    private ParkingTicket testTicket;

    @BeforeEach
    void setUp() {
        testTicket = new ParkingTicket("京A12345", 1L, VehicleType.CAR);
        testTicket.setTicketId(1L);
        testTicket.setEntryTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("车辆成功进入停车场")
    void testVehicleEnterSuccess() throws Exception {
        // 准备测试数据
        VehicleEntryRequest request = new VehicleEntryRequest("京A12345", VehicleType.CAR);
        when(parkingLotService.enterParkingLot(any())).thenReturn(testTicket);

        // 执行测试
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licensePlate").value("京A12345"))
                .andExpect(jsonPath("$.spaceId").value(1))
                .andExpect(jsonPath("$.ticketId").value(1))
                .andExpect(jsonPath("$.vehicleType").value("CAR"));
    }

    @Test
    @DisplayName("车辆进入失败 - 停车场满员")
    void testVehicleEnterParkingFull() throws Exception {
        // 准备测试数据
        VehicleEntryRequest request = new VehicleEntryRequest("京A12345", VehicleType.CAR);
        when(parkingLotService.enterParkingLot(any()))
            .thenThrow(new IllegalStateException("没有可用的停车位"));

        // 执行测试
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("PARKING_FULL_OR_DUPLICATE"))
                .andExpect(jsonPath("$.message").value("没有可用的停车位"));
    }

    @Test
    @DisplayName("车辆进入失败 - 车辆已在停车场")
    void testVehicleEnterDuplicate() throws Exception {
        // 准备测试数据
        VehicleEntryRequest request = new VehicleEntryRequest("京A12345", VehicleType.CAR);
        when(parkingLotService.enterParkingLot(any()))
            .thenThrow(new IllegalStateException("车辆已在停车场内"));

        // 执行测试
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("PARKING_FULL_OR_DUPLICATE"));
    }

    @Test
    @DisplayName("车辆进入失败 - 请求参数无效")
    void testVehicleEnterInvalidRequest() throws Exception {
        // 准备无效请求数据（车牌号为空）
        VehicleEntryRequest request = new VehicleEntryRequest("", VehicleType.CAR);

        // 执行测试
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("车辆成功离开停车场（通过票据ID）")
    void testVehicleExitByTicketIdSuccess() throws Exception {
        // 准备测试数据
        testTicket.setExitTime(LocalDateTime.now());
        testTicket.setFee(new BigDecimal("10.00"));
        when(parkingLotService.exitParkingLot(1L)).thenReturn(testTicket);

        // 执行测试
        mockMvc.perform(post("/api/vehicles/exit/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licensePlate").value("京A12345"))
                .andExpect(jsonPath("$.fee").value(10.00))
                .andExpect(jsonPath("$.exitTime").exists());
    }

    @Test
    @DisplayName("车辆离开失败 - 票据不存在")
    void testVehicleExitTicketNotFound() throws Exception {
        // 准备测试数据
        when(parkingLotService.exitParkingLot(999L))
            .thenThrow(new IllegalArgumentException("停车票不存在"));

        // 执行测试
        mockMvc.perform(post("/api/vehicles/exit/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TICKET_NOT_FOUND"));
    }

    @Test
    @DisplayName("车辆离开失败 - 票据已失效")
    void testVehicleExitTicketInvalid() throws Exception {
        // 准备测试数据
        when(parkingLotService.exitParkingLot(1L))
            .thenThrow(new IllegalStateException("停车票已失效"));

        // 执行测试
        mockMvc.perform(post("/api/vehicles/exit/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("TICKET_INVALID"));
    }

    @Test
    @DisplayName("车辆成功离开停车场（通过车牌号）")
    void testVehicleExitByLicensePlateSuccess() throws Exception {
        // 准备测试数据
        VehicleExitRequest request = new VehicleExitRequest("京A12345");
        testTicket.setExitTime(LocalDateTime.now());
        testTicket.setFee(new BigDecimal("15.00"));
        when(parkingLotService.exitParkingLotByLicensePlate("京A12345")).thenReturn(testTicket);

        // 执行测试
        mockMvc.perform(post("/api/vehicles/exit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licensePlate").value("京A12345"))
                .andExpect(jsonPath("$.fee").value(15.00));
    }

    @Test
    @DisplayName("车辆离开失败 - 车辆不在停车场")
    void testVehicleExitByLicensePlateNotFound() throws Exception {
        // 准备测试数据
        VehicleExitRequest request = new VehicleExitRequest("京A99999");
        when(parkingLotService.exitParkingLotByLicensePlate("京A99999"))
            .thenThrow(new IllegalArgumentException("未找到活跃的停车票"));

        // 执行测试
        mockMvc.perform(post("/api/vehicles/exit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("VEHICLE_NOT_FOUND"));
    }

    @Test
    @DisplayName("查询车辆信息成功（通过票据ID）")
    void testGetVehicleInfoByTicketIdSuccess() throws Exception {
        // 准备测试数据
        when(parkingLotService.findTicketById(1L)).thenReturn(Optional.of(testTicket));

        // 执行测试
        mockMvc.perform(get("/api/vehicles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licensePlate").value("京A12345"))
                .andExpect(jsonPath("$.ticketId").value(1))
                .andExpect(jsonPath("$.vehicleType").value("CAR"));
    }

    @Test
    @DisplayName("查询车辆信息失败 - 票据不存在")
    void testGetVehicleInfoByTicketIdNotFound() throws Exception {
        // 准备测试数据
        when(parkingLotService.findTicketById(999L)).thenReturn(Optional.empty());

        // 执行测试
        mockMvc.perform(get("/api/vehicles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TICKET_NOT_FOUND"));
    }

    @Test
    @DisplayName("查询车辆信息成功（通过车牌号）")
    void testGetVehicleInfoByLicensePlateSuccess() throws Exception {
        // 准备测试数据
        when(parkingLotService.findActiveTicketByLicensePlate("京A12345"))
            .thenReturn(Optional.of(testTicket));

        // 执行测试
        mockMvc.perform(get("/api/vehicles/license/京A12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licensePlate").value("京A12345"))
                .andExpect(jsonPath("$.vehicleType").value("CAR"));
    }

    @Test
    @DisplayName("查询车辆信息失败 - 车辆不在停车场")
    void testGetVehicleInfoByLicensePlateNotFound() throws Exception {
        // 准备测试数据
        when(parkingLotService.findActiveTicketByLicensePlate("京A99999"))
            .thenReturn(Optional.empty());

        // 执行测试
        mockMvc.perform(get("/api/vehicles/license/京A99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("VEHICLE_NOT_FOUND"));
    }

    @Test
    @DisplayName("车辆离开请求参数无效")
    void testVehicleExitInvalidRequest() throws Exception {
        // 准备无效请求数据（车牌号为空）
        VehicleExitRequest request = new VehicleExitRequest("");

        // 执行测试
        mockMvc.perform(post("/api/vehicles/exit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}