# Tested 项目说明文档

## 项目简介
Tested 是一个基于 Spring Boot 的微服务项目，提供了用户管理、Redis 缓存操作以及 RocketMQ 消息队列等功能。该项目主要用于性能测试，包括数据库读写性能测试、缓存性能测试和消息队列处理能力测试。

## 核心功能
- **用户服务**：提供用户的增删改查操作，支持分页查询。
- **Redis 缓存**：集成 Redis 实现缓存管理，提升查询性能。
- **RocketMQ 消息队列**：支持用户事件的异步处理，具备延迟消息和有序消息功能。
- **全局异常处理**：统一处理系统异常，返回标准的错误响应。

## 技术栈
- Spring Boot
- MyBatis Plus
- Redis
- RocketMQ
- Swagger2
- Maven

## 安装与配置
1. **依赖环境**
   - JDK 1.8+
   - Maven 3.5+
   - Redis 3.0+
   - RocketMQ 4.0+

2. **项目配置**
   - 修改 `application.yml` 配置 Redis 和 RocketMQ 的连接信息。
   - 配置数据库连接信息（如 MySQL）。

3. **构建项目**
   ```bash
   mvn clean package
   ```

4. **运行项目**
   ```bash
   java -jar tested.jar
   ```

## 接口文档
项目集成了 Swagger2，访问以下地址查看 API 文档：
```
http://localhost:8080/swagger-ui.html
```

## 使用示例
### 用户操作
- **新增用户**
  ```http
  POST /user/add
  Content-Type: application/json

  {
    "username": "testuser",
    "password": "123456",
    "age": 25
  }
  ```

- **根据 ID 查询用户**
  ```http
  GET /user/1001
  ```

- **分页查询用户**
  ```http
  POST /user/page
  Content-Type: application/json

  {
    "pageNum": 1,
    "pageSize": 10
  }
  ```

- **删除用户**
  ```http
  DELETE /user/1001
  ```

### Redis 操作
- **设置缓存**
  ```http
  GET /redis/set?key=mykey&value=myvalue
  ```

- **获取缓存**
  ```http
  GET /redis/get?key=mykey
  ```

- **删除缓存**
  ```http
  GET /redis/delete?key=mykey
  ```

## 异常处理
项目采用统一异常处理机制，所有异常都会返回标准的 JSON 格式：
```json
{
  "code": 500,
  "msg": "系统异常",
  "data": null
}
```

## 消息队列
- **用户事件监听**：`UserEventConsumer` 监听用户事件并进行异步处理。
- **消息发送**：`RocketMqProducer` 提供多种消息发送方式，包括普通消息、延迟消息和有序消息。

## 数据库设计
使用 MyBatis Plus 进行 ORM 映射，用户表 `sys_user` 结构如下：
- `id`: 用户 ID
- `username`: 用户名
- `password`: 密码
- `age`: 年龄
- `deleted`: 逻辑删除标志
- `version`: 版本号（用于乐观锁）

## 扩展与贡献
欢迎贡献代码，请提交 PR 到 Gitee 仓库：
[https://gitee.com/lyggo/tested](https://gitee.com/lyggo/tested)

## 许可证
本项目采用 MIT 许可证，详见 [LICENSE](LICENSE) 文件。