# 停车场管理系统

## 项目概述

这是一个基于Spring Boot的停车场管理系统，使用H2内存数据库，运行在Java 8环境下。系统提供车辆进出管理、停车位管理、费用计算等核心功能。

## 技术栈

- **Java**: 8
- **框架**: Spring Boot 2.7.18
- **数据库**: H2 (内存数据库)
- **构建工具**: Maven
- **测试框架**: JUnit 5, Mockito
- **API文档**: Swagger/OpenAPI
- **容器化**: Docker
- **编排平台**: Kubernetes
- **包管理**: Helm
- **监控**: Prometheus + Grafana

## 系统架构

### 核心组件

1. **ParkingLot (停车场)**: 管理停车位和车辆
2. **ParkingSpace (停车位)**: 表示单个停车位
3. **Vehicle (车辆)**: 车辆信息
4. **ParkingTicket (停车票)**: 停车凭证
5. **FeeCalculator (费用计算器)**: 计算停车费用

### 业务流程

```gherkin
Feature: 停车场管理系统
  作为停车场管理员
  我希望能够管理车辆的进出
  以便有效管理停车场资源

  Scenario: 车辆进入停车场
    Given 停车场有可用停车位
    When 车辆请求进入停车场
    Then 系统分配停车位
    And 生成停车票
    And 更新停车位状态为占用

  Scenario: 车辆离开停车场
    Given 车辆已在停车场内
    When 车辆请求离开停车场
    Then 系统计算停车费用
    And 释放停车位
    And 更新停车位状态为可用

  Scenario: 查询停车场状态
    Given 停车场已初始化
    When 查询停车场状态
    Then 返回总停车位数量
    And 返回可用停车位数量
    And 返回已占用停车位数量
```

## API接口

### 车辆管理
- `POST /api/vehicles/enter` - 车辆进入
- `POST /api/vehicles/exit` - 车辆离开
- `GET /api/vehicles/{ticketId}` - 查询车辆信息

### 停车场管理
- `GET /api/parking-lot/status` - 查询停车场状态
- `GET /api/parking-lot/spaces` - 查询所有停车位
- `POST /api/parking-lot/spaces` - 添加停车位

## 数据模型

### 停车位 (ParkingSpace)
- id: 停车位ID
- spaceNumber: 停车位编号
- spaceType: 停车位类型 (COMPACT, REGULAR, LARGE)
- status: 状态 (AVAILABLE, OCCUPIED)

### 车辆 (Vehicle)
- licensePlate: 车牌号
- vehicleType: 车辆类型 (MOTORCYCLE, CAR, TRUCK)

### 停车票 (ParkingTicket)
- ticketId: 票据ID
- licensePlate: 车牌号
- spaceId: 停车位ID
- entryTime: 进入时间
- exitTime: 离开时间
- fee: 停车费用

## 🚀 快速开始

### 环境要求
- Java 8+
- Maven 3.6+
- Docker (可选)
- Kubernetes (可选)

### 方式零：容器测试环境（推荐）

**自动化容器测试**
```bash
# 给脚本执行权限
chmod +x test-container.sh

# 运行完整测试（包含构建、启动、测试）
./test-container.sh
```

**使用Docker Compose**
```bash
# 启动测试环境
docker-compose -f docker-compose.test.yml up -d

# 查看日志
docker-compose -f docker-compose.test.yml logs -f

# 停止环境
docker-compose -f docker-compose.test.yml down
```

**API测试**
```bash
# 给脚本执行权限
chmod +x api-test.sh

# 运行API测试
./api-test.sh
```

> 📖 详细的容器测试指南请参考：[CONTAINER_TEST_GUIDE.md](CONTAINER_TEST_GUIDE.md)

### 方式一：本地运行
```bash
# 使用启动脚本
./run.sh build
./run.sh run

# 或手动执行
mvn clean package -DskipTests
java -jar target/parking-system-1.0.0.jar
```

### 方式二：Docker 运行
```bash
# 使用启动脚本
./run.sh docker

# 或手动执行
docker build -t parking-system:1.0.0 .
docker run -p 8080:8080 parking-system:1.0.0
```

