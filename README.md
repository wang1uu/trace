# trace-spring-boot-starter

轻量级分布式链路追踪 Spring Boot Starter，基于 SLF4J MDC 实现 traceId 在各种场景下的自动传播。

## 环境要求

- JDK 21+
- Spring Boot 3.4+

## 快速开始

### 引入依赖

```xml
<dependency>
    <groupId>cc.wang1</groupId>
    <artifactId>trace-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

引入后即可生效，无需额外配置。所有场景按需激活——只有项目中存在对应依赖时，相关拦截器才会自动注册。

### 配置项

```yaml
trace:
  trace-id-field: traceId      # traceId 在 Header 中的字段名，默认 "traceId"
  custom-fields:                # 需要跟随 traceId 一起传播的自定义字段
    - userId
    - tenantId
```

## 支持的传播场景

| 场景 | 激活条件（classpath 中存在） | 自动行为 |
|------|--------------------------|---------|
| HTTP Servlet | `jakarta.servlet-api` | 自动注册 Filter，从请求 Header 提取 traceId |
| Feign | `feign-core` | 自动注册 RequestInterceptor，将 traceId 注入请求 Header |
| OkHttp | `okhttp3` | 自动注册 Bean，需手动添加到 OkHttpClient |
| gRPC | `grpc-spring-boot-starter` | 自动注册全局 Client/Server 拦截器 |
| Kafka | `spring-kafka` + `kafka-clients` | 自动注入 Producer 拦截器，自动注册 Consumer 拦截器 Bean |
| WebSocket | `spring-websocket` + `spring-messaging` | 自动注册 ChannelInterceptor |
| @Async | 始终激活 | 自动注册 MdcTaskDecorator Bean |
| @Scheduled | 始终激活 | 自动为 @Scheduled 方法生成 traceId |

## 各场景详细说明

### HTTP Servlet

项目引入 `spring-boot-starter-web` 后自动生效。

**传播方向：** 上游请求 Header → MDC

**行为：**
- 从请求 Header 中提取 `traceId`（字段名可配置），写入 MDC
- 如果上游未传递，则自动生成一个随机 traceId
- 请求结束后自动清理 MDC
- `customFields` 中配置的字段同样从 Header 提取并写入 MDC

**日志输出配置：**

```xml
<!-- logback-spring.xml -->
<pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [%X{traceId}] %-5level %logger{36} - %msg%n</pattern>
```

### Feign

项目引入 `feign-core` 或 `spring-cloud-starter-openfeign` 后自动生效。

**传播方向：** MDC → 下游请求 Header

**行为：**
- 发起 Feign 调用时，自动将 MDC 中的 traceId 和 customFields 注入请求 Header
- 如果当前线程 MDC 中没有 traceId，自动生成一个

### OkHttp

项目引入 `okhttp3` 后，starter 会自动创建 `TraceOkHttpInterceptor` Bean。需要手动将其添加到 `OkHttpClient`：

```java
@Configuration
public class OkHttpConfig {

    @Bean
    public OkHttpClient okHttpClient(TraceOkHttpInterceptor traceInterceptor) {
        return new OkHttpClient.Builder()
                .addInterceptor(traceInterceptor)
                .build();
    }
}
```

**传播方向：** MDC → 下游请求 Header

### gRPC

项目引入 `net.devh:grpc-spring-boot-starter` 后自动生效。Client 和 Server 拦截器均自动注册为全局拦截器。

**Client（发起调用）：** MDC → gRPC Metadata

**Server（接收调用）：** gRPC Metadata → MDC，处理完成后自动清理

### Kafka

项目引入 `spring-kafka` + `kafka-clients` 后自动生效。

**Producer：**
- 通过 `BeanPostProcessor` 自动向 `DefaultKafkaProducerFactory` 注入拦截器
- 发送消息时，将 MDC 中的 traceId 和 customFields 写入 Kafka RecordHeaders
- 无需任何手动配置

**Consumer：**
- starter 自动创建 `TraceConsumerInterceptor` Bean
- 需要在 `ConcurrentKafkaListenerContainerFactory` 中注册：

```java
@Configuration
public class KafkaConsumerConfig {

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> consumerFactory,
            TraceConsumerInterceptor<String, Object> traceConsumerInterceptor) {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setRecordInterceptor(traceConsumerInterceptor);
        return factory;
    }
}
```

**传播方向：** Producer 端 MDC → RecordHeaders → Consumer 端 MDC

### WebSocket (STOMP)

项目引入 `spring-boot-starter-websocket` 后自动生效。

**行为：**
- 客户端发送 STOMP 消息时，在 Native Headers 中携带 traceId
- 服务端接收后自动提取写入 MDC
- 服务端响应时自动将 MDC 中的 traceId 注入响应 Native Headers
- 支持 Executor 线程池场景，正确处理跨线程 MDC 传递
- 支持 PollableChannel 拉取场景

**客户端发送示例（JavaScript）：**

```javascript
stompClient.publish({
    destination: '/app/message',
    headers: { traceId: 'abc123def456' },
    body: JSON.stringify({ content: 'hello' })
});
```

### @Async 异步线程池

始终自动生效。starter 注册 `MdcTaskDecorator` Bean，用于在异步线程中保持 MDC 上下文。

需要在 `@Async` 线程池配置中使用该 decorator：

```java
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean
    public TaskExecutor taskExecutor(MdcTaskDecorator mdcTaskDecorator) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setTaskDecorator(mdcTaskDecorator);
        executor.initialize();
        return executor;
    }
}
```

如果项目中已有自定义的 `TaskDecorator`，`MdcTaskDecorator` 会自动链式包装，不会覆盖已有逻辑。

### @Scheduled 定时任务

始终自动生效。每次定时任务执行时自动生成新的 traceId，任务结束后清理。

适用于 `@Scheduled` 注解的方法，也可以通过 `@TraceId` 注解标记任意方法：

```java
@Component
public class MyTask {

