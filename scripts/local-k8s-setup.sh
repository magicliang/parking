#!/bin/bash

# 本地 Kubernetes 环境设置脚本
# 支持 minikube, kind, k3s 等本地 Kubernetes 环境

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

print_message() {
    local color=$1
    local message=$2
    echo -e "${color}[$(date +'%Y-%m-%d %H:%M:%S')] ${message}${NC}"
}

# 检查并安装 minikube
setup_minikube() {
    print_message $BLUE "设置 Minikube 环境..."
    
    if ! command -v minikube &> /dev/null; then
        print_message $YELLOW "Minikube 未安装，请先安装 Minikube"
        echo "安装命令 (Linux):"
        echo "curl -LO https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64"
        echo "sudo install minikube-linux-amd64 /usr/local/bin/minikube"
        exit 1
    fi
    
    # 启动 minikube
    print_message $YELLOW "启动 Minikube..."
    minikube start --cpus=2 --memory=4096 --driver=docker
    
    # 启用必要的插件
    print_message $YELLOW "启用 Minikube 插件..."
    minikube addons enable ingress
    minikube addons enable metrics-server
    
    # 配置 Docker 环境
    eval $(minikube docker-env)
    
    print_message $GREEN "Minikube 环境设置完成"
}

# 检查并安装 kind
setup_kind() {
    print_message $BLUE "设置 Kind 环境..."
    
    if ! command -v kind &> /dev/null; then
        print_message $YELLOW "Kind 未安装，请先安装 Kind"
        echo "安装命令:"
        echo "curl -Lo ./kind https://kind.sigs.k8s.io/dl/v0.20.0/kind-linux-amd64"
        echo "chmod +x ./kind"
        echo "sudo mv ./kind /usr/local/bin/kind"
        exit 1
    fi
    
    # 创建 kind 集群配置
    cat > kind-config.yaml << EOF
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4
nodes:
- role: control-plane
  kubeadmConfigPatches:
  - |
    kind: InitConfiguration
    nodeRegistration:
      kubeletExtraArgs:
        node-labels: "ingress-ready=true"
  extraPortMappings:
  - containerPort: 80
    hostPort: 80
    protocol: TCP
  - containerPort: 443
    hostPort: 443
    protocol: TCP
- role: worker
EOF
    
    # 创建集群
    print_message $YELLOW "创建 Kind 集群..."
    kind create cluster --config kind-config.yaml --name parking-system
    
    # 安装 ingress controller
    print_message $YELLOW "安装 Ingress Controller..."
    kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/main/deploy/static/provider/kind/deploy.yaml
    
    # 等待 ingress controller 就绪
    kubectl wait --namespace ingress-nginx \
        --for=condition=ready pod \
        --selector=app.kubernetes.io/component=controller \
        --timeout=90s
    
    print_message $GREEN "Kind 环境设置完成"
}

# 安装必要的 Kubernetes 组件
install_k8s_components() {
    print_message $BLUE "安装 Kubernetes 组件..."
    
    # 安装 metrics-server (如果不存在)
    if ! kubectl get deployment metrics-server -n kube-system &> /dev/null; then
        print_message $YELLOW "安装 Metrics Server..."
        kubectl apply -f https://github.com/kubernetes-sigs/metrics-server/releases/latest/download/components.yaml
        
        # 为本地环境修补 metrics-server
        kubectl patch deployment metrics-server -n kube-system --type='json' \
            -p='[{"op": "add", "path": "/spec/template/spec/containers/0/args/-", "value": "--kubelet-insecure-tls"}]'
    fi
    
    print_message $GREEN "Kubernetes 组件安装完成"
}

# 配置本地 DNS
configure_local_dns() {
    print_message $BLUE "配置本地 DNS..."
    
    local ingress_ip=""
    
    # 获取 Ingress IP
    if command -v minikube &> /dev/null && minikube status &> /dev/null; then
        ingress_ip=$(minikube ip)
    elif command -v kind &> /dev/null; then
        ingress_ip="127.0.0.1"
    else
        ingress_ip="127.0.0.1"
    fi
    
    print_message $YELLOW "请将以下内容添加到 /etc/hosts 文件:"
    echo "$ingress_ip parking-system.local"
    
    # 尝试自动添加 (需要 sudo 权限)
    if [ "$EUID" -eq 0 ]; then
        echo "$ingress_ip parking-system.local" >> /etc/hosts
        print_message $GREEN "已自动添加到 /etc/hosts"
    else
        print_message $YELLOW "请手动执行以下命令添加 hosts 记录:"
        echo "echo '$ingress_ip parking-system.local' | sudo tee -a /etc/hosts"
    fi
}

# 显示环境信息
show_environment_info() {
    print_message $BLUE "Kubernetes 环境信息:"
    echo "=================================="
    kubectl cluster-info
    echo ""
    kubectl get nodes
    echo ""
    print_message $GREEN "环境设置完成！"
    echo ""
    echo "下一步:"
    echo "1. 运行部署脚本: ./scripts/build-and-deploy.sh"
    echo "2. 访问应用: http://parking-system.local"
    echo "=================================="
}

# 清理环境
cleanup_environment() {
    print_message $YELLOW "清理本地 Kubernetes 环境..."
    
    if command -v minikube &> /dev/null; then
        minikube delete
    fi
    
    if command -v kind &> /dev/null; then
        kind delete cluster --name parking-system
    fi
    
    # 清理 hosts 文件
    if [ -f /etc/hosts ]; then
        sudo sed -i '/parking-system.local/d' /etc/hosts
    fi
    
    print_message $GREEN "环境清理完成"
}

# 主函数
main() {
    case "${1:-minikube}" in
        "minikube")
            setup_minikube
            install_k8s_components
            configure_local_dns
            show_environment_info
            ;;
        "kind")
            setup_kind
            install_k8s_components
            configure_local_dns
            show_environment_info
            ;;
        "cleanup")
            cleanup_environment
            ;;
        "info")
            show_environment_info
            ;;
        *)
            echo "用法: $0 [minikube|kind|cleanup|info]"
            echo "  minikube - 设置 Minikube 环境 (默认)"
            echo "  kind     - 设置 Kind 环境"
            echo "  cleanup  - 清理本地环境"
            echo "  info     - 显示环境信息"
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"