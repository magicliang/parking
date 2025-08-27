# 停车场管理系统设计文档

## 1. 系统概述

### 1.1 项目背景
停车场管理系统是一个基于Spring Boot的企业级应用，用于管理停车场的日常运营，包括车辆进出管理、停车位分配、费用计算等核心功能。

### 1.2 技术栈
- **后端框架**: Spring Boot 2.7.18
- **数据库**: H2 (内存数据库)
- **ORM框架**: Spring Data JPA
- **构建工具**: Maven
- **测试框架**: JUnit 5, Mockito
- **API文档**: Swagger/OpenAPI
- **Java版本**: Java 8

### 1.3 系统特性
- RESTful API设计
- 完整的单元测试和集成测试
- 自动化费用计算
- 多种车辆类型支持
- 灵活的停车位管理

## 2. 系统架构

### 2.1 整体架构
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Controller    │    │    Service      │    │   Repository    │
│   (REST API)    │───▶│  (Business      │───▶│   (Data Access) │
│                 │    │   Logic)        │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│      DTO        │    │     Model       │    │   H2 Database   │
│  (Data Transfer)│    │   (Domain)      │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### 2.2 分层架构

#### 2.2.1 表现层 (Presentation Layer)
- **VehicleController**: 处理车辆进出相关的HTTP请求
- **ParkingLotController**: 处理停车场状态和停车位管理请求
- **DTO类**: 数据传输对象，用于API请求和响应

#### 2.2.2 业务层 (Business Layer)
- **ParkingLotService**: 停车场核心业务逻辑
- **FeeCalculatorService**: 费用计算服务

#### 2.2.3 数据访问层 (Data Access Layer)
- **ParkingSpaceRepository**: 停车位数据访问
- **ParkingTicketRepository**: 停车票数据访问

#### 2.2.4 领域模型层 (Domain Layer)
- **ParkingSpace**: 停车位实体
- **ParkingTicket**: 停车票实体
- **Vehicle**: 车辆值对象
- **枚举类**: SpaceType, SpaceStatus, VehicleType

## 3. 设计模式

### 3.1 使用的设计模式

#### 3.1.1 Repository Pattern
```java
@Repository
public interface ParkingSpaceRepository extends JpaRepository<ParkingSpace, Long> {
    List<ParkingSpace> findByStatus(SpaceStatus status);
    // 其他查询方法
}
```
- **目的**: 封装数据访问逻辑，提供统一的数据操作接口
- **优势**: 解耦业务逻辑和数据访问，便于测试和维护

#### 3.1.2 Service Layer Pattern
```java
@Service
@Transactional
public class ParkingLotService {
    // 业务逻辑实现
}
```
- **目的**: 封装业务逻辑，提供事务管理
- **优势**: 业务逻辑集中管理，支持声明式事务

#### 3.1.3 DTO Pattern
```java
public class VehicleEntryRequest {
    private String licensePlate;
    private VehicleType vehicleType;
    // getters and setters
}
```
- **目的**: 数据传输对象，用于API层和业务层之间的数据传输
- **优势**: 减少网络传输数据量，提供API稳定性

#### 3.1.4 Strategy Pattern (隐式)
费用计算中根据车辆类型应用不同的计费策略：
```java
private BigDecimal applyVehicleTypeDiscount(BigDecimal baseFee, VehicleType vehicleType) {
    switch (vehicleType) {
        case MOTORCYCLE: return baseFee.multiply(new BigDecimal("0.8"));
        case CAR: return baseFee;
        case TRUCK: return baseFee.multiply(new BigDecimal("1.5"));
    }
}
```

### 3.2 SOLID原则应用

#### 3.2.1 单一职责原则 (SRP)
- 每个类都有明确的单一职责
- `FeeCalculatorService`只负责费用计算
- `ParkingLotService`只负责停车场业务逻辑

#### 3.2.2 开闭原则 (OCP)
- 通过枚举和多态支持扩展
- 新增车辆类型或停车位类型无需修改现有代码

#### 3.2.3 依赖倒置原则 (DIP)
- 业务层依赖Repository接口，而非具体实现
- 通过Spring的依赖注入实现

## 4. 数据库设计

### 4.1 实体关系图 (ERD)
```
┌─────────────────┐         ┌─────────────────┐
│  parking_space  │         │ parking_ticket  │
├─────────────────┤         ├─────────────────┤
│ id (PK)         │◄────────│ space_id (FK)   │
│ space_number    │         │ ticket_id (PK)  │
│ space_type      │         │ license_plate   │
│ status          │         │ entry_time      │
└─────────────────┘         │ exit_time       │
                            │ fee             │
                            │ vehicle_type    │
                            └─────────────────┘
```

### 4.2 表结构设计

#### 4.2.1 停车位表 (parking_space)
| 字段名 | 类型 | 约束 | 描述 |
|--------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| space_number | VARCHAR(50) | NOT NULL, UNIQUE | 停车位编号 |
| space_type | VARCHAR(20) | NOT NULL | 停车位类型 |
| status | VARCHAR(20) | NOT NULL | 停车位状态 |

#### 4.2.2 停车票表 (parking_ticket)
| 字段名 | 类型 | 约束 | 描述 |
|--------|------|------|------|
| ticket_id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| license_plate | VARCHAR(20) | NOT NULL | 车牌号 |
| space_id | BIGINT | NOT NULL, FK | 停车位ID |
| entry_time | TIMESTAMP | NOT NULL | 进入时间 |
| exit_time | TIMESTAMP | NULL | 离开时间 |
| fee | DECIMAL(10,2) | NULL | 停车费用 |
| vehicle_type | VARCHAR(20) | NOT NULL | 车辆类型 |

