# Spring Boot 用户增删改查（CRUD）学习 Demo

这是一个面向 Java 初学者的 **Spring Boot 3** 入门项目，用最少的代码完整演示了一个「用户管理」REST API 的增删改查。项目采用经典的分层架构，使用 **MySQL 8** 作为生产/运行数据库（测试时自动切换到 H2 内存数据库），开箱即用。

---

## 一、你会学到什么

- Spring Boot 的自动配置与启动流程
- Spring MVC 如何编写 RESTful 接口
- 经典三层架构：Controller → Service → Repository
- Spring Data JPA / Hibernate 的基本用法
- 如何配置 MySQL 数据源与 MySQL Connector/J 驱动
- 依赖注入（构造器注入）的写法
- 事务注解 `@Transactional` 的使用
- 全局异常处理 `@RestControllerAdvice`
- 用 Maven 运行、打包和测试 Spring Boot 项目
- 测试环境与运行环境使用不同数据库配置的做法

---

## 二、技术栈

| 技术 | 版本 | 说明 |
| --- | --- | --- |
| JDK | 21 | 本机通过 javm 管理，执行 `javm use 21` |
| Spring Boot | 3.3.5 | 基于 Spring Framework 6 |
| Spring MVC | 6.x | 提供 REST API |
| Spring Data JPA | 3.x | 持久层框架 |
| Hibernate | 6.x | JPA 实现 |
| MySQL | 8.x | 运行环境下的数据库 |
| MySQL Connector/J | 8.x | MySQL JDBC 驱动（Spring Boot 自动管理版本） |
| H2 Database | 2.x | **仅测试使用**，避免测试依赖本机 MySQL |
| Maven | 3.9+ | 项目构建工具（本机 3.10.2） |
| JUnit 5 | - | 单元测试 |

> 说明：主配置 `src/main/resources/application.properties` 使用 MySQL；测试配置 `src/test/resources/application.properties` 使用 H2。这是 Spring Boot 项目的常见做法，保证 `mvn test` 不依赖外部数据库。

---

## 三、环境准备

1. **JDK 21**：终端执行 `java -version` 应显示 `21.0.2` 左右的版本。如果用 javm 管理，新开终端后执行 `javm use 21`。
2. **Maven**：终端执行 `mvn -v` 确认可用。
3. **MySQL 8**：本机需安装并启动 MySQL 服务，端口默认 `3306`。
4. **IDE**（可选）：IntelliJ IDEA 或 VS Code，直接导入 Maven 项目即可。

### 创建数据库

用 MySQL 客户端登录（密码换成你自己的）：

```powershell
mysql -u root -p
```

执行：

```sql
CREATE DATABASE spring_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 修改数据库账号密码

打开 `src/main/resources/application.properties`，按你的本机情况修改：

```properties
spring.datasource.username=root
spring.datasource.password=930911
```

---

## 四、快速开始

### 方式一：Maven 插件直接运行（推荐）

```powershell
cd d:\github\spring-demo
mvn spring-boot:run
```

看到控制台出现 `Started DemoApplication in x.xxx seconds` 即启动成功。首次启动 Hibernate 会根据实体自动创建 `users` 表（`ddl-auto=update`），`DataInitializer` 会插入 3 条示例数据（张三、李四、王五）。

### 方式二：打包后运行

```powershell
mvn clean package
java -jar target\spring-demo-0.0.1-SNAPSHOT.jar
```

### 验证

- 用户列表接口：<http://localhost:8080/api/users>
- 查看 MySQL 数据：

```sql
USE spring_demo;
SELECT * FROM users;
```

也可以直接用 Navicat、DBeaver 等图形化工具连接 `localhost:3306/spring_demo` 查看。

### 运行单元测试

```powershell
mvn test
```

测试会自动使用 H2 内存数据库（配置在 `src/test/resources/application.properties`），不需要 MySQL 服务在运行。

---

## 五、项目结构

```
spring-demo
├── pom.xml                                  # Maven 依赖与构建配置
├── src
│   ├── main
│   │   ├── java/com/example/demo
│   │   │   ├── DemoApplication.java          # 启动类
│   │   │   ├── config
│   │   │   │   └── DataInitializer.java      # 启动时插入示例数据
│   │   │   ├── controller
│   │   │   │   └── UserController.java       # REST 接口层
│   │   │   ├── entity
│   │   │   │   └── User.java                 # 用户实体（对应数据库表）
│   │   │   ├── exception
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── repository
│   │   │   │   └── UserRepository.java       # 数据访问层
│   │   │   └── service
│   │   │       ├── UserService.java          # 业务逻辑接口
│   │   │       └── impl/UserServiceImpl.java # 业务逻辑实现
│   │   └── resources
│   │       └── application.properties        # 运行配置（MySQL）
│   └── test
│       ├── java/com/example/demo
│       │   └── DemoApplicationTests.java      # 上下文加载测试
│       └── resources
│           └── application.properties        # 测试配置（H2）
└── README.md
```

请求流转路径：

```
HTTP 请求 → Controller → Service → Repository → MySQL 数据库
HTTP 响应 ← Controller ← Service ← Repository ← MySQL 数据库
```

---

## 六、API 接口文档

Base URL：`http://localhost:8080`

