# 停车场管理系统 - 纯Java容器测试环境

## 🎯 概述

⚠️ **重要更新**: 此项目已移除所有Python组件，现在使用纯Java Spring Boot架构。

当前系统包含以下组件：

- **☕ Java后端服务** (Spring Boot + MySQL + 内置静态文件服务)
- **🌐 前端测试界面** (HTML/CSS/JavaScript)
- **🗄️ MySQL数据库** (已配置并初始化)

**Python代理服务已被移除** - Java后端现在直接提供静态文件服务。

## 🚀 快速开始

### 方式1: 纯Java系统测试（推荐）

```bash
# 给脚本执行权限
chmod +x test-java-only.sh

# 运行纯Java系统测试
./test-java-only.sh
```

这个脚本会：
- 构建纯Java Spring Boot镜像
- 启动容器并等待服务就绪
- 运行完整的API测试
- 提供美观的前端测试界面

**访问地址**: http://localhost:8080

### 方式2: 仅Java后端测试

```bash
# 给脚本执行权限
chmod +x test-container.sh

# 运行Java后端测试
./test-container.sh
```

**访问地址**: http://localhost:8080

### 方式3: Docker Compose部署

```bash
# 纯Java系统（推荐）
docker-compose -f docker-compose.java-only.yml up -d

# 注意：docker-compose.full.yml 已被移除（包含Python组件）
docker-compose -f docker-compose.test.yml up -d
```

## 🌟 系统特性

### 前端测试界面
- 📊 实时系统统计
- 🚗 车辆入场/出场测试
- 📝 操作日志记录
- 🔗 快速访问链接
- 🎨 现代化UI设计

### API功能
- 车辆进出管理
- 停车位状态查询
- 费用计算
- 停车票管理
- 健康检查

### 数据库配置
- **类型**: MySQL 8.0
- **主机**: 11.142.154.110:3306
- **数据库**: hof9xmm5
- **预置数据**: 20个停车位 (5个紧凑型 + 10个标准型 + 5个大型)

## 📋 测试脚本说明

| 脚本名称 | 功能描述 | 推荐使用 |
|---------|---------|---------|
| `test-full-container.sh` | 完整系统测试 (Java + Python + 前端) | ⭐⭐⭐⭐⭐ |
| `test-container.sh` | Java后端测试 | ⭐⭐⭐ |
| `api-test.sh` | API功能测试 | ⭐⭐⭐⭐ |

## 🔧 使用方法

### 1. 启动完整系统
```bash
chmod +x test-full-container.sh
./test-full-container.sh
```

### 2. 访问测试界面
打开浏览器访问: http://localhost:8000

### 3. 使用测试界面
- 查看系统统计
- 测试车辆入场 (输入车牌号，选择车辆类型)
- 测试车辆出场 (使用返回的票据ID)
- 查看操作日志
- 运行完整测试套件

### 4. API测试
```bash
chmod +x api-test.sh
# 修改脚本中的端口为8000 (如果使用完整系统)
./api-test.sh
```

## 📊 监控和管理

### 查看容器状态
```bash
docker ps | grep parking-system
```

### 查看日志
```bash
# 完整系统
docker logs -f parking-system-full-container

# 仅Java后端
docker logs -f parking-system-container
```

### 停止服务
```bash
# 完整系统
docker stop parking-system-full-container

# 仅Java后端
docker stop parking-system-container
```

## 🌐 访问地址

### 完整系统 (端口8000)
- **主界面**: http://localhost:8000
- **API文档**: http://localhost:8000/swagger-ui.html
- **健康检查**: http://localhost:8000/health
- **Java后端**: http://localhost:8080

### 仅Java后端 (端口8080)
- **API文档**: http://localhost:8080/swagger-ui.html
- **健康检查**: http://localhost:8080/actuator/health
- **H2控制台**: http://localhost:8080/h2-console (如果使用H2)

## 🧪 测试场景

### 基础功能测试
1. 系统健康检查
2. 获取停车位列表
3. 车辆入场
4. 车辆出场
5. 费用计算

### 高级测试
1. 多车辆并发入场
2. 不同车辆类型测试
3. 停车位状态变化
4. 错误处理测试

## 🔍 故障排除

### 常见问题

**1. 容器启动失败**
- 检查Docker是否运行
- 确认端口8000/8080未被占用
- 查看容器日志

**2. 数据库连接失败**
- 确认网络连接
- 检查数据库凭据
- 验证防火墙设置

**3. 前端界面无法访问**
- 确认Python代理服务已启动
- 检查端口映射
- 查看浏览器控制台错误

### 调试命令
```bash
# 进入容器
docker exec -it parking-system-full-container bash

# 检查Java进程
docker exec -it parking-system-full-container ps aux | grep java

# 检查Python进程
docker exec -it parking-system-full-container ps aux | grep python

# 测试内部连接
docker exec -it parking-system-full-container curl http://localhost:8080/actuator/health
```

## 📈 性能监控

### 资源使用
```bash
docker stats parking-system-full-container
```

### JVM监控
访问: http://localhost:8080/actuator/metrics

### 应用监控
访问: http://localhost:8000/health

## 🎉 成功标志

当你看到以下内容时，说明系统运行正常：

1. ✅ 容器状态为 "Up"
2. ✅ 健康检查返回 "UP" 状态
3. ✅ 前端界面可以正常访问
4. ✅ API测试全部通过
5. ✅ 车辆入场/出场功能正常

## 📝 下一步建议

1. **性能测试**: 使用压力测试工具测试系统性能
2. **安全测试**: 检查API安全性和输入验证
3. **集成测试**: 编写更多自动化测试用例
4. **生产部署**: 配置生产环境的安全设置
5. **监控告警**: 集成Prometheus和Grafana

## 🤝 技术支持

如果遇到问题，请：
1. 查看容器日志
2. 检查网络连接
3. 验证环境配置
4. 参考故障排除指南

---

**🎊 恭喜！你现在拥有了一个完整的停车场管理系统容器测试环境！**

立即开始测试：
```bash
chmod +x test-full-container.sh && ./test-full-container.sh
```