# 停车场管理系统 API 使用示例

## 基础信息
- **基础URL**: `http://localhost:8080`
- **Content-Type**: `application/json`
- **API文档**: `http://localhost:8080/swagger-ui.html`

## 1. 停车场管理API

### 1.1 查询停车场状态
```bash
curl -X GET "http://localhost:8080/api/parking-lot/status"
```

**响应示例**:
```json
{
  "totalSpaces": 20,
  "availableSpaces": 15,
  "occupiedSpaces": 5,
  "activeTickets": 5,
  "occupancyRate": 25.0
}
```

### 1.2 查询所有停车位
```bash
curl -X GET "http://localhost:8080/api/parking-lot/spaces"
```

**响应示例**:
```json
[
  {
    "id": 1,
    "spaceNumber": "A001",
    "spaceType": "COMPACT",
    "status": "AVAILABLE"
  },
  {
    "id": 2,
    "spaceNumber": "A002",
    "spaceType": "REGULAR",
    "status": "OCCUPIED"
  }
]
```

### 1.3 查询可用停车位
```bash
curl -X GET "http://localhost:8080/api/parking-lot/spaces/available"
```

### 1.4 添加停车位
```bash
curl -X POST "http://localhost:8080/api/parking-lot/spaces" \
  -H "Content-Type: application/json" \
  -d '{
    "spaceNumber": "D001",
    "spaceType": "LARGE"
  }'
```

**响应示例**:
```json
{
  "id": 21,
  "spaceNumber": "D001",
  "spaceType": "LARGE",
  "status": "AVAILABLE"
}
```

### 1.5 获取停车场统计信息
```bash
curl -X GET "http://localhost:8080/api/parking-lot/statistics"
```

## 2. 车辆管理API

### 2.1 车辆进入停车场
```bash
curl -X POST "http://localhost:8080/api/vehicles/enter" \
  -H "Content-Type: application/json" \
  -d '{
    "licensePlate": "京A12345",
    "vehicleType": "CAR"
  }'
```

**响应示例**:
```json
{
  "ticketId": 1,
  "licensePlate": "京A12345",
  "spaceId": 6,
  "entryTime": "2023-12-01T10:30:00",
  "exitTime": null,
  "fee": null,
  "vehicleType": "CAR"
}
```

### 2.2 车辆离开停车场（通过票据ID）
```bash
curl -X POST "http://localhost:8080/api/vehicles/exit/1"
```

**响应示例**:
```json
{
  "ticketId": 1,
  "licensePlate": "京A12345",
  "spaceId": 6,
  "entryTime": "2023-12-01T10:30:00",
  "exitTime": "2023-12-01T13:45:00",
  "fee": 8.00,
  "vehicleType": "CAR"
}
```

### 2.3 车辆离开停车场（通过车牌号）
```bash
curl -X POST "http://localhost:8080/api/vehicles/exit" \
  -H "Content-Type: application/json" \
  -d '{
    "licensePlate": "京A12345"
  }'
```

### 2.4 查询车辆信息（通过票据ID）
```bash
curl -X GET "http://localhost:8080/api/vehicles/1"
```

### 2.5 查询车辆信息（通过车牌号）
```bash
curl -X GET "http://localhost:8080/api/vehicles/license/京A12345"
```

## 3. 完整使用流程示例

### 3.1 场景：汽车完整停车流程
```bash
# 1. 查看停车场状态
curl -X GET "http://localhost:8080/api/parking-lot/status"

# 2. 车辆进入
curl -X POST "http://localhost:8080/api/vehicles/enter" \
  -H "Content-Type: application/json" \
  -d '{
    "licensePlate": "京A88888",
    "vehicleType": "CAR"
  }'

# 3. 查询车辆信息
curl -X GET "http://localhost:8080/api/vehicles/license/京A88888"

# 4. 车辆离开
curl -X POST "http://localhost:8080/api/vehicles/exit" \
  -H "Content-Type: application/json" \
  -d '{
    "licensePlate": "京A88888"
  }'

# 5. 再次查看停车场状态
curl -X GET "http://localhost:8080/api/parking-lot/status"
```

### 3.2 场景：不同车辆类型测试
```bash
# 摩托车进入
curl -X POST "http://localhost:8080/api/vehicles/enter" \
  -H "Content-Type: application/json" \
  -d '{
    "licensePlate": "京A11111",
    "vehicleType": "MOTORCYCLE"
  }'

# 卡车进入
curl -X POST "http://localhost:8080/api/vehicles/enter" \
  -H "Content-Type: application/json" \
  -d '{
    "licensePlate": "京A22222",
    "vehicleType": "TRUCK"
  }'
```

## 4. 错误响应示例

### 4.1 停车场满员
```json
{
  "errorCode": "PARKING_FULL_OR_DUPLICATE",
  "message": "没有可用的停车位"
}
```

### 4.2 车辆已在停车场
```json
{
  "errorCode": "PARKING_FULL_OR_DUPLICATE",
  "message": "车辆已在停车场内，车牌号: 京A12345"
}
```

### 4.3 停车票不存在
```json
{
  "errorCode": "TICKET_NOT_FOUND",
  "message": "停车票不存在，ID: 999"
}
```

### 4.4 车辆不在停车场
```json
{
  "errorCode": "VEHICLE_NOT_FOUND",
  "message": "车辆不在停车场内"
}
```

## 5. 数据类型说明

### 5.1 车辆类型 (VehicleType)
- `MOTORCYCLE`: 摩托车
- `CAR`: 汽车
- `TRUCK`: 卡车

### 5.2 停车位类型 (SpaceType)
- `COMPACT`: 紧凑型
- `REGULAR`: 标准型
- `LARGE`: 大型

### 5.3 停车位状态 (SpaceStatus)
- `AVAILABLE`: 可用
- `OCCUPIED`: 已占用
- `MAINTENANCE`: 维护中

## 6. 费用计算规则

### 6.1 基础规则
- 免费时间：15分钟内免费
- 基础费用：前2小时5元
- 超时费用：每小时3元
- 每日最高：50元

### 6.2 车辆类型折扣
- 摩托车：8折
- 汽车：无折扣
- 卡车：1.5倍

### 6.3 费用计算示例
```
停车3小时的汽车：
基础费用(5元) + 超时费用(1小时×3元) = 8元

停车3小时的摩托车：
(基础费用(5元) + 超时费用(1小时×3元)) × 0.8 = 6.4元

停车3小时的卡车：
(基础费用(5元) + 超时费用(1小时×3元)) × 1.5 = 12元
```

## 7. 测试数据

系统启动时会自动初始化以下停车位：
- A001-A005: 紧凑型停车位 (5个)
- B001-B010: 标准型停车位 (10个)
- C001-C005: 大型停车位 (5个)

总计20个停车位，可用于测试各种场景。