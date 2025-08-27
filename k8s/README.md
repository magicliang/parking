# 停车场系统 Kubernetes 部署指南

## 概述

本文档描述了如何将停车场管理系统部署到 Kubernetes 集群中。该部署方案包含了生产级别的配置，支持高可用、自动扩缩容、监控和安全策略。

## 架构图

```
┌─────────────────────────────────────────────────────────────┐
│                    Kubernetes Cluster                       │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐     │
│  │   Ingress   │    │   Service   │    │     HPA     │     │
│  │ Controller  │    │   Monitor   │    │ Autoscaler  │     │
│  └─────────────┘    └─────────────┘    └─────────────┘     │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────┐ │
│  │                   Service Layer                         │ │
│  │  ┌─────────────┐              ┌─────────────┐          │ │
│  │  │   Service   │◄────────────►│   Ingress   │          │ │
│  │  │             │              │             │          │ │
│  │  └─────────────┘              └─────────────┘          │ │
│  └─────────────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────┐ │
│  │                Application Layer                        │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐    │ │
│  │  │    Pod 1    │  │    Pod 2    │  │    Pod N    │    │ │
│  │  │             │  │             │  │             │    │ │
│  │  │ Parking     │  │ Parking     │  │ Parking     │    │ │
│  │  │ System      │  │ System      │  │ System      │    │ │
│  │  │             │  │             │  │             │    │ │
│  │  └─────────────┘  └─────────────┘  └─────────────┘    │ │
│  └─────────────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────────┐ │
│  │                Configuration Layer                      │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐    │ │
│  │  │ ConfigMap   │  │ NetworkPolicy│ │     PDB     │    │ │
│  │  └─────────────┘  └─────────────┘  └─────────────┘    │ │
│  └─────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

## 组件说明

### 核心组件

| 组件 | 文件 | 描述 |
|------|------|------|
| Namespace | `namespace.yaml` | 资源隔离命名空间 |
| ConfigMap | `configmap.yaml` | 应用配置管理 |
| Deployment | `deployment.yaml` | 应用部署和副本管理 |
| Service | `service.yaml` | 服务发现和负载均衡 |
| Ingress | `ingress.yaml` | 外部访问路由 |

### 扩展组件

| 组件 | 文件 | 描述 |
|------|------|------|
| HPA | `hpa.yaml` | 水平自动扩缩容 |
| ServiceMonitor | `servicemonitor.yaml` | Prometheus 监控配置 |
| NetworkPolicy | `networkpolicy.yaml` | 网络安全策略 |
| PodDisruptionBudget | `poddisruptionbudget.yaml` | Pod 中断预算 |

## 部署要求

### 系统要求

- Kubernetes 1.20+
- 至少 2 个工作节点
- 每个节点至少 2GB 内存
- 支持 LoadBalancer 或 Ingress Controller

### 必要组件

- **Ingress Controller**: nginx-ingress (推荐)
- **Metrics Server**: 用于 HPA 功能
- **Prometheus** (可选): 用于监控

## 快速部署

### 1. 准备环境

```bash
# 克隆项目
git clone <repository-url>
cd parking-system