    @Scheduled(fixedRate = 60000)
    public void scheduledJob() {
        // 自动拥有 traceId，无需手动处理
        log.info("执行定时任务");
    }

    @TraceId
    public void manualTraceMethod() {
        // 通过 @TraceId 注解，也会自动生成 traceId
        log.info("手动标记的方法");
    }
}
```

## 工具类 API

### TraceIds

```java
// 获取当前 traceId，不存在则返回 null
String traceId = TraceIds.get();

// 获取当前 traceId，不存在则生成随机值
String traceId = TraceIds.getOrRandom();

// 设置 traceId
TraceIds.set("abc123");

// 生成随机 traceId（32位十六进制字符串）
String random = TraceIds.random();

// 清理 traceId
TraceIds.clear();
```

### TraceContext

```java
// 设置自定义字段
TraceContext.set("userId", "12345");

// 获取自定义字段
String userId = TraceContext.get("userId");

// 清理单个字段
TraceContext.clear("userId");
```

## 设计原则

- **零侵入**：所有拦截器通过 `@ConditionalOnClass` 按需激活，不引入对应依赖则不激活
- **安全第一**：所有 trace 处理逻辑均包裹 try-catch，确保 trace 异常不会影响业务流程
- **自动清理**：每个场景在处理完成后自动清理 MDC，防止线程池复用导致上下文泄漏

## 项目结构

```
cc.wang1.trace
├── annotation
│   └── TraceId.java                    # @TraceId 方法标记注解
├── constant
│   └── TraceConstant.java              # 常量定义
├── context
│   └── TraceContext.java               # MDC 封装
├── util
│   └── TraceIds.java                   # traceId 工具类
├── properties
│   └── TraceProperties.java            # 配置属性
├── http
│   ├── TraceServletFilter.java         # HTTP traceId 过滤器
│   └── CustomFieldServletFilter.java   # HTTP 自定义字段过滤器
├── feign
│   └── FeignTraceInterceptor.java      # Feign 请求拦截器
├── okhttp
│   └── TraceOkHttpInterceptor.java     # OkHttp 请求拦截器
├── grpc
│   └── TraceGrpcInterceptor.java       # gRPC Client/Server 拦截器
├── kafka
│   ├── TraceProducerInterceptor.java   # Kafka Producer 拦截器
│   └── TraceConsumerInterceptor.java   # Kafka Consumer 拦截器
├── websocket
│   └── TraceChannelInterceptor.java    # WebSocket Channel 拦截器
├── decorator
│   └── MdcTaskDecorator.java           # @Async 线程池 MDC 装饰器
├── scheduled
│   ├── TraceScheduledProcessor.java    # @Scheduled 方法拦截器
│   └── TraceScheduledAdvisor.java      # @Scheduled AOP 切面
└── autoconfigure
    ├── TraceAutoConfigure.java
    ├── TraceServletAutoConfigure.java
    ├── FeignTraceAutoConfigure.java
    ├── OkHttpTraceAutoConfigure.java
    ├── GrpcTraceClientAutoConfigure.java
    ├── GrpcTraceServerAutoConfigure.java
    ├── KafkaTraceAutoConfigure.java
    ├── WebSocketTraceAutoConfigure.java
    └── AsyncTraceAutoConfigure.java
```

## 依赖版本

| 依赖 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.4.3 | Parent BOM |
| feign-core | 13.9.2 | 可选 |
| okhttp | 4.12.0 | 可选 |
| grpc-spring-boot-starter | 3.1.0.RELEASE | 可选 |
| spring-kafka / kafka-clients | 由 Spring Boot BOM 管理 | 可选 |
| spring-websocket / spring-messaging | 由 Spring Boot BOM 管理 | 可选 |
| jakarta.servlet-api | 由 Spring Boot BOM 管理 | 可选 |
