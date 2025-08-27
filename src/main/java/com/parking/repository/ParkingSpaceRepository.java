package com.parking.repository;

import com.parking.model.ParkingSpace;
import com.parking.model.SpaceStatus;
import com.parking.model.SpaceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 停车位数据访问层接口
 */
@Repository
public interface ParkingSpaceRepository extends JpaRepository<ParkingSpace, Long> {

    /**
     * 根据停车位编号查找停车位
     */
    Optional<ParkingSpace> findBySpaceNumber(String spaceNumber);

    /**
     * 根据状态查找停车位
     */
    List<ParkingSpace> findByStatus(SpaceStatus status);

    /**
     * 根据类型查找停车位
     */
    List<ParkingSpace> findBySpaceType(SpaceType spaceType);

    /**
     * 根据状态和类型查找停车位
     */
    List<ParkingSpace> findByStatusAndSpaceType(SpaceStatus status, SpaceType spaceType);

    /**
     * 查找可用的停车位
     */
    @Query("SELECT ps FROM ParkingSpace ps WHERE ps.status = 'AVAILABLE'")
    List<ParkingSpace> findAvailableSpaces();

    /**
     * 查找指定类型的可用停车位
     */
    @Query("SELECT ps FROM ParkingSpace ps WHERE ps.status = 'AVAILABLE' AND ps.spaceType = :spaceType")
    List<ParkingSpace> findAvailableSpacesByType(@Param("spaceType") SpaceType spaceType);

    /**
     * 查找可以容纳指定车辆类型的可用停车位
     */
    @Query("SELECT ps FROM ParkingSpace ps WHERE ps.status = 'AVAILABLE' AND " +
           "(ps.spaceType = 'LARGE' OR " +
           "(ps.spaceType = 'REGULAR' AND :spaceType IN ('COMPACT', 'REGULAR')) OR " +
           "(ps.spaceType = 'COMPACT' AND :spaceType = 'COMPACT'))")
    List<ParkingSpace> findAvailableSpacesForVehicleType(@Param("spaceType") SpaceType spaceType);

    /**
     * 统计可用停车位数量
     */
    @Query("SELECT COUNT(ps) FROM ParkingSpace ps WHERE ps.status = 'AVAILABLE'")
    long countAvailableSpaces();

    /**
     * 统计已占用停车位数量
     */
    @Query("SELECT COUNT(ps) FROM ParkingSpace ps WHERE ps.status = 'OCCUPIED'")
    long countOccupiedSpaces();

    /**
     * 统计指定类型的可用停车位数量
     */
    @Query("SELECT COUNT(ps) FROM ParkingSpace ps WHERE ps.status = 'AVAILABLE' AND ps.spaceType = :spaceType")
    long countAvailableSpacesByType(@Param("spaceType") SpaceType spaceType);
}