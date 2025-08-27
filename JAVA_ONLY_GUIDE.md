# 纯Java版本停车场管理系统

## 🎯 项目特点

这是一个**完全基于Java Spring Boot**的停车场管理系统，**不依赖任何Python组件**：

- ✅ **纯Java架构**: 使用Spring Boot提供完整的Web服务
- ✅ **内置静态资源**: 直接通过Java服务提供前端页面
- ✅ **MySQL数据库**: 直接连接MySQL，无需中间代理
- ✅ **容器化部署**: 支持Docker容器部署
- ✅ **API文档**: 内置Swagger API文档
- ✅ **健康检查**: 支持容器健康检查

## 🚀 快速启动

### 方式一：使用测试脚本（推荐）

```bash
# 给脚本执行权限
chmod +x test-java-only.sh

# 运行测试脚本
./test-java-only.sh
```

### 方式二：手动启动

```bash
# 构建并启动服务
docker-compose -f docker-compose.java-only.yml up --build -d

# 查看服务状态
docker-compose -f docker-compose.java-only.yml ps

# 查看日志
docker-compose -f docker-compose.java-only.yml logs -f
```

## 📱 访问地址

启动成功后，可以通过以下地址访问：

- **前端界面**: http://localhost:8080
- **API文档**: http://localhost:8080/swagger-ui.html
- **健康检查**: http://localhost:8080/actuator/health
- **停车场状态**: http://localhost:8080/api/parking-lot/status

## 🏗️ 架构说明

### 技术栈
- **后端**: Java 8 + Spring Boot 2.7.18
- **数据库**: MySQL 8.0
- **前端**: HTML + CSS + JavaScript
- **容器**: Docker + Docker Compose
- **文档**: Swagger UI

### 项目结构
```
├── src/main/java/com/parking/          # Java源代码
│   ├── controller/                     # 控制器层
│   │   ├── ParkingLotController.java   # 停车场管理API
│   │   ├── VehicleController.java      # 车辆管理API
│   │   └── WebController.java          # 静态页面控制器
│   ├── service/                        # 服务层
│   ├── model/                          # 实体模型
│   └── repository/                     # 数据访问层
├── src/main/resources/
│   ├── application-mysql.yml           # MySQL配置
│   └── static/                         # 静态资源目录
├── static/index.html                   # 前端页面
├── Dockerfile.java-only                # Java版Dockerfile
├── docker-compose.java-only.yml       # Java版Docker Compose
└── test-java-only.sh                  # 测试脚本
```

## 🔧 配置说明

### 数据库配置
系统使用以下MySQL数据库配置：
- **主机**: 11.142.154.110
- **端口**: 3306
- **数据库**: hof9xmm5
- **用户名**: with_vqwrkjbrwupeuspb
- **密码**: 2lXeNX)e1IrJ(s

### 环境变量
可以通过以下环境变量自定义配置：
```bash
MYSQL_HOST=11.142.154.110
MYSQL_PORT=3306
MYSQL_DATABASE=hof9xmm5
MYSQL_USERNAME=with_vqwrkjbrwupeuspb
MYSQL_PASSWORD=2lXeNX)e1IrJ(s
```

## 🧪 功能测试

### API测试
```bash
# 查询停车场状态
curl http://localhost:8080/api/parking-lot/status

# 查询所有停车位
curl http://localhost:8080/api/parking-lot/spaces

# 查询可用停车位
curl http://localhost:8080/api/parking-lot/spaces/available

# 车辆入场
curl -X POST http://localhost:8080/api/vehicles/entry \
  -H "Content-Type: application/json" \
  -d '{"licensePlate":"京A12345","vehicleType":"CAR"}'
```

### 前端测试
访问 http://localhost:8080 可以看到：
- 停车场实时状态
- 停车位管理界面
- 车辆入场/出场操作
- 费用计算功能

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

# 完全清理（包括镜像）
docker-compose -f docker-compose.java-only.yml down --rmi all
```

## 🔍 故障排查

### 常见问题

1. **服务启动失败**
   ```bash
   # 查看详细日志
   docker-compose -f docker-compose.java-only.yml logs
   ```

2. **数据库连接失败**
   - 检查网络连接
   - 验证数据库配置信息
   - 确认数据库服务可用

3. **前端页面无法访问**
   - 确认服务已完全启动
   - 检查端口8080是否被占用
   - 查看容器健康状态

### 健康检查
```bash
# 检查应用健康状态
curl http://localhost:8080/actuator/health

# 检查容器状态
docker-compose -f docker-compose.java-only.yml ps
```

## 🎉 优势对比

### 相比Python版本的优势：
- ✅ **更简单**: 单一技术栈，无需多语言环境
- ✅ **更稳定**: 减少组件依赖，降低故障点
- ✅ **更高效**: 直接服务，无需代理转发
- ✅ **更易维护**: 统一的Java生态系统
- ✅ **更好的性能**: 减少网络调用开销

### 功能完整性：
- ✅ 所有API功能完全保留
- ✅ 前端界面完全一致
- ✅ 数据库操作完全相同
- ✅ 容器化部署完全支持

## 📞 技术支持

如果遇到问题，可以：
1. 查看日志文件排查问题
2. 检查数据库连接状态
3. 验证容器网络配置
4. 确认端口占用情况

---

**🎯 总结**: 这个纯Java版本完全替代了Python组件，提供了更简洁、更稳定的解决方案，同时保持了所有原有功能。