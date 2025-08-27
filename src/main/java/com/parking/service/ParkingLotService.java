package com.parking.service;

import com.parking.model.*;
import com.parking.repository.ParkingSpaceRepository;
import com.parking.repository.ParkingTicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 停车场服务类
 */
@Service
@Transactional
public class ParkingLotService {

    private static final Logger logger = LoggerFactory.getLogger(ParkingLotService.class);

    @Autowired
    private ParkingSpaceRepository parkingSpaceRepository;

    @Autowired
    private ParkingTicketRepository parkingTicketRepository;

    @Autowired
    private FeeCalculatorService feeCalculatorService;

    /**
     * 车辆进入停车场
     * 
     * @param vehicle 车辆信息
     * @return 停车票
     */
    public ParkingTicket enterParkingLot(Vehicle vehicle) {
        logger.info("车辆进入停车场: {}", vehicle.getLicensePlate());

        // 检查车辆是否已在停车场内
        Optional<ParkingTicket> existingTicket = parkingTicketRepository
            .findActiveTicketByLicensePlate(vehicle.getLicensePlate());
        
        if (existingTicket.isPresent()) {
            throw new IllegalStateException("车辆已在停车场内，车牌号: " + vehicle.getLicensePlate());
        }

        // 查找合适的停车位
        ParkingSpace availableSpace = findAvailableSpace(vehicle.getVehicleType());
        if (availableSpace == null) {
            throw new IllegalStateException("没有可用的停车位");
        }

        // 占用停车位
        availableSpace.occupy();
        parkingSpaceRepository.save(availableSpace);

        // 创建停车票
        ParkingTicket ticket = new ParkingTicket(
            vehicle.getLicensePlate(),
            availableSpace.getId(),
            vehicle.getVehicleType()
        );
        ticket = parkingTicketRepository.save(ticket);

        logger.info("车辆成功进入停车场，停车位: {}, 票据ID: {}", 
                   availableSpace.getSpaceNumber(), ticket.getTicketId());

        return ticket;
    }

    /**
     * 车辆离开停车场
     * 
     * @param ticketId 停车票ID
     * @return 停车票（包含费用信息）
     */
    public ParkingTicket exitParkingLot(Long ticketId) {
        logger.info("车辆离开停车场，票据ID: {}", ticketId);

        // 查找停车票
        Optional<ParkingTicket> ticketOpt = parkingTicketRepository.findById(ticketId);
        if (!ticketOpt.isPresent()) {
            throw new IllegalArgumentException("停车票不存在，ID: " + ticketId);
        }

        ParkingTicket ticket = ticketOpt.get();
        
        if (!ticket.isActive()) {
            throw new IllegalStateException("停车票已失效，车辆已离开");
        }

        // 计算费用
        BigDecimal fee = feeCalculatorService.calculateFee(ticket);
        
        // 更新停车票
        ticket.checkout(fee);
        ticket = parkingTicketRepository.save(ticket);

        // 释放停车位
        Optional<ParkingSpace> spaceOpt = parkingSpaceRepository.findById(ticket.getSpaceId());
        if (spaceOpt.isPresent()) {
            ParkingSpace space = spaceOpt.get();
            space.release();
            parkingSpaceRepository.save(space);
            
            logger.info("车辆成功离开停车场，停车位: {}, 费用: {}", 
                       space.getSpaceNumber(), fee);
        }

        return ticket;
    }

    /**
     * 根据车牌号离开停车场
     * 
     * @param licensePlate 车牌号
     * @return 停车票（包含费用信息）
     */
    public ParkingTicket exitParkingLotByLicensePlate(String licensePlate) {
        logger.info("车辆离开停车场，车牌号: {}", licensePlate);

        Optional<ParkingTicket> ticketOpt = parkingTicketRepository
            .findActiveTicketByLicensePlate(licensePlate);
        
        if (!ticketOpt.isPresent()) {
            throw new IllegalArgumentException("未找到活跃的停车票，车牌号: " + licensePlate);
        }

        return exitParkingLot(ticketOpt.get().getTicketId());
    }