### 4.3 索引设计
- `parking_space.space_number`: 唯一索引
- `parking_ticket.license_plate`: 普通索引
- `parking_ticket.space_id`: 外键索引
- `parking_ticket.entry_time`: 普通索引

## 5. API设计

### 5.1 RESTful API规范

#### 5.1.1 车辆管理API
```
POST   /api/vehicles/enter           # 车辆进入
POST   /api/vehicles/exit/{ticketId} # 车辆离开(票据ID)
POST   /api/vehicles/exit            # 车辆离开(车牌号)
GET    /api/vehicles/{ticketId}      # 查询车辆信息(票据ID)
GET    /api/vehicles/license/{plate} # 查询车辆信息(车牌号)
```

#### 5.1.2 停车场管理API
```
GET    /api/parking-lot/status       # 查询停车场状态
GET    /api/parking-lot/spaces       # 查询所有停车位
GET    /api/parking-lot/spaces/available # 查询可用停车位
POST   /api/parking-lot/spaces       # 添加停车位
GET    /api/parking-lot/statistics   # 获取统计信息
```

### 5.2 HTTP状态码使用
- `200 OK`: 请求成功
- `201 Created`: 资源创建成功
- `400 Bad Request`: 请求参数错误
- `404 Not Found`: 资源不存在
- `409 Conflict`: 资源冲突
- `500 Internal Server Error`: 服务器内部错误

### 5.3 错误响应格式
```json
{
  "errorCode": "PARKING_FULL_OR_DUPLICATE",
  "message": "没有可用的停车位"
}
```

## 6. 业务流程设计

### 6.1 车辆进入流程
```gherkin
Feature: 车辆进入停车场
  Scenario: 正常进入流程
    Given 停车场有可用停车位
    And 车辆不在停车场内
    When 车辆请求进入停车场
    Then 系统分配合适的停车位
    And 生成停车票
    And 更新停车位状态为占用
    And 返回停车票信息
```

### 6.2 车辆离开流程
```gherkin
Feature: 车辆离开停车场
  Scenario: 正常离开流程
    Given 车辆在停车场内
    And 停车票有效
    When 车辆请求离开停车场
    Then 系统计算停车费用
    And 更新停车票离开时间和费用
    And 释放停车位
    And 返回费用信息
```

### 6.3 停车位分配策略
1. **精确匹配**: 优先分配与车辆类型完全匹配的停车位
2. **向上兼容**: 如无精确匹配，分配更大类型的停车位
3. **分配顺序**: 按停车位ID顺序分配

## 7. 费用计算规则

### 7.1 计费规则
- **免费时间**: 15分钟内免费
- **基础费用**: 前2小时收费5元
- **超时费用**: 每小时3元（不足1小时按1小时计算）
- **每日最高**: 50元封顶

### 7.2 车辆类型折扣
- **摩托车**: 8折优惠
- **汽车**: 无折扣
- **卡车**: 1.5倍费用

### 7.3 费用计算公式
```
总费用 = min(基础费用 + 超时费用, 每日最高费用) × 车辆类型系数
```

## 8. 异常处理设计

### 8.1 异常分类
- **业务异常**: IllegalStateException, IllegalArgumentException
- **数据异常**: DataIntegrityViolationException
- **系统异常**: RuntimeException

### 8.2 异常处理策略
- **Controller层**: 捕获异常并转换为HTTP响应
- **Service层**: 抛出业务异常
- **Repository层**: 抛出数据访问异常

## 9. 测试设计

### 9.1 测试策略
- **单元测试**: 测试单个类的功能
- **集成测试**: 测试完整的业务流程
- **测试覆盖率**: 目标80%以上

### 9.2 测试分类
- **Service层测试**: 业务逻辑测试
- **Controller层测试**: API接口测试
- **Repository层测试**: 数据访问测试
- **Model层测试**: 实体类测试

### 9.3 测试数据管理
- 使用`@DirtiesContext`确保测试隔离
- 使用H2内存数据库进行测试
- 测试前清理数据，测试后自动回滚

## 10. 性能考虑

### 10.1 数据库优化
- 合理的索引设计
- 查询优化（避免N+1问题）
- 连接池配置

### 10.2 缓存策略
- 停车场状态信息可考虑缓存
- 费用计算规则缓存

### 10.3 并发处理
- 使用`@Transactional`确保数据一致性
- 乐观锁处理并发更新

## 11. 安全考虑

### 11.1 输入验证
- 使用Bean Validation进行参数校验
- 防止SQL注入（使用JPA参数化查询）

### 11.2 数据安全
- 敏感信息加密存储
- 访问日志记录

## 12. 部署和运维

### 12.1 部署方式
- Spring Boot内嵌Tomcat
- 支持Docker容器化部署
- 支持传统WAR包部署

### 12.2 监控和日志
- 使用Spring Boot Actuator进行健康检查
- 结构化日志输出
- 关键业务操作审计日志

## 13. 扩展性设计

### 13.1 水平扩展
- 无状态服务设计
- 数据库读写分离支持

### 13.2 功能扩展
- 支持新增车辆类型
- 支持新增停车位类型
- 支持复杂的计费规则

### 13.3 集成扩展
- 支持第三方支付系统集成
- 支持车牌识别系统集成
- 支持消息队列集成

## 14. 总结

本停车场管理系统采用了现代化的软件架构设计，遵循了SOLID原则和最佳实践，具有良好的可维护性、可扩展性和可测试性。通过合理的分层架构、完善的测试覆盖和详细的文档，为后续的维护和扩展提供了坚实的基础。