#!/bin/bash

# 停车场管理系统API测试脚本
# 测试所有主要API端点

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 配置
BASE_URL="http://localhost:8080"
API_BASE="$BASE_URL/api"

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 测试函数
test_endpoint() {
    local method=$1
    local endpoint=$2
    local data=$3
    local description=$4
    
    log_info "测试: $description"
    echo "请求: $method $endpoint"
    
    if [ -n "$data" ]; then
        response=$(curl -s -X $method \
            -H "Content-Type: application/json" \
            -d "$data" \
            "$API_BASE$endpoint")
    else
        response=$(curl -s -X $method "$API_BASE$endpoint")
    fi
    
    echo "响应: $response"
    echo "---"
    
    # 返回响应以供后续使用
    echo "$response"
}

# 主测试流程
main() {
    log_info "开始API测试"
    echo "基础URL: $BASE_URL"
    echo "API基础URL: $API_BASE"
    echo "=================================="
    
    # 1. 测试健康检查
    log_info "1. 健康检查"
    curl -s "$BASE_URL/actuator/health" | jq . 2>/dev/null || curl -s "$BASE_URL/actuator/health"
    echo ""
    
    # 2. 获取所有停车位
    log_info "2. 获取所有停车位"
    spaces_response=$(test_endpoint "GET" "/parking-lot/spaces" "" "获取所有停车位")
    echo ""
    
    # 3. 获取可用停车位
    log_info "3. 获取可用停车位"
    test_endpoint "GET" "/parking-lot/spaces/available" "" "获取可用停车位"
    echo ""
    
    # 4. 按类型获取停车位
    log_info "4. 按类型获取停车位 (REGULAR)"
    test_endpoint "GET" "/parking-lot/spaces/type/REGULAR" "" "获取REGULAR类型停车位"
    echo ""
    
    # 5. 车辆入场测试
    log_info "5. 车辆入场测试"
    entry_data='{"licensePlate":"TEST001","vehicleType":"REGULAR"}'
    entry_response=$(test_endpoint "POST" "/vehicles/entry" "$entry_data" "车辆入场")
    
    # 提取ticket ID
    ticket_id=$(echo "$entry_response" | grep -o '"ticketId":[0-9]*' | cut -d':' -f2)
    echo "提取到的Ticket ID: $ticket_id"
    echo ""
    
    # 6. 获取停车票信息
    if [ -n "$ticket_id" ]; then
        log_info "6. 获取停车票信息"
        test_endpoint "GET" "/vehicles/ticket/$ticket_id" "" "获取停车票信息"
        echo ""
    fi
    
    # 7. 再次获取可用停车位（应该少了一个）
    log_info "7. 再次获取可用停车位"
    test_endpoint "GET" "/parking-lot/spaces/available" "" "获取可用停车位（入场后）"
    echo ""
    
    # 8. 车辆出场测试
    if [ -n "$ticket_id" ]; then
        log_info "8. 车辆出场测试"
        exit_data="{\"ticketId\":$ticket_id}"
        test_endpoint "POST" "/vehicles/exit" "$exit_data" "车辆出场"
        echo ""
    fi
    
    # 9. 最终获取可用停车位（应该恢复）
    log_info "9. 最终获取可用停车位"
    test_endpoint "GET" "/parking-lot/spaces/available" "" "获取可用停车位（出场后）"
    echo ""
    
    # 10. 添加新停车位测试
    log_info "10. 添加新停车位测试"
    add_space_data='{"spaceNumber":"TEST001","spaceType":"REGULAR"}'
    test_endpoint "POST" "/parking-lot/spaces" "$add_space_data" "添加新停车位"
    echo ""
    
    # 11. 测试多车辆场景
    log_info "11. 测试多车辆入场"
    for i in {2..5}; do
        vehicle_data="{\"licensePlate\":\"TEST00$i\",\"vehicleType\":\"REGULAR\"}"
        test_endpoint "POST" "/vehicles/entry" "$vehicle_data" "车辆TEST00$i入场"
        sleep 1
    done
    echo ""
    
    # 12. 获取所有活跃停车票
    log_info "12. 获取所有活跃停车票"
    test_endpoint "GET" "/vehicles/tickets/active" "" "获取所有活跃停车票"
    echo ""
    
    log_success "API测试完成！"
    
    # 显示访问信息
    echo "=================================="
    log_info "系统访问信息:"
    echo "应用首页: $BASE_URL"
    echo "API文档: $BASE_URL/swagger-ui.html"
    echo "H2控制台: $BASE_URL/h2-console (如果使用H2)"
    echo "健康检查: $BASE_URL/actuator/health"
    echo "=================================="
}

# 检查应用是否运行
check_app() {
    log_info "检查应用是否运行..."
    if curl -s "$BASE_URL/actuator/health" > /dev/null 2>&1; then
        log_success "应用正在运行"
        return 0
    else
        log_error "应用未运行或无法访问"
        log_info "请确保应用在 $BASE_URL 上运行"
        return 1
    fi
}

# 脚本入口
if [[ "${BASH_SOURCE[0]}" == "${0}" ]]; then
    if check_app; then
        main "$@"
    else
        exit 1
    fi
fi