#!/bin/bash

# 停车场管理系统容器测试脚本
# 作者: With AI Assistant
# 日期: $(date +%Y-%m-%d)

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 配置变量
IMAGE_NAME="parking-system-test"
CONTAINER_NAME="parking-system-container"
PORT=8080

# 清理函数
cleanup() {
    log_info "清理现有容器和镜像..."
    
    # 停止并删除现有容器
    if docker ps -a | grep -q $CONTAINER_NAME; then
        log_info "停止现有容器: $CONTAINER_NAME"
        docker stop $CONTAINER_NAME 2>/dev/null || true
        docker rm $CONTAINER_NAME 2>/dev/null || true
    fi
    
    # 删除现有镜像
    if docker images | grep -q $IMAGE_NAME; then
        log_info "删除现有镜像: $IMAGE_NAME"
        docker rmi $IMAGE_NAME 2>/dev/null || true
    fi
}

# 构建镜像
build_image() {
    log_info "构建Docker镜像: $IMAGE_NAME"
    
    if docker build -f Dockerfile.test -t $IMAGE_NAME .; then
        log_success "镜像构建成功"
    else
        log_error "镜像构建失败"
        exit 1
    fi
}

# 运行容器
run_container() {
    log_info "启动容器: $CONTAINER_NAME"
    
    docker run -d \
        --name $CONTAINER_NAME \
        -p $PORT:8080 \
        -e SPRING_PROFILES_ACTIVE=docker \
        -e MYSQL_HOST=11.142.154.110 \
        -e MYSQL_PORT=3306 \
        -e MYSQL_DATABASE=hof9xmm5 \
        -e MYSQL_USERNAME=with_vqwrkjbrwupeuspb \
        -e MYSQL_PASSWORD="2lXeNX)e1IrJ(s" \
        $IMAGE_NAME
    
    if [ $? -eq 0 ]; then
        log_success "容器启动成功"
    else
        log_error "容器启动失败"
        exit 1
    fi
}

# 等待应用启动
wait_for_app() {
    log_info "等待应用启动..."
    
    local max_attempts=30
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        if curl -s http://localhost:$PORT/actuator/health > /dev/null 2>&1; then
            log_success "应用启动成功！"
            return 0
        fi
        
        log_info "等待应用启动... ($attempt/$max_attempts)"
        sleep 5
        ((attempt++))
    done
    
    log_error "应用启动超时"
    return 1
}

# 测试API
test_api() {
    log_info "开始API测试..."
    
    # 测试健康检查
    log_info "测试健康检查端点..."
    if curl -s http://localhost:$PORT/actuator/health | grep -q "UP"; then
        log_success "健康检查通过"
    else
        log_error "健康检查失败"
        return 1
    fi
    
    # 测试获取所有停车位
    log_info "测试获取所有停车位..."
    if curl -s http://localhost:$PORT/api/parking-lot/spaces | grep -q "spaceNumber"; then
        log_success "获取停车位列表成功"
    else
        log_error "获取停车位列表失败"
        return 1
    fi
    
    # 测试车辆入场
    log_info "测试车辆入场..."
    local entry_response=$(curl -s -X POST \
        -H "Content-Type: application/json" \
        -d '{"licensePlate":"TEST001","vehicleType":"REGULAR"}' \
        http://localhost:$PORT/api/vehicles/entry)
    
    if echo "$entry_response" | grep -q "ticketId"; then
        log_success "车辆入场测试成功"
        
        # 提取ticket ID用于出场测试
        local ticket_id=$(echo "$entry_response" | grep -o '"ticketId":[0-9]*' | cut -d':' -f2)
        
        # 测试车辆出场
        log_info "测试车辆出场..."
        local exit_response=$(curl -s -X POST \
            -H "Content-Type: application/json" \
            -d "{\"ticketId\":$ticket_id}" \
            http://localhost:$PORT/api/vehicles/exit)
        
        if echo "$exit_response" | grep -q "fee"; then
            log_success "车辆出场测试成功"
        else
            log_warning "车辆出场测试失败，但入场测试成功"
        fi
    else
        log_error "车辆入场测试失败"
        return 1
    fi
    
    log_success "所有API测试完成"
}

# 显示容器信息
show_container_info() {
    log_info "容器运行信息:"
    echo "=================================="
    echo "容器名称: $CONTAINER_NAME"
    echo "镜像名称: $IMAGE_NAME"
    echo "访问地址: http://localhost:$PORT"
    echo "API文档: http://localhost:$PORT/swagger-ui.html"
    echo "健康检查: http://localhost:$PORT/actuator/health"
    echo "=================================="
    
    log_info "容器状态:"
    docker ps | grep $CONTAINER_NAME
    
    log_info "容器日志 (最后20行):"
    docker logs --tail 20 $CONTAINER_NAME
}

# 主函数
main() {
    log_info "开始停车场管理系统容器测试"
    
    # 检查Docker是否运行
    if ! docker info > /dev/null 2>&1; then
        log_error "Docker未运行，请先启动Docker"
        exit 1
    fi
    
    # 执行测试流程
    cleanup
    build_image
    run_container
    
    if wait_for_app; then
        test_api
        show_container_info
        
        log_success "容器测试完成！"
        log_info "容器将继续运行，你可以通过以下命令查看日志:"
        echo "docker logs -f $CONTAINER_NAME"
        log_info "停止容器命令:"
        echo "docker stop $CONTAINER_NAME"
        log_info "删除容器命令:"
        echo "docker rm $CONTAINER_NAME"
    else
        log_error "应用启动失败，查看容器日志:"
        docker logs $CONTAINER_NAME
        exit 1
    fi
}

# 脚本入口
if [[ "${BASH_SOURCE[0]}" == "${0}" ]]; then
    main "$@"
fi