    /**
     * 查找可用停车位
     * 
     * @param vehicleType 车辆类型
     * @return 可用停车位
     */
    private ParkingSpace findAvailableSpace(VehicleType vehicleType) {
        SpaceType requiredSpaceType = vehicleType.getRequiredSpaceType();
        
        // 首先查找完全匹配的停车位类型
        List<ParkingSpace> exactMatches = parkingSpaceRepository
            .findAvailableSpacesByType(requiredSpaceType);
        
        if (!exactMatches.isEmpty()) {
            return exactMatches.get(0);
        }

        // 如果没有完全匹配的，查找可以容纳该车辆的更大停车位
        List<ParkingSpace> availableSpaces = parkingSpaceRepository
            .findAvailableSpacesForVehicleType(requiredSpaceType);
        
        return availableSpaces.isEmpty() ? null : availableSpaces.get(0);
    }

    /**
     * 获取停车场状态
     * 
     * @return 停车场状态信息
     */
    public ParkingLotStatus getParkingLotStatus() {
        long totalSpaces = parkingSpaceRepository.count();
        long availableSpaces = parkingSpaceRepository.countAvailableSpaces();
        long occupiedSpaces = parkingSpaceRepository.countOccupiedSpaces();
        long activeTickets = parkingTicketRepository.countActiveTickets();

        return new ParkingLotStatus(totalSpaces, availableSpaces, occupiedSpaces, activeTickets);
    }

    /**
     * 获取所有停车位
     * 
     * @return 停车位列表
     */
    public List<ParkingSpace> getAllParkingSpaces() {
        return parkingSpaceRepository.findAll();
    }

    /**
     * 获取可用停车位
     * 
     * @return 可用停车位列表
     */
    public List<ParkingSpace> getAvailableParkingSpaces() {
        return parkingSpaceRepository.findAvailableSpaces();
    }

    /**
     * 根据票据ID查找停车票
     * 
     * @param ticketId 票据ID
     * @return 停车票
     */
    public Optional<ParkingTicket> findTicketById(Long ticketId) {
        return parkingTicketRepository.findById(ticketId);
    }

    /**
     * 根据车牌号查找活跃停车票
     * 
     * @param licensePlate 车牌号
     * @return 停车票
     */
    public Optional<ParkingTicket> findActiveTicketByLicensePlate(String licensePlate) {
        return parkingTicketRepository.findActiveTicketByLicensePlate(licensePlate);
    }

    /**
     * 添加停车位
     * 
     * @param spaceNumber 停车位编号
     * @param spaceType 停车位类型
     * @return 新增的停车位
     */
    public ParkingSpace addParkingSpace(String spaceNumber, SpaceType spaceType) {
        // 检查停车位编号是否已存在
        Optional<ParkingSpace> existing = parkingSpaceRepository.findBySpaceNumber(spaceNumber);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("停车位编号已存在: " + spaceNumber);
        }

        ParkingSpace newSpace = new ParkingSpace(spaceNumber, spaceType);
        return parkingSpaceRepository.save(newSpace);
    }

    /**
     * 停车场状态内部类
     */
    public static class ParkingLotStatus {
        private final long totalSpaces;
        private final long availableSpaces;
        private final long occupiedSpaces;
        private final long activeTickets;

        public ParkingLotStatus(long totalSpaces, long availableSpaces, 
                               long occupiedSpaces, long activeTickets) {
            this.totalSpaces = totalSpaces;
            this.availableSpaces = availableSpaces;
            this.occupiedSpaces = occupiedSpaces;
            this.activeTickets = activeTickets;
        }

        public long getTotalSpaces() { return totalSpaces; }
        public long getAvailableSpaces() { return availableSpaces; }
        public long getOccupiedSpaces() { return occupiedSpaces; }
        public long getActiveTickets() { return activeTickets; }
        
        public double getOccupancyRate() {
            return totalSpaces > 0 ? (double) occupiedSpaces / totalSpaces * 100 : 0;
        }
    }
}