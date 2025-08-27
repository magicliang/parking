# 停车场系统项目结构

## 📁 项目目录结构

```
parking-system/
├── 📄 README.md                           # 项目说明文档
├── 📄 DESIGN.md                           # 系统设计文档
├── 📄 API_EXAMPLES.md                     # API 使用示例
├── 📄 KUBERNETES.md                       # Kubernetes 部署指南
├── 📄 PROJECT_STRUCTURE.md                # 项目结构说明 (本文件)
├── 📄 pom.xml                             # Maven 项目配置
├── 📄 Dockerfile                          # Docker 镜像构建文件
├── 🔧 run.sh                              # 项目启动脚本
│
├── 📂 src/                                # 源代码目录
│   ├── 📂 main/
│   │   ├── 📂 java/com/parking/
│   │   │   ├── 📄 ParkingSystemApplication.java    # Spring Boot 主类
│   │   │   ├── 📂 config/
│   │   │   │   └── 📄 SwaggerConfig.java           # Swagger 配置
│   │   │   ├── 📂 controller/
│   │   │   │   ├── 📄 ParkingLotController.java    # 停车场控制器
│   │   │   │   └── 📄 VehicleController.java       # 车辆控制器
│   │   │   ├── 📂 dto/
│   │   │   │   ├── 📄 AddSpaceRequest.java         # 添加停车位请求
│   │   │   │   ├── 📄 VehicleEntryRequest.java     # 车辆入场请求
│   │   │   │   └── 📄 VehicleExitRequest.java      # 车辆出场请求
│   │   │   ├── 📂 model/
│   │   │   │   ├── 📄 ParkingSpace.java            # 停车位实体
│   │   │   │   ├── 📄 ParkingTicket.java           # 停车票实体
│   │   │   │   ├── 📄 Vehicle.java                 # 车辆实体
│   │   │   │   ├── 📄 SpaceStatus.java             # 停车位状态枚举
│   │   │   │   ├── 📄 SpaceType.java               # 停车位类型枚举
│   │   │   │   └── 📄 VehicleType.java             # 车辆类型枚举
│   │   │   ├── 📂 repository/
│   │   │   │   ├── 📄 ParkingSpaceRepository.java  # 停车位数据访问
│   │   │   │   └── 📄 ParkingTicketRepository.java # 停车票数据访问
│   │   │   └── 📂 service/
│   │   │       ├── 📄 ParkingLotService.java       # 停车场业务逻辑
│   │   │       └── 📄 FeeCalculatorService.java    # 费用计算服务
│   │   └── 📂 resources/
│   │       ├── 📄 application.yml                  # 应用配置文件
│   │       └── 📄 data.sql                         # 初始化数据
│   └── 📂 test/                           # 测试代码目录
│       ├── 📂 java/com/parking/
│       │   ├── 📂 controller/
│       │   │   └── 📄 VehicleControllerUnitTest.java
│       │   ├── 📂 integration/
│       │   │   └── 📄 ParkingSystemIntegrationTest.java
│       │   ├── 📂 model/
│       │   │   └── 📄 ParkingSpaceUnitTest.java
│       │   └── 📂 service/
│       │       ├── 📄 ParkingLotServiceUnitTest.java
│       │       └── 📄 FeeCalculatorServiceUnitTest.java
│       └── 📂 resources/
│           └── 📄 application-test.properties
│
├── 📂 k8s/                               # Kubernetes 配置文件
│   ├── 📄 README.md                      # K8s 部署详细说明
│   ├── 📄 namespace.yaml                 # 命名空间配置
│   ├── 📄 configmap.yaml                 # 配置映射
│   ├── 📄 deployment.yaml                # 部署配置
│   ├── 📄 service.yaml                   # 服务配置
│   ├── 📄 ingress.yaml                   # 入口配置
│   ├── 📄 hpa.yaml                       # 水平自动扩缩容
│   ├── 📄 servicemonitor.yaml            # Prometheus 监控
│   ├── 📄 networkpolicy.yaml             # 网络策略
│   ├── 📄 poddisruptionbudget.yaml       # Pod 中断预算
│   └── 📄 kustomization.yaml             # Kustomize 配置
│
├── 📂 helm/                              # Helm Chart 配置
│   ├── 📄 Chart.yaml                     # Chart 基本信息
│   ├── 📄 values.yaml                    # 默认配置值
│   └── 📂 templates/
│       ├── 📄 _helpers.tpl               # 模板辅助函数
│       └── 📄 deployment.yaml            # 部署模板
│
└── 📂 scripts/                           # 自动化脚本
    ├── 📄 build-and-deploy.sh            # 构建和部署脚本
    └── 📄 local-k8s-setup.sh             # 本地 K8s 环境设置
```