| 方法 | 路径 | 说明 | 请求体 | 成功响应 |
| --- | --- | --- | --- | --- |
| GET | `/api/users` | 查询所有用户 | 无 | 200 + 用户数组 |
| GET | `/api/users/{id}` | 按 ID 查询用户 | 无 | 200 + 用户对象 |
| GET | `/api/users/search?name=张` | 按名字模糊搜索 | 无 | 200 + 用户数组 |
| POST | `/api/users` | 新增用户 | JSON 用户对象 | 201 + 新用户（含 id） |
| PUT | `/api/users/{id}` | 更新用户 | JSON 用户对象 | 200 + 更新后的用户 |
| DELETE | `/api/users/{id}` | 删除用户 | 无 | 204 无响应体 |

用户 JSON 格式：

```json
{
  "name": "赵六",
  "email": "zhaoliu@example.com",
  "age": 28
}
```

### 调用示例（PowerShell）

```powershell
# 1. 查询所有用户
Invoke-RestMethod http://localhost:8080/api/users | ConvertTo-Json

# 2. 查询单个用户
Invoke-RestMethod http://localhost:8080/api/users/1 | ConvertTo-Json

# 3. 模糊搜索
Invoke-RestMethod 'http://localhost:8080/api/users/search?name=张' | ConvertTo-Json

# 4. 新增用户
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/users `
  -ContentType 'application/json' `
  -Body '{"name":"赵六","email":"zhaoliu@example.com","age":28}' | ConvertTo-Json

# 5. 更新用户
Invoke-RestMethod -Method Put -Uri http://localhost:8080/api/users/1 `
  -ContentType 'application/json' `
  -Body '{"name":"张三丰","email":"zhangsanfeng@example.com","age":35}' | ConvertTo-Json

# 6. 删除用户
Invoke-RestMethod -Method Delete -Uri http://localhost:8080/api/users/1
```

### 调用示例（curl / Git Bash）

```bash
curl http://localhost:8080/api/users
curl http://localhost:8080/api/users/1
curl "http://localhost:8080/api/users/search?name=张"
curl -X POST http://localhost:8080/api/users -H "Content-Type: application/json" \
  -d '{"name":"赵六","email":"zhaoliu@example.com","age":28}'
curl -X PUT http://localhost:8080/api/users/1 -H "Content-Type: application/json" \
  -d '{"name":"张三丰","email":"zhangsanfeng@example.com","age":35}'
curl -X DELETE http://localhost:8080/api/users/1
```

### 错误响应示例

访问不存在的用户 `GET /api/users/999`：

```json
{
  "timestamp": "2026-12-08T10:00:00",
  "status": 404,
  "message": "User not found with id: 999"
}
```

---

## 七、核心代码讲解

### 1. 启动类 `DemoApplication.java`

```java
@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

`@SpringBootApplication` 是组合注解，等价于：

- `@SpringBootConfiguration`：标记为配置类
- `@EnableAutoConfiguration`：根据 classpath 自动配置（看到 `spring-boot-starter-web` 就自动配好 Tomcat 和 MVC）
- `@ComponentScan`：扫描当前包及子包下的组件（Controller / Service / Repository 等）

### 2. 实体 `User.java`

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    ...
}
```

- `@Entity`：告诉 JPA 这是一个实体类，对应一张表
- `@Table(name = "users")`：指定表名
- `@Id` + `@GeneratedValue(IDENTITY)`：主键自增，对应 MySQL 的 `AUTO_INCREMENT`
- `@Column(nullable = false, unique = true)`：字段约束，对应 MySQL 的 `NOT NULL` / `UNIQUE`
- `application.properties` 中 `spring.jpa.hibernate.ddl-auto=update` 表示启动时自动根据实体创建/更新表结构

### 3. 数据访问层 `UserRepository.java`

```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByNameContaining(String name);
}
```

只需要定义接口，Spring Data JPA 会在运行时自动生成实现类：

- 继承 `JpaRepository<User, Long>` 后就免费获得 `findAll()`、`findById()`、`save()`、`delete()` 等方法
- `findByEmail`、`findByNameContaining` 是按**方法名约定**自动生成的查询（无需写 SQL）
- `nameContaining` 对应 SQL 的 `LIKE '%name%'`

### 4. 业务层 `UserServiceImpl.java`

```java
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
```

- `@Service`：标记为业务逻辑组件，交给 Spring 容器管理
- 构造器注入：Spring 自动把 `UserRepository` 传进来，比 `@Autowired` 字段注入更推荐
- `@Transactional`：声明事务，`readOnly = true` 表示只读事务，写操作用默认事务
- 查询不到时抛出自定义异常，由全局异常处理器转成 404 响应

### 5. 控制层 `UserController.java`

```java
@RestController
@RequestMapping("/api/users")
public class UserController {
    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) { ... }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) { ... }
}
```

