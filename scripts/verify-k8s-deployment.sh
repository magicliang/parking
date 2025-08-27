#!/bin/bash

# Kubernetes 部署验证脚本
# 用于验证停车场系统在 Kubernetes 中的部署状态

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 配置
NAMESPACE="parking-system"
APP_NAME="parking-system"
TIMEOUT=300

print_message() {
    local color=$1
    local message=$2
    echo -e "${color}[$(date +'%Y-%m-%d %H:%M:%S')] ${message}${NC}"
}

print_header() {
    echo -e "${BLUE}"
    echo "=================================================="
    echo "    停车场系统 Kubernetes 部署验证"
    echo "=================================================="
    echo -e "${NC}"
}

check_kubectl() {
    if ! command -v kubectl &> /dev/null; then
        print_message $RED "错误: kubectl 未安装"
        exit 1
    fi
    
    if ! kubectl cluster-info &> /dev/null; then
        print_message $RED "错误: 无法连接到 Kubernetes 集群"
        exit 1
    fi
    
    print_message $GREEN "kubectl 连接正常"
}

check_namespace() {
    print_message $BLUE "检查命名空间..."
    
    if kubectl get namespace $NAMESPACE &> /dev/null; then
        print_message $GREEN "命名空间 $NAMESPACE 存在"
        return 0
    else
        print_message $RED "命名空间 $NAMESPACE 不存在"
        return 1
    fi
}

check_deployment() {
    print_message $BLUE "检查 Deployment..."
    
    if ! kubectl get deployment $APP_NAME -n $NAMESPACE &> /dev/null; then
        print_message $RED "Deployment $APP_NAME 不存在"
        return 1
    fi
    
    local ready_replicas=$(kubectl get deployment $APP_NAME -n $NAMESPACE -o jsonpath='{.status.readyReplicas}')
    local desired_replicas=$(kubectl get deployment $APP_NAME -n $NAMESPACE -o jsonpath='{.spec.replicas}')
    
    if [ "$ready_replicas" = "$desired_replicas" ] && [ "$ready_replicas" != "" ]; then
        print_message $GREEN "Deployment 状态正常: $ready_replicas/$desired_replicas 副本就绪"
        return 0
    else
        print_message $YELLOW "Deployment 状态: $ready_replicas/$desired_replicas 副本就绪"
        return 1
    fi
}

check_pods() {
    print_message $BLUE "检查 Pods..."
    
    local pods=$(kubectl get pods -n $NAMESPACE -l app=$APP_NAME --no-headers)
    if [ -z "$pods" ]; then
        print_message $RED "没有找到 Pods"
        return 1
    fi
    
    local total_pods=0
    local running_pods=0
    
    while IFS= read -r line; do
        if [ -n "$line" ]; then
            total_pods=$((total_pods + 1))
            local status=$(echo $line | awk '{print $3}')
            if [ "$status" = "Running" ]; then
                running_pods=$((running_pods + 1))
            fi
        fi
    done <<< "$pods"
    
    if [ $running_pods -eq $total_pods ] && [ $total_pods -gt 0 ]; then
        print_message $GREEN "Pods 状态正常: $running_pods/$total_pods 运行中"
        return 0
    else
        print_message $YELLOW "Pods 状态: $running_pods/$total_pods 运行中"
        kubectl get pods -n $NAMESPACE -l app=$APP_NAME
        return 1
    fi
}

check_service() {
    print_message $BLUE "检查 Service..."
    
    if ! kubectl get service ${APP_NAME}-service -n $NAMESPACE &> /dev/null; then
        print_message $RED "Service ${APP_NAME}-service 不存在"
        return 1
    fi
    
    local endpoints=$(kubectl get endpoints ${APP_NAME}-service -n $NAMESPACE -o jsonpath='{.subsets[0].addresses}')
    if [ "$endpoints" != "" ] && [ "$endpoints" != "null" ]; then
        print_message $GREEN "Service 状态正常，有可用端点"
        return 0
    else
        print_message $RED "Service 没有可用端点"
        return 1
    fi
}

check_ingress() {
    print_message $BLUE "检查 Ingress..."
    
    if ! kubectl get ingress ${APP_NAME}-ingress -n $NAMESPACE &> /dev/null; then
        print_message $YELLOW "Ingress ${APP_NAME}-ingress 不存在 (可选组件)"
        return 0
    fi
    
    local ingress_ip=$(kubectl get ingress ${APP_NAME}-ingress -n $NAMESPACE -o jsonpath='{.status.loadBalancer.ingress[0].ip}')
    if [ "$ingress_ip" != "" ] && [ "$ingress_ip" != "null" ]; then
        print_message $GREEN "Ingress 状态正常，IP: $ingress_ip"
        return 0
    else
        print_message $YELLOW "Ingress 正在获取 IP 地址..."
        return 1
    fi
}