## 📋 文件说明

### 🏗️ 核心应用文件

| 文件/目录 | 描述 |
|-----------|------|
| `src/main/java/` | Java 源代码 |
| `src/main/resources/` | 配置文件和资源 |
| `src/test/` | 测试代码 |
| `pom.xml` | Maven 项目配置和依赖管理 |
| `Dockerfile` | Docker 镜像构建配置 |

### 📚 文档文件

| 文件 | 描述 |
|------|------|
| `README.md` | 项目概述和快速开始指南 |
| `DESIGN.md` | 系统架构和设计文档 |
| `API_EXAMPLES.md` | REST API 使用示例 |
| `KUBERNETES.md` | Kubernetes 部署完整指南 |
| `PROJECT_STRUCTURE.md` | 项目结构说明 (本文件) |

### ☸️ Kubernetes 文件

| 文件 | 描述 | 用途 |
|------|------|------|
| `k8s/namespace.yaml` | 命名空间 | 资源隔离 |
| `k8s/configmap.yaml` | 配置映射 | 应用配置管理 |
| `k8s/deployment.yaml` | 部署配置 | Pod 和副本管理 |
| `k8s/service.yaml` | 服务配置 | 服务发现和负载均衡 |
| `k8s/ingress.yaml` | 入口配置 | 外部访问路由 |
| `k8s/hpa.yaml` | 自动扩缩容 | 基于指标的自动扩缩容 |
| `k8s/servicemonitor.yaml` | 服务监控 | Prometheus 监控集成 |
| `k8s/networkpolicy.yaml` | 网络策略 | 网络安全控制 |
| `k8s/poddisruptionbudget.yaml` | Pod 中断预算 | 高可用性保障 |
| `k8s/kustomization.yaml` | Kustomize 配置 | 统一资源管理 |

### 📦 Helm Chart 文件

| 文件 | 描述 |
|------|------|
| `helm/Chart.yaml` | Chart 元数据 |
| `helm/values.yaml` | 默认配置值 |
| `helm/templates/` | Kubernetes 资源模板 |

### 🔧 自动化脚本

| 文件 | 描述 |
|------|------|
| `run.sh` | 项目启动脚本 (支持本地/Docker/K8s) |
| `scripts/build-and-deploy.sh` | 自动化构建和部署脚本 |
| `scripts/local-k8s-setup.sh` | 本地 Kubernetes 环境设置 |

## 🚀 使用方式

### 本地开发

```bash
# 构建和运行
./run.sh build
./run.sh run

# 运行测试
./run.sh test
```

### Docker 部署

```bash
# Docker 容器运行
./run.sh docker
```

### Kubernetes 部署

```bash
# 设置本地 K8s 环境
./run.sh k8s-setup minikube

# 部署到 Kubernetes
./run.sh k8s-deploy

# 查看状态
./run.sh status
```

### 手动 Kubernetes 部署

```bash
# 使用原生 YAML
kubectl apply -f k8s/

# 使用 Kustomize
kubectl apply -k k8s/

# 使用 Helm
helm install parking-system ./helm
```

## 🔍 关键特性

### ✅ 应用特性
- Spring Boot 2.7.18 + Java 8
- H2 内存数据库
- RESTful API 设计
- Swagger API 文档
- 完整的单元测试和集成测试

### ✅ Kubernetes 特性
- 生产级部署配置
- 水平自动扩缩容 (HPA)
- 健康检查和自愈能力
- 网络安全策略
- Prometheus 监控集成
- 高可用性保障

### ✅ 运维特性
- 多种部署方式支持
- 自动化构建和部署脚本
- 本地开发环境快速设置
- 完整的监控和日志方案
- 容器化和云原生支持

## 📊 技术栈

| 层级 | 技术 |
|------|------|
| **应用框架** | Spring Boot 2.7.18 |
| **编程语言** | Java 8 |
| **数据库** | H2 (内存数据库) |
| **构建工具** | Maven 3.6+ |
| **容器化** | Docker |
| **编排平台** | Kubernetes |
| **包管理** | Helm |
| **监控** | Prometheus + Grafana |
| **API 文档** | Swagger/OpenAPI |
| **测试框架** | JUnit 5 + Mockito |

## 🎯 部署环境支持

- ✅ 本地开发环境
- ✅ Docker 容器环境
- ✅ Minikube 本地 K8s
- ✅ Kind 本地 K8s
- ✅ 云端 Kubernetes 集群 (EKS, GKE, AKS)
- ✅ 私有云 Kubernetes 集群

---

**注意**: 这是一个完整的生产级停车场管理系统，包含了从开发到部署的完整工具链。所有配置都经过优化，可以直接用于生产环境。