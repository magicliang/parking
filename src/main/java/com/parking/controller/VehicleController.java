package com.parking.controller;

import com.parking.dto.VehicleEntryRequest;
import com.parking.dto.VehicleExitRequest;
import com.parking.model.ParkingTicket;
import com.parking.model.Vehicle;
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
import java.util.Optional;

/**
 * 车辆管理控制器
 */
@RestController
@RequestMapping("/api/vehicles")
@Api(tags = "车辆管理", description = "车辆进出管理相关接口")
public class VehicleController {

    private static final Logger logger = LoggerFactory.getLogger(VehicleController.class);

    @Autowired
    private ParkingLotService parkingLotService;

    /**
     * 车辆进入停车场
     */
    @PostMapping("/enter")
    @ApiOperation(value = "车辆进入停车场", notes = "车辆进入停车场，返回停车票信息")
    public ResponseEntity<?> enterParkingLot(
            @ApiParam(value = "车辆进入请求", required = true)
            @Valid @RequestBody VehicleEntryRequest request) {
        
        try {
            logger.info("车辆进入请求: {}", request);
            
            Vehicle vehicle = new Vehicle(request.getLicensePlate(), request.getVehicleType());
            ParkingTicket ticket = parkingLotService.enterParkingLot(vehicle);
            
            logger.info("车辆成功进入，票据ID: {}", ticket.getTicketId());
            return ResponseEntity.ok(ticket);
            
        } catch (IllegalStateException e) {
            logger.warn("车辆进入失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("PARKING_FULL_OR_DUPLICATE", e.getMessage()));
        } catch (Exception e) {
            logger.error("车辆进入异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "系统内部错误"));
        }
    }

    /**
     * 车辆离开停车场（通过票据ID）
     */
    @PostMapping("/exit/{ticketId}")
    @ApiOperation(value = "车辆离开停车场", notes = "通过票据ID车辆离开停车场，返回费用信息")
    public ResponseEntity<?> exitParkingLot(
            @ApiParam(value = "停车票ID", required = true)
            @PathVariable Long ticketId) {
        
        try {
            logger.info("车辆离开请求，票据ID: {}", ticketId);
            
            ParkingTicket ticket = parkingLotService.exitParkingLot(ticketId);
            
            logger.info("车辆成功离开，费用: {}", ticket.getFee());
            return ResponseEntity.ok(ticket);
            
        } catch (IllegalArgumentException e) {
            logger.warn("车辆离开失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("TICKET_NOT_FOUND", e.getMessage()));
        } catch (IllegalStateException e) {
            logger.warn("车辆离开失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("TICKET_INVALID", e.getMessage()));
        } catch (Exception e) {
            logger.error("车辆离开异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "系统内部错误"));
        }
    }

    /**
     * 车辆离开停车场（通过车牌号）
     */
    @PostMapping("/exit")
    @ApiOperation(value = "车辆离开停车场", notes = "通过车牌号车辆离开停车场，返回费用信息")
    public ResponseEntity<?> exitParkingLotByLicensePlate(
            @ApiParam(value = "车辆离开请求", required = true)
            @Valid @RequestBody VehicleExitRequest request) {
        
        try {
            logger.info("车辆离开请求: {}", request);
            
            ParkingTicket ticket = parkingLotService.exitParkingLotByLicensePlate(request.getLicensePlate());
            
            logger.info("车辆成功离开，费用: {}", ticket.getFee());
            return ResponseEntity.ok(ticket);
            
        } catch (IllegalArgumentException e) {
            logger.warn("车辆离开失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("VEHICLE_NOT_FOUND", e.getMessage()));
        } catch (Exception e) {
            logger.error("车辆离开异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "系统内部错误"));
        }
    }

    /**
     * 查询车辆信息（通过票据ID）
     */
    @GetMapping("/{ticketId}")
    @ApiOperation(value = "查询车辆信息", notes = "通过票据ID查询车辆停车信息")
    public ResponseEntity<?> getVehicleInfo(
            @ApiParam(value = "停车票ID", required = true)
            @PathVariable Long ticketId) {
        
        try {
            Optional<ParkingTicket> ticketOpt = parkingLotService.findTicketById(ticketId);
            
            if (!ticketOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse("TICKET_NOT_FOUND", "停车票不存在"));
            }
            
            return ResponseEntity.ok(ticketOpt.get());
            
        } catch (Exception e) {
            logger.error("查询车辆信息异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "系统内部错误"));
        }
    }

    /**
     * 查询车辆信息（通过车牌号）
     */
    @GetMapping("/license/{licensePlate}")
    @ApiOperation(value = "查询车辆信息", notes = "通过车牌号查询车辆停车信息")
    public ResponseEntity<?> getVehicleInfoByLicensePlate(
            @ApiParam(value = "车牌号", required = true)
            @PathVariable String licensePlate) {
        
        try {
            Optional<ParkingTicket> ticketOpt = parkingLotService.findActiveTicketByLicensePlate(licensePlate);
            
            if (!ticketOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse("VEHICLE_NOT_FOUND", "车辆不在停车场内"));
            }
            
            return ResponseEntity.ok(ticketOpt.get());
            
        } catch (Exception e) {
            logger.error("查询车辆信息异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "系统内部错误"));
        }
    }

    /**
     * 错误响应内部类
     */
    public static class ErrorResponse {
        private String errorCode;
        private String message;

        public ErrorResponse(String errorCode, String message) {
            this.errorCode = errorCode;
            this.message = message;
        }

        public String getErrorCode() { return errorCode; }
        public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}