# 给脚本执行权限
chmod +x scripts/*.sh
```

### 2. 本地环境设置 (可选)

如果使用本地 Kubernetes 环境：

```bash
# 使用 Minikube
./scripts/local-k8s-setup.sh minikube

# 或使用 Kind
./scripts/local-k8s-setup.sh kind
```

### 3. 构建和部署

```bash
# 完整部署
./scripts/build-and-deploy.sh deploy

# 或分步执行
./scripts/build-and-deploy.sh build    # 只构建
./scripts/build-and-deploy.sh deploy   # 完整部署
```

### 4. 验证部署

```bash
# 检查部署状态
./scripts/build-and-deploy.sh verify

# 手动检查
kubectl get all -n parking-system
```

## 手动部署

如果不使用自动化脚本，可以手动执行以下步骤：

### 1. 构建应用

```bash
# Maven 构建
mvn clean package -DskipTests

# 构建 Docker 镜像
docker build -t parking-system:1.0.0 .
```

### 2. 部署到 Kubernetes

```bash
# 应用所有配置
kubectl apply -f k8s/

# 或使用 Kustomize
kubectl apply -k k8s/
```

### 3. 等待部署完成

```bash
# 等待 Deployment 就绪
kubectl rollout status deployment/parking-system -n parking-system

# 检查 Pod 状态
kubectl get pods -n parking-system
```

## 访问应用

### 通过 Ingress 访问

1. 确保 Ingress Controller 已安装
2. 配置 DNS 或 hosts 文件：
   ```
   <INGRESS_IP> parking-system.local
   ```
3. 访问应用：
   - 主页: http://parking-system.local
   - API 文档: http://parking-system.local/swagger-ui/
   - H2 控制台: http://parking-system.local/h2-console

### 通过端口转发访问

```bash
# 转发服务端口
kubectl port-forward -n parking-system svc/parking-system-service 8080:8080

# 访问应用
curl http://localhost:8080/actuator/health
```

## 配置说明

### 资源配置

```yaml
resources:
  requests:
    memory: "256Mi"
    cpu: "250m"
  limits:
    memory: "512Mi"
    cpu: "500m"
```

### 自动扩缩容配置

```yaml
minReplicas: 2
maxReplicas: 10
metrics:
- type: Resource
  resource:
    name: cpu
    target:
      type: Utilization
      averageUtilization: 70
```

### 健康检查配置

```yaml
livenessProbe:
  httpGet:
    path: /actuator/health/liveness
    port: 8080
  initialDelaySeconds: 60
  periodSeconds: 30

readinessProbe:
  httpGet:
    path: /actuator/health/readiness
    port: 8080
  initialDelaySeconds: 30
  periodSeconds: 10
```

## 监控和日志

### 查看应用日志

```bash
# 查看所有 Pod 日志
kubectl logs -f deployment/parking-system -n parking-system

# 查看特定 Pod 日志
kubectl logs -f <pod-name> -n parking-system
```

### 监控指标

如果安装了 Prometheus，可以通过以下端点获取指标：

- 应用指标: `/actuator/prometheus`
- 健康检查: `/actuator/health`
- 应用信息: `/actuator/info`

### 性能监控

```bash
# 查看资源使用情况
kubectl top pods -n parking-system
kubectl top nodes

# 查看 HPA 状态
kubectl get hpa -n parking-system
```

## 故障排除

### 常见问题

1. **Pod 启动失败**
   ```bash
   kubectl describe pod <pod-name> -n parking-system
   kubectl logs <pod-name> -n parking-system
   ```

2. **服务无法访问**
   ```bash
   kubectl get svc -n parking-system
   kubectl describe svc parking-system-service -n parking-system
   ```

3. **Ingress 配置问题**
   ```bash
   kubectl get ingress -n parking-system
   kubectl describe ingress parking-system-ingress -n parking-system
   ```

### 调试命令

```bash
# 进入 Pod 调试
kubectl exec -it <pod-name> -n parking-system -- /bin/sh

# 查看事件
kubectl get events -n parking-system --sort-by='.lastTimestamp'

# 查看资源配额
kubectl describe quota -n parking-system
```

## 升级和回滚

### 应用升级

```bash
# 更新镜像
kubectl set image deployment/parking-system parking-system=parking-system:1.1.0 -n parking-system

# 查看升级状态
kubectl rollout status deployment/parking-system -n parking-system
```

### 回滚操作

```bash
# 查看历史版本
kubectl rollout history deployment/parking-system -n parking-system

# 回滚到上一版本
kubectl rollout undo deployment/parking-system -n parking-system

# 回滚到指定版本
kubectl rollout undo deployment/parking-system --to-revision=2 -n parking-system
```

## 清理部署

### 完全清理

```bash
# 使用脚本清理
./scripts/build-and-deploy.sh cleanup

# 手动清理
kubectl delete namespace parking-system
```

### 部分清理

```bash
# 只删除应用，保留配置
kubectl delete deployment,service,ingress -n parking-system -l app=parking-system

# 删除特定资源
kubectl delete -f k8s/deployment.yaml
```

## 生产环境建议

### 安全配置

1. 使用非 root 用户运行容器
2. 配置 NetworkPolicy 限制网络访问
3. 启用 RBAC 权限控制
4. 使用 Secrets 管理敏感信息

### 高可用配置

1. 设置多个副本 (replicas >= 2)
2. 配置 PodDisruptionBudget
3. 使用反亲和性规则分散 Pod
4. 配置资源请求和限制

### 监控配置

1. 集成 Prometheus 监控
2. 配置告警规则
3. 设置日志聚合
4. 监控关键业务指标

## 支持和维护

如有问题，请检查：

1. [项目文档](../README.md)
2. [API 文档](../API_EXAMPLES.md)
3. [设计文档](../DESIGN.md)

或提交 Issue 到项目仓库。