# 停车场管理系统容器测试指南

## 概述

本指南介绍如何使用Docker容器测试停车场管理系统。系统已配置为使用MySQL数据库，并提供了完整的测试环境。

## 数据库信息

- **数据库类型**: MySQL 8.0
- **主机**: 11.142.154.110
- **端口**: 3306
- **数据库名**: hof9xmm5
- **用户名**: with_vqwrkjbrwupeuspb
- **密码**: 2lXeNX)e1IrJ(s

## 快速开始

### 方法1: 使用自动化脚本（推荐）

```bash
# 给脚本执行权限
chmod +x test-container.sh

# 运行测试脚本
./test-container.sh
```

这个脚本会自动：
- 清理现有容器和镜像
- 构建新的Docker镜像
- 启动容器
- 等待应用启动
- 执行API测试
- 显示容器信息

### 方法2: 使用Docker Compose

```bash
# 启动服务
docker-compose -f docker-compose.test.yml up -d

# 查看日志
docker-compose -f docker-compose.test.yml logs -f

# 停止服务
docker-compose -f docker-compose.test.yml down
```

### 方法3: 手动Docker命令

```bash
# 构建镜像
docker build -f Dockerfile.test -t parking-system-test .

# 运行容器
docker run -d \
  --name parking-system-container \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=docker \
  -e MYSQL_HOST=11.142.154.110 \
  -e MYSQL_PORT=3306 \
  -e MYSQL_DATABASE=hof9xmm5 \
  -e MYSQL_USERNAME=with_vqwrkjbrwupeuspb \
  -e MYSQL_PASSWORD="2lXeNX)e1IrJ(s" \
  parking-system-test

# 查看日志
docker logs -f parking-system-container
```

## API测试

### 自动化API测试

```bash
# 给脚本执行权限
chmod +x api-test.sh

# 运行API测试
./api-test.sh
```

### 手动API测试

#### 1. 健康检查
```bash
curl http://localhost:8080/actuator/health
```

#### 2. 获取所有停车位
```bash
curl http://localhost:8080/api/parking-lot/spaces
```

#### 3. 车辆入场
```bash
curl -X POST \
  -H "Content-Type: application/json" \
  -d '{"licensePlate":"TEST001","vehicleType":"REGULAR"}' \
  http://localhost:8080/api/vehicles/entry
```

#### 4. 车辆出场
```bash
curl -X POST \
  -H "Content-Type: application/json" \
  -d '{"ticketId":1}' \
  http://localhost:8080/api/vehicles/exit
```

## 访问地址

- **应用主页**: http://localhost:8080
- **API文档**: http://localhost:8080/swagger-ui.html
- **健康检查**: http://localhost:8080/actuator/health
- **应用信息**: http://localhost:8080/actuator/info

## 容器管理

### 查看容器状态
```bash
docker ps | grep parking-system
```

### 查看容器日志
```bash
docker logs parking-system-container
docker logs -f parking-system-container  # 实时日志
```

### 进入容器
```bash
docker exec -it parking-system-container sh
```

### 停止容器
```bash
docker stop parking-system-container
```

### 删除容器
```bash
docker rm parking-system-container
```

### 删除镜像
```bash
docker rmi parking-system-test
```

## 数据库表结构

系统使用以下数据库表：

### parking_space (停车位表)
- `id`: 主键，自增
- `space_number`: 停车位编号，唯一
- `space_type`: 停车位类型 (COMPACT, REGULAR, LARGE)
- `status`: 状态 (AVAILABLE, OCCUPIED)

### parking_ticket (停车票表)
- `ticket_id`: 主键，自增
- `license_plate`: 车牌号
- `space_id`: 停车位ID
- `entry_time`: 入场时间
- `exit_time`: 出场时间
- `fee`: 停车费用
- `vehicle_type`: 车辆类型

## 初始数据

系统预置了20个停车位：
- A001-A005: COMPACT类型 (5个)
- B001-B010: REGULAR类型 (10个)
- C001-C005: LARGE类型 (5个)

## 故障排除

### 应用启动失败
1. 检查数据库连接
2. 查看容器日志：`docker logs parking-system-container`
3. 确认端口8080未被占用

### 数据库连接问题
1. 确认数据库服务器可访问
2. 检查环境变量配置
3. 验证数据库凭据

### 端口冲突
如果8080端口被占用，可以修改端口映射：
```bash
docker run -p 8081:8080 ...
```

## 性能监控

### 查看资源使用情况
```bash
docker stats parking-system-container
```

### JVM监控
应用暴露了以下监控端点：
- `/actuator/health` - 健康状态
- `/actuator/info` - 应用信息
- `/actuator/metrics` - 性能指标

## 开发建议

1. **日志级别**: 测试环境使用DEBUG级别，生产环境建议使用INFO
2. **内存配置**: 当前配置512MB堆内存，可根据需要调整
3. **数据库连接池**: 使用默认配置，生产环境建议优化
4. **安全配置**: 测试环境关闭了某些安全特性，生产环境需要加强

## 下一步

1. 运行完整的集成测试
2. 性能测试和压力测试
3. 安全测试
4. 部署到Kubernetes集群

---

**注意**: 这是测试环境配置，不适用于生产环境。生产环境需要额外的安全配置、监控和备份策略。