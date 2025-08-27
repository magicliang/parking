#!/bin/bash

# 停车场管理系统启动脚本
# 支持本地运行、Docker 运行和 Kubernetes 部署

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 项目信息
PROJECT_NAME="parking-system"
VERSION="1.0.0"
JAR_FILE="target/${PROJECT_NAME}-${VERSION}.jar"

print_message() {
    local color=$1
    local message=$2
    echo -e "${color}[$(date +'%Y-%m-%d %H:%M:%S')] ${message}${NC}"
}

print_banner() {
    echo -e "${BLUE}"
    echo "=================================================="
    echo "           停车场管理系统 v${VERSION}"
    echo "           Parking Management System"
    echo "=================================================="
    echo -e "${NC}"
}

check_java() {
    if ! command -v java &> /dev/null; then
        print_message $RED "错误: Java 未安装或未在 PATH 中"
        print_message $YELLOW "请安装 Java 8 或更高版本"
        exit 1
    fi
    
    local java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
    print_message $GREEN "Java 版本: $java_version"
}

check_maven() {
    if ! command -v mvn &> /dev/null; then
        print_message $RED "错误: Maven 未安装或未在 PATH 中"
        print_message $YELLOW "请安装 Maven 3.6 或更高版本"
        exit 1
    fi
    
    local maven_version=$(mvn -version | head -n 1 | awk '{print $3}')
    print_message $GREEN "Maven 版本: $maven_version"
}

check_docker() {
    if ! command -v docker &> /dev/null; then
        print_message $RED "错误: Docker 未安装或未在 PATH 中"
        print_message $YELLOW "请安装 Docker"
        exit 1
    fi
    
    if ! docker info &> /dev/null; then
        print_message $RED "错误: Docker 服务未运行"
        print_message $YELLOW "请启动 Docker 服务"
        exit 1
    fi
    
    print_message $GREEN "Docker 已就绪"
}

check_kubectl() {
    if ! command -v kubectl &> /dev/null; then
        print_message $RED "错误: kubectl 未安装或未在 PATH 中"
        print_message $YELLOW "请安装 kubectl"
        exit 1
    fi
    
    if ! kubectl cluster-info &> /dev/null; then
        print_message $RED "错误: 无法连接到 Kubernetes 集群"
        print_message $YELLOW "请检查 kubeconfig 配置"
        exit 1
    fi
    
    print_message $GREEN "kubectl 已就绪"
}

build_application() {
    print_message $BLUE "开始构建应用..."
    
    check_maven
    
    print_message $YELLOW "执行 Maven 构建..."
    mvn clean package -DskipTests
    
    if [ ! -f "$JAR_FILE" ]; then
        print_message $RED "构建失败: JAR 文件不存在"
        exit 1
    fi
    
    print_message $GREEN "应用构建完成: $JAR_FILE"
}

run_tests() {
    print_message $BLUE "运行测试..."
    
    check_maven
    
    print_message $YELLOW "执行单元测试..."
    mvn test
    
    print_message $YELLOW "执行集成测试..."
    mvn verify -P integration-test
    
    print_message $GREEN "所有测试通过"
}

run_local() {
    print_message $BLUE "本地运行模式"
    
    check_java
    
    if [ ! -f "$JAR_FILE" ]; then
        print_message $YELLOW "JAR 文件不存在，开始构建..."
        build_application
    fi
    
    print_message $YELLOW "启动应用..."
    print_message $GREEN "应用将在以下地址可用:"
    echo "  - 主页: http://localhost:8080"
    echo "  - API 文档: http://localhost:8080/swagger-ui/"
    echo "  - H2 控制台: http://localhost:8080/h2-console"
    echo "  - 健康检查: http://localhost:8080/actuator/health"
    echo ""
    print_message $YELLOW "按 Ctrl+C 停止应用"
    echo ""
    
    java -jar "$JAR_FILE"
}

run_docker() {
    print_message $BLUE "Docker 运行模式"
    
    check_docker
    
    # 构建 Docker 镜像
    print_message $YELLOW "构建 Docker 镜像..."
    if [ ! -f "$JAR_FILE" ]; then
        build_application
    fi
    
    docker build -t ${PROJECT_NAME}:${VERSION} .
    docker tag ${PROJECT_NAME}:${VERSION} ${PROJECT_NAME}:latest
    
    # 停止并删除现有容器
    print_message $YELLOW "清理现有容器..."
    docker stop ${PROJECT_NAME} 2>/dev/null || true
    docker rm ${PROJECT_NAME} 2>/dev/null || true
    
    # 运行容器
    print_message $YELLOW "启动 Docker 容器..."
    docker run -d \
        --name ${PROJECT_NAME} \
        -p 8080:8080 \
        --restart unless-stopped \
        ${PROJECT_NAME}:${VERSION}
    
    print_message $GREEN "Docker 容器已启动"
    print_message $GREEN "应用将在以下地址可用:"
    echo "  - 主页: http://localhost:8080"
    echo "  - API 文档: http://localhost:8080/swagger-ui/"
    echo "  - H2 控制台: http://localhost:8080/h2-console"
    echo "  - 健康检查: http://localhost:8080/actuator/health"
    echo ""
    echo "管理命令:"
    echo "  - 查看日志: docker logs -f ${PROJECT_NAME}"
    echo "  - 停止容器: docker stop ${PROJECT_NAME}"
    echo "  - 删除容器: docker rm ${PROJECT_NAME}"
}

