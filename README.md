# MAX 酒店 · 后端服务

Spring Boot 3.5.16 + JdbcTemplate + MySQL 8 + Java 17。

覆盖：账号注册登录、房型/餐饮/活动、预订订单、后台管理（统计 / 订单审核 / 房型维护）。

---

## 一、怎么启动

**方式一**：双击 `启动服务.bat`

**方式二（IDEA）**：打开 `D:\hotel-server`，运行 `HotelApplication`

**方式三（命令行）**：

```bat
cd /d D:\hotel-server
set JAVA_HOME=D:\WebPrograme
mvn spring-boot:run
```

启动成功：`Tomcat started on port 8080 (http)`，随后**自动打开浏览器** <http://localhost:8080/index.html>。

> 后端把 `D:\jiudian1` 配置成了静态资源目录（`spring.web.resources.static-locations`），
> 所以整个网站在 8080 端口就能访问，不需要另外部署前端。
> 不想要自动弹浏览器，把 `app.open-browser` 设为 `false`。

> 首次启动会自动建演示数据（管理员、2 个用户、3 房型、3 菜品、3 活动），表里已有数据就跳过，不会重复插入。

---

## 二、演示账号

| 账号 | 密码 | 角色 | 能做什么 |
|---|---|---|---|
| `admin` | `admin123` | 管理员 | 登录后台：看统计、改订单状态、增删改房型 |
| `user` | `user123` | 普通用户 | 登录、下单、看自己的订单 |
| — | — | 游客 | 不登录也能下单，但订单不绑定账号 |

密码用 PBKDF2-HmacSHA256 + 随机盐存库，不存明文。

---

## 三、接口清单

### 账号 `/api/auth`

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/register` | 注册，body：`{username, password, nickname, phone}` |
| POST | `/login` | 登录，body：`{username, password}`，返回 `{token, user}` |
| POST | `/logout` | 退出（需 token） |
| GET | `/me` | 当前用户（需 token） |

token 放在请求头：`Authorization: Bearer <token>`（也支持 `X-Token`）。有效期 12 小时，存在内存里，重启服务后需重新登录。

### 内容 `/api`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/rooms` | 房型列表（只返回上架的） |
| GET | `/dishes` | 菜品列表 |
| GET | `/activities` | 娱乐活动列表 |

### 预订 `/api/bookings`

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/bookings` | 全部订单（可选 `?phone=`） |
| GET | `/api/bookings/mine` | 当前用户的订单（需 token） |
| POST | `/api/bookings` | 下单（带 token 时会绑定 user_id） |
| POST | `/api/bookings/{订单号}/cancel` | 取消订单 |
| GET | `/api/bookings/items` | 价目表 |

下单请求体：

```json
{
  "item": "豪华间",
  "qty": 2,
  "checkin": "2027-01-05",
  "checkout": "2027-01-08",
  "name": "张先生",
  "phone": "13800138000",
  "note": "无烟房"
}
```

服务端强制校验：项目必须存在、数量 1–5、姓名≥2 字、手机号 `1[3-9]\d{9}`、退房晚于入住、**总价按价目表重算**（不采信前端传来的价格）。

### 后台 `/api/admin`（需管理员 token）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/stats` | 统计：订单数 / 待确认 / 营业额 / 用户数 / 房型数 |
| GET | `/bookings` | 全部订单 |
| POST | `/bookings/{订单号}/status` | 改状态，body：`{status}`，取值见下 |
| GET | `/rooms` | 全部房型（含下架） |
| POST | `/rooms` | 新增或修改房型（带 id 即修改） |
| DELETE | `/rooms/{id}` | 删除房型 |
| GET | `/users` | 用户列表 |

订单状态只能是：`待确认`、`已确认`、`已入住`、`已完成`、`已取消`。

错误统一返回：

```json
{ "success": false, "message": "姓名至少 2 个字" }
```

401 = 未登录，403 = 不是管理员，400 = 参数不合法。

---

## 四、数据库

库 `hotel_db`，字符集 utf8mb4。建表脚本：`sql/schema.sql`（可重复执行，会清空重建）。

| 表 | 说明 |
|---|---|
| `user` | 账号，含 role（USER/ADMIN）、积分 |
| `room` | 房型，含面积、床型、可住人数、标签 |
| `dish` | 菜品 |
| `activity` | 娱乐活动 |
| `booking` | 订单，含 user_id 关联用户 |

连接配置在 `src/main/resources/application.properties`：

```properties
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/hotel_db?...
spring.datasource.username=root
spring.datasource.password=root
```

---

## 五、重新打包

```bat
cd /d D:\hotel-server
mvn clean package -DskipTests
```

产物 `target\hotel-server-1.0.0.jar`（约 23 MB）。

> Maven 已配置阿里云镜像（`C:\Users\<你>\.m2\settings.xml`），国内下载依赖不会卡。

---

## 六、代码结构

```
src/main/java/com/max/hotel/
├── HotelApplication.java    启动类
├── AuthController.java      注册/登录/登出
├── AuthService.java         账号查询 + token 管理
├── AuthException.java       401/403 异常
├── PasswordUtil.java        PBKDF2 加密
├── BookingController.java   预订接口
├── BookingService.java      校验 + 算价 + 订单号
├── BookingRepository.java   订单数据访问
├── ContentController.java   房型/菜品/活动
├── ContentService.java      内容查询 + 房型维护
├── AdminController.java     后台接口
├── DataInitializer.java     启动灌演示数据
└── GlobalExceptionHandler.java  统一异常
```

---

## 七、如果组里要求 SSM 或 MyBatis

- 数据访问只有 `BookingRepository` / `ContentService` 两处用 JdbcTemplate，换成 MyBatis Mapper 不影响 Controller
- 表结构不用动，直接迁移
