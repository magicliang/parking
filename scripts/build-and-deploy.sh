#!/bin/bash

# 停车场系统 Kubernetes 部署脚本
# 作者: With AI Assistant
# 版本: 1.0.0

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 配置变量
APP_NAME="parking-system"
APP_VERSION="1.0.0"
NAMESPACE="parking-system"
DOCKER_REGISTRY=${DOCKER_REGISTRY:-""}
KUBECONFIG=${KUBECONFIG:-"~/.kube/config"}

# 函数：打印带颜色的消息
print_message() {
    local color=$1
    local message=$2
    echo -e "${color}[$(date +'%Y-%m-%d %H:%M:%S')] ${message}${NC}"
}

# 函数：检查命令是否存在
check_command() {
    if ! command -v $1 &> /dev/null; then
        print_message $RED "错误: $1 命令未找到，请先安装"
        exit 1
    fi
}

# 函数：检查必要的工具
check_prerequisites() {
    print_message $BLUE "检查必要工具..."
    check_command "mvn"
    check_command "docker"
    check_command "kubectl"
    
    # 检查 kubectl 连接
    if ! kubectl cluster-info &> /dev/null; then
        print_message $RED "错误: 无法连接到 Kubernetes 集群"
        exit 1
    fi
    
    print_message $GREEN "所有必要工具检查通过"
}

# 函数：构建应用
build_application() {
    print_message $BLUE "开始构建应用..."
    
    # Maven 构建
    print_message $YELLOW "执行 Maven 构建..."
    mvn clean package -DskipTests
    
    if [ ! -f "target/${APP_NAME}-${APP_VERSION}.jar" ]; then
        print_message $RED "错误: JAR 文件构建失败"
        exit 1
    fi
    
    print_message $GREEN "应用构建完成"
}

# 函数：构建 Docker 镜像
build_docker_image() {
    print_message $BLUE "开始构建 Docker 镜像..."
    
    local image_tag="${DOCKER_REGISTRY}${APP_NAME}:${APP_VERSION}"
    
    docker build -t $image_tag .
    docker tag $image_tag "${DOCKER_REGISTRY}${APP_NAME}:latest"
    
    print_message $GREEN "Docker 镜像构建完成: $image_tag"
    
    # 如果设置了 registry，推送镜像
    if [ ! -z "$DOCKER_REGISTRY" ]; then
        print_message $BLUE "推送镜像到 registry..."
        docker push $image_tag
        docker push "${DOCKER_REGISTRY}${APP_NAME}:latest"
        print_message $GREEN "镜像推送完成"
    fi
}

# 函数：部署到 Kubernetes
deploy_to_kubernetes() {
    print_message $BLUE "开始部署到 Kubernetes..."
    
    # 创建命名空间（如果不存在）
    kubectl apply -f k8s/namespace.yaml
    
    # 等待命名空间创建完成
    kubectl wait --for=condition=Active namespace/$NAMESPACE --timeout=30s
    
    # 应用所有配置
    print_message $YELLOW "应用 Kubernetes 配置..."
    kubectl apply -f k8s/
    
    # 等待部署完成
    print_message $YELLOW "等待部署完成..."
    kubectl rollout status deployment/$APP_NAME -n $NAMESPACE --timeout=300s
    
    print_message $GREEN "Kubernetes 部署完成"
}

# 函数：验证部署
verify_deployment() {
    print_message $BLUE "验证部署状态..."
    
    # 检查 Pod 状态
    print_message $YELLOW "检查 Pod 状态..."
    kubectl get pods -n $NAMESPACE -l app=$APP_NAME
    
    # 检查服务状态
    print_message $YELLOW "检查服务状态..."
    kubectl get svc -n $NAMESPACE
    
    # 检查 Ingress 状态
    print_message $YELLOW "检查 Ingress 状态..."
    kubectl get ingress -n $NAMESPACE
    
    # 健康检查
    print_message $YELLOW "执行健康检查..."
    local pod_name=$(kubectl get pods -n $NAMESPACE -l app=$APP_NAME -o jsonpath='{.items[0].metadata.name}')
    
    if [ ! -z "$pod_name" ]; then
        kubectl exec -n $NAMESPACE $pod_name -- wget --spider -q http://localhost:8080/actuator/health
        if [ $? -eq 0 ]; then
            print_message $GREEN "健康检查通过"
        else
            print_message $YELLOW "健康检查失败，但部署可能仍在启动中"
        fi
    fi
    
    print_message $GREEN "部署验证完成"
}

# 函数：显示访问信息
show_access_info() {
    print_message $BLUE "部署信息:"
    echo "=================================="
    echo "应用名称: $APP_NAME"
    echo "版本: $APP_VERSION"
    echo "命名空间: $NAMESPACE"
    echo ""
    echo "访问方式:"
    echo "1. 通过 Ingress (需要配置 hosts):"
    echo "   http://parking-system.local"
    echo ""
    echo "2. 通过端口转发:"
    echo "   kubectl port-forward -n $NAMESPACE svc/${APP_NAME}-service 8080:8080"
    echo "   然后访问: http://localhost:8080"
    echo ""
    echo "3. API 文档:"
    echo "   http://parking-system.local/swagger-ui/"
    echo ""
    echo "4. H2 控制台:"
    echo "   http://parking-system.local/h2-console"
    echo ""
    echo "监控命令:"
    echo "kubectl get all -n $NAMESPACE"
    echo "kubectl logs -f deployment/$APP_NAME -n $NAMESPACE"
    echo "=================================="
}

# 函数：清理部署
cleanup_deployment() {
    print_message $YELLOW "清理 Kubernetes 部署..."
    kubectl delete namespace $NAMESPACE --ignore-not-found=true
    print_message $GREEN "清理完成"
}

# 主函数
main() {
    case "${1:-deploy}" in
        "build")
            check_prerequisites
            build_application
            build_docker_image
            ;;
        "deploy")
            check_prerequisites
            build_application
            build_docker_image
            deploy_to_kubernetes
            verify_deployment
            show_access_info
            ;;
        "cleanup")
            cleanup_deployment
            ;;
        "verify")
            verify_deployment
            show_access_info
            ;;
        *)
            echo "用法: $0 [build|deploy|cleanup|verify]"
            echo "  build   - 只构建应用和镜像"
            echo "  deploy  - 完整部署流程 (默认)"
            echo "  cleanup - 清理部署"
            echo "  verify  - 验证部署状态"
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"