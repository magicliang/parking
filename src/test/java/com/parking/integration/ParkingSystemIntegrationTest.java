package com.parking.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.dto.AddSpaceRequest;
import com.parking.dto.VehicleEntryRequest;
import com.parking.dto.VehicleExitRequest;
import com.parking.model.SpaceType;
import com.parking.model.VehicleType;
import com.parking.repository.ParkingSpaceRepository;
import com.parking.repository.ParkingTicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureTestMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 停车场系统集成测试
 */
@SpringBootTest
@AutoConfigureTestMvc
@TestPropertySource(locations = "classpath:application-test.properties")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@DisplayName("停车场系统集成测试")
class ParkingSystemIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ParkingSpaceRepository parkingSpaceRepository;

    @Autowired
    private ParkingTicketRepository parkingTicketRepository;

    @BeforeEach
    void setUp() {
        // 清理数据
        parkingTicketRepository.deleteAll();
        parkingSpaceRepository.deleteAll();
    }

    @Test
    @DisplayName("完整的停车流程测试")
    @Transactional
    void testCompleteeParkingFlow() throws Exception {
        // 1. 添加停车位
        AddSpaceRequest addSpaceRequest = new AddSpaceRequest("A001", SpaceType.REGULAR);
        
        mockMvc.perform(post("/api/parking-lot/spaces")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addSpaceRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.spaceNumber").value("A001"))
                .andExpect(jsonPath("$.spaceType").value("REGULAR"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        // 2. 查询停车场状态
        mockMvc.perform(get("/api/parking-lot/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpaces").value(1))
                .andExpect(jsonPath("$.availableSpaces").value(1))
                .andExpect(jsonPath("$.occupiedSpaces").value(0));

        // 3. 车辆进入停车场
        VehicleEntryRequest entryRequest = new VehicleEntryRequest("京A12345", VehicleType.CAR);
        
        MvcResult entryResult = mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(entryRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licensePlate").value("京A12345"))
                .andExpect(jsonPath("$.spaceId").exists())
                .andExpect(jsonPath("$.entryTime").exists())
                .andExpect(jsonPath("$.ticketId").exists())
                .andReturn();

        // 获取票据ID
        String responseContent = entryResult.getResponse().getContentAsString();
        Long ticketId = objectMapper.readTree(responseContent).get("ticketId").asLong();

        // 4. 查询停车场状态（车辆进入后）
        mockMvc.perform(get("/api/parking-lot/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpaces").value(1))
                .andExpect(jsonPath("$.availableSpaces").value(0))
                .andExpect(jsonPath("$.occupiedSpaces").value(1))
                .andExpect(jsonPath("$.activeTickets").value(1));

        // 5. 查询车辆信息
        mockMvc.perform(get("/api/vehicles/" + ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licensePlate").value("京A12345"))
                .andExpect(jsonPath("$.vehicleType").value("CAR"));

        // 6. 通过车牌号查询车辆信息
        mockMvc.perform(get("/api/vehicles/license/京A12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licensePlate").value("京A12345"));

        // 7. 车辆离开停车场
        mockMvc.perform(post("/api/vehicles/exit/" + ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licensePlate").value("京A12345"))
                .andExpect(jsonPath("$.exitTime").exists())
                .andExpect(jsonPath("$.fee").exists());

        // 8. 查询停车场状态（车辆离开后）
        mockMvc.perform(get("/api/parking-lot/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpaces").value(1))
                .andExpect(jsonPath("$.availableSpaces").value(1))
                .andExpect(jsonPath("$.occupiedSpaces").value(0))
                .andExpect(jsonPath("$.activeTickets").value(0));
    }

    @Test
    @DisplayName("通过车牌号离开停车场测试")
    @Transactional
    void testExitByLicensePlate() throws Exception {
        // 添加停车位
        AddSpaceRequest addSpaceRequest = new AddSpaceRequest("B001", SpaceType.REGULAR);
        mockMvc.perform(post("/api/parking-lot/spaces")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addSpaceRequest)))
                .andExpect(status().isCreated());

        // 车辆进入
        VehicleEntryRequest entryRequest = new VehicleEntryRequest("京B54321", VehicleType.CAR);
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(entryRequest)))
                .andExpect(status().isOk());

        // 通过车牌号离开
        VehicleExitRequest exitRequest = new VehicleExitRequest("京B54321");
        mockMvc.perform(post("/api/vehicles/exit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(exitRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licensePlate").value("京B54321"))
                .andExpect(jsonPath("$.exitTime").exists())
                .andExpect(jsonPath("$.fee").exists());
    }

    @Test
    @DisplayName("停车场满员测试")
    @Transactional
    void testParkingLotFull() throws Exception {
        // 添加一个停车位
        AddSpaceRequest addSpaceRequest = new AddSpaceRequest("C001", SpaceType.REGULAR);
        mockMvc.perform(post("/api/parking-lot/spaces")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addSpaceRequest)))
                .andExpect(status().isCreated());

        // 第一辆车进入
        VehicleEntryRequest entryRequest1 = new VehicleEntryRequest("京C11111", VehicleType.CAR);
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(entryRequest1)))
                .andExpect(status().isOk());

        // 第二辆车尝试进入（应该失败）
        VehicleEntryRequest entryRequest2 = new VehicleEntryRequest("京C22222", VehicleType.CAR);
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(entryRequest2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("PARKING_FULL_OR_DUPLICATE"));
    }

    @Test
    @DisplayName("重复进入测试")
    @Transactional
    void testDuplicateEntry() throws Exception {
        // 添加停车位
        AddSpaceRequest addSpaceRequest = new AddSpaceRequest("D001", SpaceType.REGULAR);
        mockMvc.perform(post("/api/parking-lot/spaces")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addSpaceRequest)))
                .andExpect(status().isCreated());

        // 车辆进入
        VehicleEntryRequest entryRequest = new VehicleEntryRequest("京D12345", VehicleType.CAR);
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(entryRequest)))
                .andExpect(status().isOk());

        // 同一车辆再次尝试进入
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(entryRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("PARKING_FULL_OR_DUPLICATE"));
    }

    @Test
    @DisplayName("不同车辆类型停车测试")
    @Transactional
    void testDifferentVehicleTypes() throws Exception {
        // 添加不同类型的停车位
        mockMvc.perform(post("/api/parking-lot/spaces")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new AddSpaceRequest("COMPACT001", SpaceType.COMPACT))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/parking-lot/spaces")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new AddSpaceRequest("LARGE001", SpaceType.LARGE))))
                .andExpect(status().isCreated());

        // 摩托车进入紧凑型停车位
        VehicleEntryRequest motorcycleRequest = new VehicleEntryRequest("京E11111", VehicleType.MOTORCYCLE);
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(motorcycleRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleType").value("MOTORCYCLE"));

        // 卡车进入大型停车位
        VehicleEntryRequest truckRequest = new VehicleEntryRequest("京E22222", VehicleType.TRUCK);
        mockMvc.perform(post("/api/vehicles/enter")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(truckRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleType").value("TRUCK"));
    }

    @Test
    @DisplayName("查询不存在的车辆测试")
    @Transactional
    void testQueryNonExistentVehicle() throws Exception {
        // 查询不存在的票据
        mockMvc.perform(get("/api/vehicles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TICKET_NOT_FOUND"));

        // 查询不存在的车牌号
        mockMvc.perform(get("/api/vehicles/license/不存在的车牌"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("VEHICLE_NOT_FOUND"));
    }

    @Test
    @DisplayName("添加重复停车位测试")
    @Transactional
    void testAddDuplicateSpace() throws Exception {
        // 添加停车位
        AddSpaceRequest addSpaceRequest = new AddSpaceRequest("DUPLICATE001", SpaceType.REGULAR);
        mockMvc.perform(post("/api/parking-lot/spaces")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addSpaceRequest)))
                .andExpect(status().isCreated());

        // 尝试添加相同编号的停车位
        mockMvc.perform(post("/api/parking-lot/spaces")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addSpaceRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("SPACE_EXISTS"));
    }

    @Test
    @DisplayName("查询停车场统计信息测试")
    @Transactional
    void testParkingStatistics() throws Exception {
        // 添加多个停车位
        for (int i = 1; i <= 5; i++) {
            AddSpaceRequest request = new AddSpaceRequest("STAT00" + i, SpaceType.REGULAR);
            mockMvc.perform(post("/api/parking-lot/spaces")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        // 让2辆车进入
        for (int i = 1; i <= 2; i++) {
            VehicleEntryRequest request = new VehicleEntryRequest("京STAT0" + i, VehicleType.CAR);
            mockMvc.perform(post("/api/vehicles/enter")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }

        // 查询统计信息
        mockMvc.perform(get("/api/parking-lot/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpaces").value(5))
                .andExpect(jsonPath("$.availableSpaces").value(3))
                .andExpect(jsonPath("$.occupiedSpaces").value(2))
                .andExpect(jsonPath("$.activeTickets").value(2))
                .andExpect(jsonPath("$.occupancyRate").value(40.0));
    }
}