### 方式三：Kubernetes 部署
```bash
# 设置本地 K8s 环境 (可选)
./run.sh k8s-setup minikube

# 一键部署
./run.sh k8s-deploy

# 或使用原生 kubectl
kubectl apply -f k8s/

# 或使用 Helm
helm install parking-system ./helm
```

### 访问应用
- 应用地址: http://localhost:8080 (本地/Docker) 或 http://parking-system.local (K8s)
- API文档: http://localhost:8080/swagger-ui/ 
- H2控制台: http://localhost:8080/h2-console
- 健康检查: http://localhost:8080/actuator/health

### 运行测试
```bash
# 使用启动脚本
./run.sh test

# 或手动执行
mvn test                              # 运行所有测试
mvn test -Dtest="*UnitTest"          # 运行单元测试
mvn test -Dtest="*IntegrationTest"   # 运行集成测试
```

## 费用计算规则

- 基础费用: 前2小时 5元
- 超时费用: 每小时 3元
- 最高费用: 每天 50元

## 📁 项目结构

```
parking-system/
├── src/                                    # 源代码目录
│   ├── main/
│   │   ├── java/com/parking/
│   │   │   ├── ParkingSystemApplication.java
│   │   │   ├── controller/                 # REST 控制器
│   │   │   ├── service/                    # 业务逻辑层
│   │   │   ├── repository/                 # 数据访问层
│   │   │   ├── model/                      # 实体模型
│   │   │   ├── dto/                        # 数据传输对象
│   │   │   └── config/                     # 配置类
│   │   └── resources/
│   │       ├── application.yml             # 应用配置
│   │       └── data.sql                    # 初始化数据
│   └── test/                               # 测试代码
│       └── java/com/parking/
│           ├── controller/                 # 控制器测试
│           ├── service/                    # 服务测试
│           ├── model/                      # 模型测试
│           └── integration/                # 集成测试
├── k8s/                                    # Kubernetes 配置
│   ├── namespace.yaml                      # 命名空间
│   ├── configmap.yaml                      # 配置映射
│   ├── deployment.yaml                     # 部署配置
│   ├── service.yaml                        # 服务配置
│   ├── ingress.yaml                        # 入口配置
│   ├── hpa.yaml                           # 自动扩缩容
│   ├── servicemonitor.yaml                # Prometheus 监控
│   ├── networkpolicy.yaml                 # 网络策略
│   ├── poddisruptionbudget.yaml           # Pod 中断预算
│   └── kustomization.yaml                 # Kustomize 配置
├── helm/                                   # Helm Chart
│   ├── Chart.yaml                         # Chart 信息
│   ├── values.yaml                        # 默认配置
│   └── templates/                         # K8s 模板
├── scripts/                                # 自动化脚本
│   ├── build-and-deploy.sh               # 构建部署脚本
│   └── local-k8s-setup.sh                # 本地 K8s 设置
├── Dockerfile                              # Docker 镜像构建
├── run.sh                                  # 项目启动脚本
├── KUBERNETES.md                           # K8s 部署指南
├── PROJECT_STRUCTURE.md                   # 项目结构说明
└── pom.xml                                 # Maven 配置
```

## ☸️ Kubernetes 特性

本项目已完全 **Kubernetes 化**，支持生产级部署：

### 🎯 核心特性
- ✅ **高可用部署**: 多副本 + Pod 中断预算
- ✅ **自动扩缩容**: 基于 CPU/内存的 HPA
- ✅ **健康检查**: 启动/存活/就绪探针
- ✅ **配置管理**: ConfigMap 外部化配置
- ✅ **网络安全**: NetworkPolicy 网络隔离
- ✅ **监控集成**: Prometheus + ServiceMonitor
- ✅ **负载均衡**: Service + Ingress 路由

### 🛠️ 部署方式
1. **自动化脚本**: 一键构建和部署
2. **原生 YAML**: kubectl 直接部署  
3. **Helm Chart**: 参数化部署
4. **Kustomize**: 多环境配置管理

### 📊 监控和运维
- 应用指标: `/actuator/prometheus`
- 健康检查: `/actuator/health`
- 日志聚合: 结构化日志输出
- 资源监控: CPU/内存使用情况

详细部署指南请参考: [KUBERNETES.md](KUBERNETES.md)