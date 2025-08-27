package com.parking.controller;

import com.parking.dto.AddSpaceRequest;
import com.parking.model.ParkingSpace;
import com.parking.service.ParkingLotService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 停车场管理控制器
 */
@RestController
@RequestMapping("/api/parking-lot")
@Api(tags = "停车场管理", description = "停车场状态和停车位管理相关接口")
public class ParkingLotController {

    private static final Logger logger = LoggerFactory.getLogger(ParkingLotController.class);

    @Autowired
    private ParkingLotService parkingLotService;

    /**
     * 查询停车场状态
     */
    @GetMapping("/status")
    @ApiOperation(value = "查询停车场状态", notes = "获取停车场的整体状态信息")
    public ResponseEntity<ParkingLotService.ParkingLotStatus> getParkingLotStatus() {
        try {
            ParkingLotService.ParkingLotStatus status = parkingLotService.getParkingLotStatus();
            logger.info("查询停车场状态: 总停车位={}, 可用={}, 已占用={}", 
                       status.getTotalSpaces(), status.getAvailableSpaces(), status.getOccupiedSpaces());
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            logger.error("查询停车场状态异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 查询所有停车位
     */
    @GetMapping("/spaces")
    @ApiOperation(value = "查询所有停车位", notes = "获取停车场内所有停车位的详细信息")
    public ResponseEntity<List<ParkingSpace>> getAllParkingSpaces() {
        try {
            List<ParkingSpace> spaces = parkingLotService.getAllParkingSpaces();
            logger.info("查询所有停车位，数量: {}", spaces.size());
            return ResponseEntity.ok(spaces);
        } catch (Exception e) {
            logger.error("查询所有停车位异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 查询可用停车位
     */
    @GetMapping("/spaces/available")
    @ApiOperation(value = "查询可用停车位", notes = "获取当前可用的停车位列表")
    public ResponseEntity<List<ParkingSpace>> getAvailableParkingSpaces() {
        try {
            List<ParkingSpace> availableSpaces = parkingLotService.getAvailableParkingSpaces();
            logger.info("查询可用停车位，数量: {}", availableSpaces.size());
            return ResponseEntity.ok(availableSpaces);
        } catch (Exception e) {
            logger.error("查询可用停车位异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 添加停车位
     */
    @PostMapping("/spaces")
    @ApiOperation(value = "添加停车位", notes = "向停车场添加新的停车位")
    public ResponseEntity<?> addParkingSpace(
            @ApiParam(value = "添加停车位请求", required = true)
            @Valid @RequestBody AddSpaceRequest request) {
        
        try {
            logger.info("添加停车位请求: {}", request);
            
            ParkingSpace newSpace = parkingLotService.addParkingSpace(
                request.getSpaceNumber(), 
                request.getSpaceType()
            );
            
            logger.info("成功添加停车位: {}", newSpace.getSpaceNumber());
            return ResponseEntity.status(HttpStatus.CREATED).body(newSpace);
            
        } catch (IllegalArgumentException e) {
            logger.warn("添加停车位失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new VehicleController.ErrorResponse("SPACE_EXISTS", e.getMessage()));
        } catch (Exception e) {
            logger.error("添加停车位异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new VehicleController.ErrorResponse("INTERNAL_ERROR", "系统内部错误"));
        }
    }

    /**
     * 获取停车场统计信息
     */
    @GetMapping("/statistics")
    @ApiOperation(value = "获取停车场统计信息", notes = "获取停车场的详细统计数据")
    public ResponseEntity<ParkingStatistics> getParkingStatistics() {
        try {
            ParkingLotService.ParkingLotStatus status = parkingLotService.getParkingLotStatus();
            
            ParkingStatistics statistics = new ParkingStatistics(
                status.getTotalSpaces(),
                status.getAvailableSpaces(),
                status.getOccupiedSpaces(),
                status.getActiveTickets(),
                status.getOccupancyRate()
            );
            
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            logger.error("获取停车场统计信息异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 停车场统计信息内部类
     */
    public static class ParkingStatistics {
        private long totalSpaces;
        private long availableSpaces;
        private long occupiedSpaces;
        private long activeTickets;
        private double occupancyRate;

        public ParkingStatistics(long totalSpaces, long availableSpaces, 
                               long occupiedSpaces, long activeTickets, double occupancyRate) {
            this.totalSpaces = totalSpaces;
            this.availableSpaces = availableSpaces;
            this.occupiedSpaces = occupiedSpaces;
            this.activeTickets = activeTickets;
            this.occupancyRate = occupancyRate;
        }

        // Getters
        public long getTotalSpaces() { return totalSpaces; }
        public long getAvailableSpaces() { return availableSpaces; }
        public long getOccupiedSpaces() { return occupiedSpaces; }
        public long getActiveTickets() { return activeTickets; }
        public double getOccupancyRate() { return occupancyRate; }

        // Setters
        public void setTotalSpaces(long totalSpaces) { this.totalSpaces = totalSpaces; }
        public void setAvailableSpaces(long availableSpaces) { this.availableSpaces = availableSpaces; }
        public void setOccupiedSpaces(long occupiedSpaces) { this.occupiedSpaces = occupiedSpaces; }
        public void setActiveTickets(long activeTickets) { this.activeTickets = activeTickets; }
        public void setOccupancyRate(double occupancyRate) { this.occupancyRate = occupancyRate; }
    }
}