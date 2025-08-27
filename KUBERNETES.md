# 停车场系统 Kubernetes 部署指南

## 🚀 概述

本项目已完全 Kubernetes 化，支持在任何 Kubernetes 集群中部署。提供了完整的生产级配置，包括高可用、自动扩缩容、监控、安全策略等特性。

## 📋 部署方式

项目提供了三种部署方式：

1. **自动化脚本部署** (推荐)
2. **原生 Kubernetes YAML 部署**
3. **Helm Chart 部署**

## 🛠️ 快速开始

### 前置要求

- Kubernetes 1.20+
- kubectl 已配置
- Docker (用于构建镜像)
- Maven 3.6+ (用于构建应用)

### 方式一：自动化脚本部署 (推荐)

```bash
# 1. 设置本地 Kubernetes 环境 (可选)
chmod +x scripts/*.sh
./scripts/local-k8s-setup.sh minikube  # 或 kind

# 2. 一键部署
./scripts/build-and-deploy.sh deploy

# 3. 验证部署
./scripts/build-and-deploy.sh verify
```

### 方式二：原生 YAML 部署

```bash
# 1. 构建应用
mvn clean package -DskipTests
docker build -t parking-system:1.0.0 .

# 2. 部署到 Kubernetes
kubectl apply -f k8s/

# 3. 等待部署完成
kubectl rollout status deployment/parking-system -n parking-system
```

### 方式三：Helm 部署

```bash
# 1. 构建应用和镜像
mvn clean package -DskipTests
docker build -t parking-system:1.0.0 .

# 2. 使用 Helm 部署
helm install parking-system ./helm

# 3. 查看状态
helm status parking-system
```

## 🏗️ 架构设计

### 系统架构图

```mermaid
graph TB
    subgraph "External Access"
        U[Users] --> I[Ingress Controller]
    end
    
    subgraph "Kubernetes Cluster"
        I --> S[Service]
        S --> P1[Pod 1]
        S --> P2[Pod 2]
        S --> P3[Pod N...]
        
        subgraph "Configuration"
            CM[ConfigMap]
            SEC[Secrets]
        end
        
        subgraph "Scaling & Monitoring"
            HPA[HPA]
            SM[ServiceMonitor]
        end
        
        subgraph "Security"
            NP[NetworkPolicy]
            PDB[PodDisruptionBudget]
        end
        
        P1 --> CM
        P2 --> CM
        P3 --> CM
        
        HPA --> P1
        HPA --> P2
        HPA --> P3
    end
    
    subgraph "Monitoring Stack"
        PROM[Prometheus]
        GRAF[Grafana]
    end
    
    SM --> PROM
    PROM --> GRAF
```

### 核心组件

| 组件 | 描述 | 配置文件 |
|------|------|----------|
| **Deployment** | 应用部署和副本管理 | `k8s/deployment.yaml` |
| **Service** | 服务发现和负载均衡 | `k8s/service.yaml` |
| **Ingress** | 外部访问路由 | `k8s/ingress.yaml` |
| **ConfigMap** | 配置管理 | `k8s/configmap.yaml` |
| **HPA** | 水平自动扩缩容 | `k8s/hpa.yaml` |
| **NetworkPolicy** | 网络安全策略 | `k8s/networkpolicy.yaml` |
| **ServiceMonitor** | Prometheus 监控 | `k8s/servicemonitor.yaml` |
| **PodDisruptionBudget** | 高可用保障 | `k8s/poddisruptionbudget.yaml` |

## 🔧 配置说明

### 资源配置

```yaml
resources:
  requests:
    memory: "256Mi"    # 最小内存需求
    cpu: "250m"        # 最小 CPU 需求
  limits:
    memory: "512Mi"    # 最大内存限制
    cpu: "500m"        # 最大 CPU 限制
```

### 自动扩缩容

```yaml
minReplicas: 2         # 最小副本数
maxReplicas: 10        # 最大副本数
targetCPUUtilization: 70%      # CPU 使用率阈值
targetMemoryUtilization: 80%   # 内存使用率阈值
```

### 健康检查

- **启动探针**: 应用启动检查
- **存活探针**: 应用运行状态检查
- **就绪探针**: 服务可用性检查

## 🌐 访问应用

### 通过 Ingress 访问