deploy_k8s() {
    print_message $BLUE "Kubernetes 部署模式"
    
    check_kubectl
    check_docker
    
    # 使用部署脚本
    if [ -f "scripts/build-and-deploy.sh" ]; then
        chmod +x scripts/build-and-deploy.sh
        ./scripts/build-and-deploy.sh deploy
    else
        print_message $RED "部署脚本不存在: scripts/build-and-deploy.sh"
        exit 1
    fi
}

setup_k8s_local() {
    print_message $BLUE "设置本地 Kubernetes 环境"
    
    if [ -f "scripts/local-k8s-setup.sh" ]; then
        chmod +x scripts/local-k8s-setup.sh
        ./scripts/local-k8s-setup.sh ${1:-minikube}
    else
        print_message $RED "本地设置脚本不存在: scripts/local-k8s-setup.sh"
        exit 1
    fi
}

show_status() {
    print_message $BLUE "系统状态检查"
    
    echo "环境检查:"
    echo "=========="
    
    # Java 检查
    if command -v java &> /dev/null; then
        local java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
        echo "✅ Java: $java_version"
    else
        echo "❌ Java: 未安装"
    fi
    
    # Maven 检查
    if command -v mvn &> /dev/null; then
        local maven_version=$(mvn -version | head -n 1 | awk '{print $3}')
        echo "✅ Maven: $maven_version"
    else
        echo "❌ Maven: 未安装"
    fi
    
    # Docker 检查
    if command -v docker &> /dev/null && docker info &> /dev/null; then
        local docker_version=$(docker --version | awk '{print $3}' | sed 's/,//')
        echo "✅ Docker: $docker_version"
    else
        echo "❌ Docker: 未安装或未运行"
    fi
    
    # kubectl 检查
    if command -v kubectl &> /dev/null; then
        if kubectl cluster-info &> /dev/null; then
            local k8s_version=$(kubectl version --client --short | awk '{print $3}')
            echo "✅ kubectl: $k8s_version (已连接集群)"
        else
            echo "⚠️  kubectl: 已安装但未连接集群"
        fi
    else
        echo "❌ kubectl: 未安装"
    fi
    
    echo ""
    echo "应用状态:"
    echo "=========="
    
    # JAR 文件检查
    if [ -f "$JAR_FILE" ]; then
        local jar_size=$(ls -lh "$JAR_FILE" | awk '{print $5}')
        echo "✅ JAR 文件: $JAR_FILE ($jar_size)"
    else
        echo "❌ JAR 文件: 不存在，需要构建"
    fi
    
    # Docker 镜像检查
    if docker images ${PROJECT_NAME}:${VERSION} --format "table {{.Repository}}:{{.Tag}}" | grep -q ${PROJECT_NAME}; then
        echo "✅ Docker 镜像: ${PROJECT_NAME}:${VERSION}"
    else
        echo "❌ Docker 镜像: 不存在，需要构建"
    fi
    
    # 运行中的容器检查
    if docker ps --format "table {{.Names}}" | grep -q ${PROJECT_NAME}; then
        echo "✅ Docker 容器: 运行中"
    else
        echo "❌ Docker 容器: 未运行"
    fi
    
    # Kubernetes 部署检查
    if command -v kubectl &> /dev/null && kubectl cluster-info &> /dev/null; then
        if kubectl get deployment ${PROJECT_NAME} -n ${PROJECT_NAME} &> /dev/null; then
            local replicas=$(kubectl get deployment ${PROJECT_NAME} -n ${PROJECT_NAME} -o jsonpath='{.status.readyReplicas}')
            echo "✅ Kubernetes 部署: ${replicas} 个副本运行中"
        else
            echo "❌ Kubernetes 部署: 未部署"
        fi
    fi
}

show_help() {
    echo "停车场管理系统启动脚本"
    echo ""
    echo "用法: $0 [命令] [选项]"
    echo ""
    echo "命令:"
    echo "  build          构建应用"
    echo "  test           运行测试"
    echo "  run            本地运行 (默认)"
    echo "  docker         Docker 容器运行"
    echo "  k8s-deploy     部署到 Kubernetes"
    echo "  k8s-setup      设置本地 Kubernetes 环境"
    echo "  status         显示系统状态"
    echo "  help           显示帮助信息"
    echo ""
    echo "选项 (用于 k8s-setup):"
    echo "  minikube       使用 Minikube (默认)"
    echo "  kind           使用 Kind"
    echo ""
    echo "示例:"
    echo "  $0                    # 本地运行"
    echo "  $0 build              # 构建应用"
    echo "  $0 docker             # Docker 运行"
    echo "  $0 k8s-setup kind     # 设置 Kind 环境"
    echo "  $0 k8s-deploy         # 部署到 K8s"
    echo "  $0 status             # 查看状态"
}

# 主函数
main() {
    print_banner
    
    case "${1:-run}" in
        "build")
            build_application
            ;;
        "test")
            run_tests
            ;;
        "run")
            run_local
            ;;
        "docker")
            run_docker
            ;;
        "k8s-deploy")
            deploy_k8s
            ;;
        "k8s-setup")
            setup_k8s_local $2
            ;;
        "status")
            show_status
            ;;
        "help"|"-h"|"--help")
            show_help
            ;;
        *)
            print_message $RED "未知命令: $1"
            echo ""
            show_help
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"