check_hpa() {
    print_message $BLUE "检查 HPA..."
    
    if ! kubectl get hpa ${APP_NAME}-hpa -n $NAMESPACE &> /dev/null; then
        print_message $YELLOW "HPA ${APP_NAME}-hpa 不存在 (可选组件)"
        return 0
    fi
    
    local current_replicas=$(kubectl get hpa ${APP_NAME}-hpa -n $NAMESPACE -o jsonpath='{.status.currentReplicas}')
    if [ "$current_replicas" != "" ] && [ "$current_replicas" != "null" ]; then
        print_message $GREEN "HPA 状态正常，当前副本数: $current_replicas"
        return 0
    else
        print_message $YELLOW "HPA 正在初始化..."
        return 1
    fi
}

test_health_endpoint() {
    print_message $BLUE "测试健康检查端点..."
    
    # 获取一个运行中的 Pod
    local pod_name=$(kubectl get pods -n $NAMESPACE -l app=$APP_NAME --field-selector=status.phase=Running -o jsonpath='{.items[0].metadata.name}')
    
    if [ -z "$pod_name" ]; then
        print_message $RED "没有找到运行中的 Pod"
        return 1
    fi
    
    # 测试健康检查端点
    if kubectl exec -n $NAMESPACE $pod_name -- wget --spider -q http://localhost:8080/actuator/health; then
        print_message $GREEN "健康检查端点响应正常"
        return 0
    else
        print_message $RED "健康检查端点无响应"
        return 1
    fi
}

test_api_endpoint() {
    print_message $BLUE "测试 API 端点..."
    
    local pod_name=$(kubectl get pods -n $NAMESPACE -l app=$APP_NAME --field-selector=status.phase=Running -o jsonpath='{.items[0].metadata.name}')
    
    if [ -z "$pod_name" ]; then
        print_message $RED "没有找到运行中的 Pod"
        return 1
    fi
    
    # 测试停车场状态 API
    if kubectl exec -n $NAMESPACE $pod_name -- wget --spider -q http://localhost:8080/api/parking-lot/status; then
        print_message $GREEN "API 端点响应正常"
        return 0
    else
        print_message $RED "API 端点无响应"
        return 1
    fi
}

show_access_info() {
    print_message $BLUE "访问信息:"
    echo "=================================="
    
    # 检查 Ingress
    if kubectl get ingress ${APP_NAME}-ingress -n $NAMESPACE &> /dev/null; then
        local ingress_ip=$(kubectl get ingress ${APP_NAME}-ingress -n $NAMESPACE -o jsonpath='{.status.loadBalancer.ingress[0].ip}')
        if [ "$ingress_ip" != "" ] && [ "$ingress_ip" != "null" ]; then
            echo "通过 Ingress 访问:"
            echo "  主页: http://parking-system.local"
            echo "  API 文档: http://parking-system.local/swagger-ui/"
            echo "  H2 控制台: http://parking-system.local/h2-console"
            echo "  健康检查: http://parking-system.local/actuator/health"
            echo ""
            echo "请确保 hosts 文件包含:"
            echo "  $ingress_ip parking-system.local"
        fi
    fi
    
    echo "通过端口转发访问:"
    echo "  kubectl port-forward -n $NAMESPACE svc/${APP_NAME}-service 8080:8080"
    echo "  然后访问: http://localhost:8080"
    echo ""
    echo "管理命令:"
    echo "  kubectl get all -n $NAMESPACE"
    echo "  kubectl logs -f deployment/$APP_NAME -n $NAMESPACE"
    echo "  kubectl describe pod <pod-name> -n $NAMESPACE"
    echo "=================================="
}

show_summary() {
    local total_checks=$1
    local passed_checks=$2
    
    echo ""
    print_message $BLUE "验证总结:"
    echo "=================================="
    echo "总检查项: $total_checks"
    echo "通过检查: $passed_checks"
    echo "失败检查: $((total_checks - passed_checks))"
    
    if [ $passed_checks -eq $total_checks ]; then
        print_message $GREEN "✅ 所有检查通过，部署成功！"
        echo "=================================="
        show_access_info
        return 0
    else
        print_message $YELLOW "⚠️  部分检查未通过，请检查相关组件"
        echo "=================================="
        return 1
    fi
}

# 主验证流程
main() {
    print_header
    
    # 基础检查
    check_kubectl
    
    local total_checks=0
    local passed_checks=0
    
    # 核心组件检查
    checks=(
        "check_namespace"
        "check_deployment" 
        "check_pods"
        "check_service"
        "check_ingress"
        "check_hpa"
        "test_health_endpoint"
        "test_api_endpoint"
    )
    
    for check in "${checks[@]}"; do
        total_checks=$((total_checks + 1))
        if $check; then
            passed_checks=$((passed_checks + 1))
        fi
        echo ""
    done
    
    # 显示总结
    show_summary $total_checks $passed_checks
}

# 执行主函数
main "$@"