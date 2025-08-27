package com.parking.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 停车位模型单元测试
 */
@DisplayName("停车位模型单元测试")
class ParkingSpaceUnitTest {

    private ParkingSpace compactSpace;
    private ParkingSpace regularSpace;
    private ParkingSpace largeSpace;

    @BeforeEach
    void setUp() {
        compactSpace = new ParkingSpace("A001", SpaceType.COMPACT);
        regularSpace = new ParkingSpace("B001", SpaceType.REGULAR);
        largeSpace = new ParkingSpace("C001", SpaceType.LARGE);
    }

    @Test
    @DisplayName("停车位初始状态应为可用")
    void testInitialStatus() {
        assertEquals(SpaceStatus.AVAILABLE, compactSpace.getStatus());
        assertTrue(compactSpace.isAvailable());
    }

    @Test
    @DisplayName("占用停车位")
    void testOccupySpace() {
        compactSpace.occupy();
        
        assertEquals(SpaceStatus.OCCUPIED, compactSpace.getStatus());
        assertFalse(compactSpace.isAvailable());
    }

    @Test
    @DisplayName("释放停车位")
    void testReleaseSpace() {
        compactSpace.occupy();
        compactSpace.release();
        
        assertEquals(SpaceStatus.AVAILABLE, compactSpace.getStatus());
        assertTrue(compactSpace.isAvailable());
    }

    @Test
    @DisplayName("紧凑型停车位只能停放摩托车")
    void testCompactSpaceAccommodation() {
        assertTrue(compactSpace.canAccommodate(VehicleType.MOTORCYCLE));
        assertFalse(compactSpace.canAccommodate(VehicleType.CAR));
        assertFalse(compactSpace.canAccommodate(VehicleType.TRUCK));
    }

    @Test
    @DisplayName("标准停车位可以停放摩托车和汽车")
    void testRegularSpaceAccommodation() {
        assertTrue(regularSpace.canAccommodate(VehicleType.MOTORCYCLE));
        assertTrue(regularSpace.canAccommodate(VehicleType.CAR));
        assertFalse(regularSpace.canAccommodate(VehicleType.TRUCK));
    }

    @Test
    @DisplayName("大型停车位可以停放所有车辆")
    void testLargeSpaceAccommodation() {
        assertTrue(largeSpace.canAccommodate(VehicleType.MOTORCYCLE));
        assertTrue(largeSpace.canAccommodate(VehicleType.CAR));
        assertTrue(largeSpace.canAccommodate(VehicleType.TRUCK));
    }

    @Test
    @DisplayName("停车位相等性测试")
    void testEquality() {
        ParkingSpace space1 = new ParkingSpace("A001", SpaceType.COMPACT);
        space1.setId(1L);
        
        ParkingSpace space2 = new ParkingSpace("A001", SpaceType.COMPACT);
        space2.setId(1L);
        
        ParkingSpace space3 = new ParkingSpace("A002", SpaceType.COMPACT);
        space3.setId(2L);

        assertEquals(space1, space2);
        assertNotEquals(space1, space3);
        assertEquals(space1.hashCode(), space2.hashCode());
    }

    @Test
    @DisplayName("停车位toString测试")
    void testToString() {
        compactSpace.setId(1L);
        String toString = compactSpace.toString();
        
        assertTrue(toString.contains("A001"));
        assertTrue(toString.contains("COMPACT"));
        assertTrue(toString.contains("AVAILABLE"));
    }

    @Test
    @DisplayName("默认构造函数测试")
    void testDefaultConstructor() {
        ParkingSpace space = new ParkingSpace();
        
        assertEquals(SpaceStatus.AVAILABLE, space.getStatus());
        assertTrue(space.isAvailable());
    }

    @Test
    @DisplayName("停车位属性设置测试")
    void testSetters() {
        ParkingSpace space = new ParkingSpace();
        
        space.setId(1L);
        space.setSpaceNumber("TEST001");
        space.setSpaceType(SpaceType.REGULAR);
        space.setStatus(SpaceStatus.MAINTENANCE);
        
        assertEquals(1L, space.getId());
        assertEquals("TEST001", space.getSpaceNumber());
        assertEquals(SpaceType.REGULAR, space.getSpaceType());
        assertEquals(SpaceStatus.MAINTENANCE, space.getStatus());
        assertFalse(space.isAvailable());
    }
}