- `@RestController` = `@Controller` + `@ResponseBody`，返回值直接序列化为 JSON
- `@RequestMapping("/api/users")`：该控制器所有接口的公共前缀
- `@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping`：分别对应 HTTP 的 GET / POST / PUT / DELETE
- `@PathVariable`：取 URL 路径中的变量
- `@RequestBody`：把请求体 JSON 自动转成 User 对象
- `ResponseEntity`：可以自定义 HTTP 状态码，例如创建成功返回 201，删除成功返回 204

### 6. 全局异常处理 `GlobalExceptionHandler.java`

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(...) { ... }
}
```

`@RestControllerAdvice` 会拦截所有 Controller 抛出的异常，统一转换成 JSON 响应，避免每个 Controller 都写 try-catch。

### 7. 数据初始化 `DataInitializer.java`

```java
@Bean
CommandLineRunner initUserData(UserRepository userRepository) {
    return args -> {
        if (userRepository.count() == 0) {
            userRepository.save(new User("张三", "zhangsan@example.com", 20));
            ...
        }
    };
}
```

`CommandLineRunner` 会在 Spring Boot 启动完成后自动执行，这里用来插入几条测试数据，方便一打开就有东西可查。因为 MySQL 数据会持久化，只有表为空时才会插入，重启不会重复添加。

### 8. 配置文件 `application.properties`

运行配置（MySQL）：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/spring_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=930911
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

- `spring.datasource.url`：JDBC 连接串，`spring_demo` 是数据库名
- `serverTimezone=Asia/Shanghai`：避免 MySQL 8 出现时区报错
- `allowPublicKeyRetrieval=true&useSSL=false`：MySQL 8 常见连接参数
- `com.mysql.cj.jdbc.Driver`：MySQL 8 的驱动类，由 `mysql-connector-j` 依赖提供
- `show-sql=true`：控制台打印 Hibernate 生成的 SQL，观察 JPA 在背后做了什么

测试配置 `src/test/resources/application.properties` 使用 H2：

```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
```

测试时 Spring Boot 优先加载 `src/test/resources` 下的同名配置，覆盖主配置，因此 `mvn test` 不需要 MySQL 服务。

---

## 八、建议的学习步骤

1. **准备数据库**：确认 MySQL 已启动，创建 `spring_demo` 库，并把账号密码填进配置。
2. **先跑起来**：执行 `mvn spring-boot:run`，看启动日志，打开 `/api/users` 看到 JSON 数组。
3. **看数据库**：用 mysql 命令行或图形化工具执行 `SELECT * FROM users;`，确认表和数据。
4. **调用所有接口**：用 PowerShell 的 `Invoke-RestMethod` 或 Postman 把 6 个接口都调一遍，观察状态码和返回值；调完再查一次数据库，看数据变化。
5. **跟着请求走一遍代码**：以 `GET /api/users/1` 为例，从 `UserController.getUser()` → `UserServiceImpl.findById()` → `UserRepository.findById()`，理解调用链。
6. **打开 SQL 日志**：观察每次接口调用打印的 SQL，理解 JPA 生成的语句。
7. **动手改**：
   - 给用户实体加 `phone` 字段，重启看 MySQL 表结构变化
   - 在 `UserService` 里加「邮箱重复检查」
   - 给接口加上参数校验（`@Valid` + `@NotBlank`）
   - 给用户列表加分页（Spring Data JPA 的 `Pageable`）

---

## 九、常见问题

**Q：启动时报端口 8080 被占用？**
修改 `application.properties` 中的 `server.port=8081`。

**Q：`java -version` 不是 21？**
如果用 javm 管理，先执行 `javm use 21`；确认 PATH 中 JDK 的 `bin` 目录有效。

**Q：报 `Communications link failure` / 连接被拒绝？**
确认 MySQL 服务已启动、端口 3306 没被改；检查 `spring.datasource.url` 中的库和端口。

**Q：报 `Access denied for user 'root'@'localhost'`？**
`application.properties` 里的用户名/密码和本机 MySQL 不一致，改成你自己的账号密码。

**Q：报 `Unknown database 'spring_demo'`？**
先执行 `CREATE DATABASE spring_demo DEFAULT CHARACTER SET utf8mb4;`。

**Q：报时区相关错误？**
确认 JDBC URL 包含 `serverTimezone=Asia/Shanghai`（或与你本机时区一致）。

**Q：为什么测试不需要 MySQL？**
`src/test/resources/application.properties` 用 H2 覆盖了主配置，H2 依赖在 `pom.xml` 中是 `test` scope，只参与测试。

**Q：为什么查询单个用户返回 404 JSON 而不是白页？**
因为配置了 `GlobalExceptionHandler`，把 `ResourceNotFoundException` 统一转成了 404 响应。

---

## 十、扩展练习清单

- [ ] 加入 Lombok 简化 getter/setter
- [ ] 用 DTO 替代直接暴露 Entity
- [ ] 加入 Bean Validation 参数校验
- [ ] 实现分页与排序接口
- [ ] 用 Flyway / Liquibase 管理数据库版本（替代 `ddl-auto`）
- [ ] 引入 Springdoc OpenAPI 生成接口文档
- [ ] 为 Service 编写 JUnit 单元测试
- [ ] 加入 Spring Security 做登录认证

祝你学习顺利！
