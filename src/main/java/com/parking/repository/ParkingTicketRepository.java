package com.parking.repository;

import com.parking.model.ParkingTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 停车票数据访问层接口
 */
@Repository
public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, Long> {

    /**
     * 根据车牌号查找活跃的停车票（未离开的）
     */
    @Query("SELECT pt FROM ParkingTicket pt WHERE pt.licensePlate = :licensePlate AND pt.exitTime IS NULL")
    Optional<ParkingTicket> findActiveTicketByLicensePlate(@Param("licensePlate") String licensePlate);

    /**
     * 根据停车位ID查找活跃的停车票
     */
    @Query("SELECT pt FROM ParkingTicket pt WHERE pt.spaceId = :spaceId AND pt.exitTime IS NULL")
    Optional<ParkingTicket> findActiveTicketBySpaceId(@Param("spaceId") Long spaceId);

    /**
     * 根据车牌号查找所有停车票
     */
    List<ParkingTicket> findByLicensePlate(String licensePlate);

    /**
     * 查找所有活跃的停车票
     */
    @Query("SELECT pt FROM ParkingTicket pt WHERE pt.exitTime IS NULL")
    List<ParkingTicket> findAllActiveTickets();

    /**
     * 查找指定时间范围内的停车票
     */
    @Query("SELECT pt FROM ParkingTicket pt WHERE pt.entryTime BETWEEN :startTime AND :endTime")
    List<ParkingTicket> findTicketsByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                               @Param("endTime") LocalDateTime endTime);

    /**
     * 查找已完成的停车票（已离开的）
     */
    @Query("SELECT pt FROM ParkingTicket pt WHERE pt.exitTime IS NOT NULL")
    List<ParkingTicket> findCompletedTickets();

    /**
     * 统计活跃停车票数量
     */
    @Query("SELECT COUNT(pt) FROM ParkingTicket pt WHERE pt.exitTime IS NULL")
    long countActiveTickets();

    /**
     * 根据停车位ID查找所有停车票
     */
    List<ParkingTicket> findBySpaceId(Long spaceId);
}