1. **配置 hosts 文件**:
   ```bash
   echo "$(kubectl get ingress parking-system-ingress -n parking-system -o jsonpath='{.status.loadBalancer.ingress[0].ip}') parking-system.local" | sudo tee -a /etc/hosts
   ```

2. **访问地址**:
   - 主页: http://parking-system.local
   - API 文档: http://parking-system.local/swagger-ui/
   - H2 控制台: http://parking-system.local/h2-console
   - 健康检查: http://parking-system.local/actuator/health

### 通过端口转发访问

```bash
kubectl port-forward -n parking-system svc/parking-system-service 8080:8080
```

然后访问: http://localhost:8080

## 📊 监控和日志

### 查看应用状态

```bash
# 查看所有资源
kubectl get all -n parking-system

# 查看 Pod 状态
kubectl get pods -n parking-system -w

# 查看服务状态
kubectl get svc -n parking-system

# 查看 HPA 状态
kubectl get hpa -n parking-system
```

### 查看日志

```bash
# 查看应用日志
kubectl logs -f deployment/parking-system -n parking-system

# 查看特定 Pod 日志
kubectl logs -f <pod-name> -n parking-system

# 查看事件
kubectl get events -n parking-system --sort-by='.lastTimestamp'
```

### 性能监控

```bash
# 查看资源使用情况
kubectl top pods -n parking-system
kubectl top nodes

# 查看详细资源信息
kubectl describe pod <pod-name> -n parking-system
```

## 🔒 安全特性

### 容器安全

- ✅ 非 root 用户运行
- ✅ 只读根文件系统
- ✅ 删除所有 Linux capabilities
- ✅ 禁止特权提升

### 网络安全

- ✅ NetworkPolicy 网络隔离
- ✅ 仅允许必要的入站和出站流量
- ✅ 服务间通信控制

### 运行时安全

- ✅ 资源限制和请求
- ✅ 健康检查和自动重启
- ✅ Pod 中断预算保障可用性

## 🚀 扩展和升级

### 手动扩容

```bash
# 扩容到 5 个副本
kubectl scale deployment parking-system --replicas=5 -n parking-system

# 查看扩容状态
kubectl get pods -n parking-system
```

### 应用升级

```bash
# 更新镜像版本
kubectl set image deployment/parking-system parking-system=parking-system:1.1.0 -n parking-system

# 查看升级进度
kubectl rollout status deployment/parking-system -n parking-system

# 查看升级历史
kubectl rollout history deployment/parking-system -n parking-system
```

### 回滚操作

```bash
# 回滚到上一版本
kubectl rollout undo deployment/parking-system -n parking-system

# 回滚到指定版本
kubectl rollout undo deployment/parking-system --to-revision=2 -n parking-system
```

## 🛠️ 故障排除

### 常见问题诊断

1. **Pod 启动失败**
   ```bash
   kubectl describe pod <pod-name> -n parking-system
   kubectl logs <pod-name> -n parking-system --previous
   ```

2. **服务无法访问**
   ```bash
   kubectl get endpoints -n parking-system
   kubectl describe svc parking-system-service -n parking-system
   ```

3. **Ingress 问题**
   ```bash
   kubectl describe ingress parking-system-ingress -n parking-system
   kubectl get ingress -n parking-system
   ```

### 调试工具

```bash
# 进入 Pod 调试
kubectl exec -it <pod-name> -n parking-system -- /bin/sh

# 网络连通性测试
kubectl run debug --image=busybox -it --rm --restart=Never -- /bin/sh

# 查看集群事件
kubectl get events --all-namespaces --sort-by='.lastTimestamp'
```

## 🧹 清理部署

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

# 使用 Helm 清理
helm uninstall parking-system
```

## 📚 相关文档

- [项目说明](README.md)
- [API 文档](API_EXAMPLES.md)
- [设计文档](DESIGN.md)
- [Kubernetes 详细配置](k8s/README.md)

## 🤝 支持

如遇到问题，请：

1. 查看 [故障排除](#-故障排除) 部分
2. 检查 [相关文档](#-相关文档)
3. 提交 Issue 到项目仓库

---

**注意**: 本部署方案已在以下环境中测试：
- Minikube 1.30+
- Kind 0.20+
- Amazon EKS 1.24+
- Google GKE 1.24+