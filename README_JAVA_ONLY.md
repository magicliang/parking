# 停车场管理系统 - 纯Java版本

## 🎯 项目简介

这是一个**完全基于Java Spring Boot**的停车场管理系统，**不依赖任何Python组件**。

### ✨ 核心特性
- 🚗 **车辆管理**: 支持车辆入场、出场、费用计算
- 🅿️ **停车位管理**: 实时监控停车位状态
- 💰 **费用计算**: 基于时间和车位类型的智能计费
- 📊 **数据统计**: 停车场使用情况统计
- 🌐 **Web界面**: 美观的管理界面
- 📖 **API文档**: 完整的Swagger API文档

### 🏗️ 技术架构
- **后端**: Java 8 + Spring Boot 2.7.18
- **数据库**: MySQL 8.0
- **前端**: HTML5 + CSS3 + JavaScript
- **容器**: Docker + Docker Compose
- **文档**: Swagger UI

## 🚀 快速开始

### 一键启动（推荐）
```bash
# 运行测试脚本，自动完成所有配置
./test-java-only.sh
```

### 手动启动
```bash
# 构建并启动服务
docker-compose -f docker-compose.java-only.yml up --build -d

# 查看服务状态
docker-compose -f docker-compose.java-only.yml ps
```

## 📱 访问地址

启动成功后，访问以下地址：

- **🌐 前端界面**: http://localhost:8080
- **📊 API文档**: http://localhost:8080/swagger-ui.html
- **🏥 健康检查**: http://localhost:8080/actuator/health

## 🧪 功能演示

### 停车场状态查询
```bash
curl http://localhost:8080/api/parking-lot/status
```

### 车辆入场
```bash
curl -X POST http://localhost:8080/api/vehicles/entry \
  -H "Content-Type: application/json" \
  -d '{"licensePlate":"京A12345","vehicleType":"CAR"}'
```

### 车辆出场
```bash
curl -X POST http://localhost:8080/api/vehicles/exit \
  -H "Content-Type: application/json" \
  -d '{"licensePlate":"京A12345"}'
```

## 📁 项目结构

```
├── src/main/java/com/parking/          # Java源代码
│   ├── controller/                     # 控制器层
│   │   ├── ParkingLotController.java   # 停车场管理
│   │   ├── VehicleController.java      # 车辆管理
│   │   └── WebController.java          # 页面控制器
│   ├── service/                        # 业务逻辑层
│   ├── model/                          # 数据模型
│   └── repository/                     # 数据访问层
├── src/main/resources/
│   ├── application-mysql.yml           # 数据库配置
│   └── static/                         # 静态资源
├── static/index.html                   # 前端页面
├── Dockerfile.java-only                # Docker配置
├── docker-compose.java-only.yml       # Docker Compose配置
└── test-java-only.sh                  # 一键测试脚本
```

## 🔧 配置说明

### 数据库配置
系统已预配置MySQL数据库，包含：
- 20个不同类型的停车位
- 完整的表结构和索引
- 示例数据

### 环境变量
```bash
MYSQL_HOST=11.142.154.110
MYSQL_PORT=3306
MYSQL_DATABASE=hof9xmm5
MYSQL_USERNAME=with_vqwrkjbrwupeuspb
MYSQL_PASSWORD=2lXeNX)e1IrJ(s
```

## 🛠️ 管理命令

```bash
# 查看服务状态
docker-compose -f docker-compose.java-only.yml ps

# 查看实时日志
docker-compose -f docker-compose.java-only.yml logs -f

# 重启服务
docker-compose -f docker-compose.java-only.yml restart

# 停止服务
docker-compose -f docker-compose.java-only.yml down
```

## 🎉 优势特点

### 相比混合架构的优势：
- ✅ **架构简单**: 单一Java技术栈，无需多语言环境
- ✅ **部署简单**: 一个容器搞定所有功能
- ✅ **维护简单**: 统一的开发和运维体验
- ✅ **性能更好**: 减少网络调用和代理开销
- ✅ **更加稳定**: 减少组件依赖，降低故障点

### 功能完整性：
- ✅ 保留所有API功能
- ✅ 保留完整前端界面
- ✅ 保留数据库操作
- ✅ 保留容器化部署
- ✅ 保留API文档

## 🔍 故障排查

### 常见问题解决

1. **服务启动失败**
   ```bash
   # 查看详细日志
   docker-compose -f docker-compose.java-only.yml logs
   ```

2. **端口被占用**
   ```bash
   # 检查端口占用
   lsof -i :8080
   
   # 修改端口（在docker-compose.java-only.yml中）
   ports:
     - "8081:8080"  # 改为8081端口
   ```

3. **数据库连接失败**
   - 检查网络连接
   - 验证数据库配置
   - 确认防火墙设置

## 📞 技术支持

如需帮助，请：
1. 查看 `JAVA_ONLY_GUIDE.md` 详细指南
2. 检查容器日志排查问题
3. 验证数据库连接状态

---

**🎯 总结**: 这个纯Java版本提供了完整的停车场管理功能，架构简单、部署方便、性能优秀，是生产环境的理想选择。