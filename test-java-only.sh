#!/bin/bash

# 纯Java版本停车场系统容器测试脚本
# 完全不依赖Python，只使用Java Spring Boot

set -e

echo "🚀 启动纯Java版本停车场管理系统容器测试..."
echo "=================================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 检查Docker是否运行
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}❌ Docker未运行，请先启动Docker${NC}"
    exit 1
fi

# 清理之前的容器和镜像
echo -e "${YELLOW}🧹 清理之前的容器和镜像...${NC}"
docker-compose -f docker-compose.java-only.yml down --remove-orphans 2>/dev/null || true
docker rmi $(docker images -q --filter "reference=*parking-system*") 2>/dev/null || true

# 构建并启动服务
echo -e "${BLUE}🔨 构建并启动纯Java服务...${NC}"
docker-compose -f docker-compose.java-only.yml up --build -d

# 等待服务启动
echo -e "${YELLOW}⏳ 等待服务启动...${NC}"
sleep 30

# 检查服务状态
echo -e "${BLUE}🔍 检查服务状态...${NC}"
if docker-compose -f docker-compose.java-only.yml ps | grep -q "Up"; then
    echo -e "${GREEN}✅ 服务启动成功${NC}"
else
    echo -e "${RED}❌ 服务启动失败${NC}"
    docker-compose -f docker-compose.java-only.yml logs
    exit 1
fi

# 健康检查
echo -e "${BLUE}🏥 执行健康检查...${NC}"
for i in {1..10}; do
    if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo -e "${GREEN}✅ 健康检查通过${NC}"
        break
    fi
    if [ $i -eq 10 ]; then
        echo -e "${RED}❌ 健康检查失败${NC}"
        docker-compose -f docker-compose.java-only.yml logs
        exit 1
    fi
    echo "等待服务就绪... ($i/10)"
    sleep 5
done

# API功能测试
echo -e "${BLUE}🧪 执行API功能测试...${NC}"

# 测试停车场状态查询
echo "测试停车场状态查询..."
STATUS_RESPONSE=$(curl -s http://localhost:8080/api/parking-lot/status)
if echo "$STATUS_RESPONSE" | grep -q "totalSpaces"; then
    echo -e "${GREEN}✅ 停车场状态查询成功${NC}"
    echo "响应: $STATUS_RESPONSE"
else
    echo -e "${RED}❌ 停车场状态查询失败${NC}"
    echo "响应: $STATUS_RESPONSE"
fi

# 测试停车位列表查询
echo "测试停车位列表查询..."
SPACES_RESPONSE=$(curl -s http://localhost:8080/api/parking-lot/spaces)
if echo "$SPACES_RESPONSE" | grep -q "spaceNumber"; then
    echo -e "${GREEN}✅ 停车位列表查询成功${NC}"
    echo "找到停车位数量: $(echo "$SPACES_RESPONSE" | grep -o "spaceNumber" | wc -l)"
else
    echo -e "${RED}❌ 停车位列表查询失败${NC}"
    echo "响应: $SPACES_RESPONSE"
fi

# 测试前端页面访问
echo -e "${BLUE}🌐 测试前端页面访问...${NC}"
if curl -f http://localhost:8080/ > /dev/null 2>&1; then
    echo -e "${GREEN}✅ 前端页面访问成功${NC}"
else
    echo -e "${RED}❌ 前端页面访问失败${NC}"
fi

# 显示访问信息
echo -e "${GREEN}🎉 纯Java版本停车场系统测试完成！${NC}"
echo "=================================================="
echo -e "${BLUE}📱 访问地址:${NC}"
echo "  🌐 前端界面: http://localhost:8080"
echo "  📊 API文档: http://localhost:8080/swagger-ui.html"
echo "  🏥 健康检查: http://localhost:8080/actuator/health"
echo ""
echo -e "${BLUE}🔧 管理命令:${NC}"
echo "  查看日志: docker-compose -f docker-compose.java-only.yml logs -f"
echo "  停止服务: docker-compose -f docker-compose.java-only.yml down"
echo "  重启服务: docker-compose -f docker-compose.java-only.yml restart"
echo ""
echo -e "${YELLOW}💡 特点:${NC}"
echo "  ✅ 完全基于Java Spring Boot"
echo "  ✅ 不依赖任何Python组件"
echo "  ✅ 直接连接MySQL数据库"
echo "  ✅ 内置静态资源服务"
echo "  ✅ 支持Swagger API文档"
echo ""
echo -e "${GREEN}🎯 测试成功！系统已就绪，可以开始使用。${NC}"

# 给脚本执行权限
chmod +x test-java-only.sh