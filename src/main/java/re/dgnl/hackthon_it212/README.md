# Phần 1:
## Refactoring OrderService theo OCP và SRP

### Yêu cầu gốc

**PROMPT01:** Bạn là một Senior Backend Java Spring Boot developer với hơn 7 năm kinh nghiệm.

**PROMPT02:** Hãy tái cấu trúc hoàn toàn class OrderService sau đây theo nguyên tắc Open-Closed Principle (OCP) và Single Responsibility Principle (SRP). Mã nguồn mới phải đảm bảo rằng việc thêm 1 loại voucher mới, thêm 1 payment mới, hoặc thay đổi hình thức thông báo (email -> sms) sẽ không cần chạm vào hay sửa đổi hàm tính toán cốt lõi.

### Code gốc

```java
public class OrderService {
    public Order checkout(Cart cart, User user, String paymentMethod, String voucherCode) {
        if (user.getStatus() != 1) throw new RuntimeException("User locked");
       
        double total = 0;
        for (Item i : cart.getItems()) {
            total += i.getPrice() * i.getQuantity();
        }
       
        if (voucherCode != null) {
            if (voucherCode.startsWith("VIP")) total = total * 0.8;
            else if (voucherCode.startsWith("FREESHIP")) total = total - 30000;
        }
       
        if (paymentMethod.equals("MOMO")) {
            System.out.println("Connecting to Momo API...");
        } else if (paymentMethod.equals("VNPAY")) {
            System.out.println("Connecting to VNPay API...");
        } else {
            throw new RuntimeException("Payment not supported");
        }
       
        System.out.println("Sending email to " + user.getEmail() + " about order details...");
        return new Order(user, total, "SUCCESS");
    }
}

### Phần 2:
# JWT Authentication Filter - Graceful Error Handling

Bạn là Senior Java Spring Boot Security Developer. Hiện tại `JwtAuthenticationFilter` đang crash server (HTTP 500) khi gặp `ExpiredJwtException`. Tôi muốn xử lý graceful error handling.

---

## Code hiện tại và mã lỗi

```java
package com.rikkei.security;

import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            String username = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Logic set Authentication vào SecurityContext (đã rút gọn)
            }
        }

        filterChain.doFilter(request, response);
    }
}
```

### Stack Trace lỗi

```
io.jsonwebtoken.ExpiredJwtException: JWT expired at 2026-06-17T10:00:00Z. Current time: 2026-06-17T10:05:00Z
   at io.jsonwebtoken.impl.DefaultJwtParser.parse(DefaultJwtParser.java:381)
   at com.rikkei.security.JwtAuthenticationFilter.doFilterInternal(JwtAuthenticationFilter.java:45)
   at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:119)
```

---

## Yêu cầu chi tiết

1. **Bắt và xử lý các exception phổ biến:**
    - `ExpiredJwtException` → 401 `"Token has expired"`
    - `MalformedJwtException`, `SignatureException`, `UnsupportedJwtException` → 401 `"Invalid token"`
    - `IllegalArgumentException` → 401 `"Token is missing"`

2. Trả về **JSON response chuẩn** thay vì để Spring throw 500.

3. Sử dụng `JwtParserBuilder` theo cách hiện đại (không dùng `Jwts.parser()` deprecated).

4. Secret key nên lấy từ `@Value` hoặc Environment (không hardcode).

5. Thêm logging với **SLF4J**.

6. Giữ nguyên logic set Authentication nếu token hợp lệ.

---

## Hãy đưa ra

- Phân tích vấn đề
- Code hoàn chỉnh của `JwtAuthenticationFilter` sau refactor
- Code helper method để viết JSON error response (nếu cần)
- Gợi ý cải thiện thêm (Refresh Token, Blacklist, v.v.)

# Phần 3:
# Rikkei Logistics - System Analysis & Architecture Design

## Original Prompt

Bạn là Senior Solutions Architect với kinh nghiệm tư vấn công nghệ cho nhiều startup logistics tại Việt Nam (Ahamove, GHTK, Grab, J&T...).

Khách hàng là một startup đang xây dựng nền tảng **"Rikkei Logistics"** - dịch vụ giao hàng siêu tốc với:

- App mobile cho Khách hàng & Tài xế
- Web Admin cho nhân viên điều phối
- Theo dõi đơn hàng realtime
- Tính phí động theo khoảng cách + trọng lượng
- Hệ thống khách VIP
- Trạng thái đơn hàng cập nhật realtime

---

## Tech Stack — Rikkei Logistics

### 1. Bảng tóm tắt

| Layer | Công nghệ | Lý do chọn |
|---------|---------|---------|
| Backend | Node.js + NestJS | TypeScript, ecosystem lớn |
| Realtime | Socket.io + Redis Pub/Sub | Tracking realtime |
| Mobile | React Native + Expo | 1 codebase iOS + Android |
| Web Admin | Next.js | SSR, chia sẻ code |
| Database | PostgreSQL + PostGIS | GIS query |
| Cache/Queue | Redis + BullMQ | Cache + Queue |
| Maps | Google Maps + OSRM | ETA, routing |
| Notification | Firebase FCM | Push notification |
| Payment | VNPay + MoMo | Phổ biến tại VN |
| Cloud | AWS Singapore | Latency thấp |
| DevOps | Docker + GitHub Actions | CI/CD |
| Monitoring | Grafana + Sentry | Monitoring |

---

### 2. Lý do chọn công nghệ

#### NestJS

- TypeScript xuyên suốt Backend → Frontend → Mobile
- Giảm bug integration
- Dễ tuyển dụng tại Việt Nam
- Chi phí thấp hơn Java/Go

#### PostgreSQL + PostGIS

- Tìm driver gần nhất trong bán kính 3km
- Hỗ trợ GIS mạnh
- Open Source

#### React Native + Expo

- Một codebase cho iOS và Android
- OTA Update
- Giảm chi phí phát triển

#### Redis Pub/Sub

- Realtime Tracking
- Hỗ trợ scale Socket.io

---

### 3. Ưu điểm

- TypeScript unified
- Open-source
- Chi phí thấp
- Scale tốt

### 4. Nhược điểm

| Vấn đề | Giải pháp |
|---------|---------|
| NodeJS CPU-bound | Worker Threads |
| Socket Scale | Redis Adapter |
| K8S phức tạp | ECS trước |

---

### 5. Kiến trúc

```text
[Customer App]
       |
[Driver App]
       |
[Admin Web]
       |
    API Gateway
       |
+------------------+
| NestJS Monolith  |
+------------------+
       |
+------------------+
| PostgreSQL       |
+------------------+
       |
+------------------+
| Redis            |
+------------------+
       |
External Services
- Maps
- FCM
- VNPay
- MoMo
```

---

### 6. Timeline

| Giai đoạn | Tuần |
|-----------|------|
| Foundation | 1-4 |
| Core Features | 5-10 |
| Advanced Features | 11-14 |
| Launch | 15-16 |

---

### 7. Team

- 2 Backend
- 2 Mobile
- 1 Frontend
- 1 QA
- 1 DevOps (Part-time)

Tổng: 7 người

---

# Business Analysis

## Roles

### Customer

- Standard
- VIP

### Driver

- Nhận đơn
- Cập nhật trạng thái
- Chia sẻ GPS

### Admin

- Quản lý hệ thống
- Điều phối đơn
- Cấu hình giá

---

# Use Cases

## Customer

- Đăng ký
- Đăng nhập
- Tạo đơn
- Theo dõi đơn
- Thanh toán
- Đánh giá tài xế

## Driver

- Nhận đơn
- Từ chối đơn
- Cập nhật trạng thái
- Theo dõi thu nhập

## Admin

- Quản lý User
- Quản lý Driver
- Quản lý đơn hàng
- Báo cáo

---

# Pricing Rules

## Distance Fee

```text
<= 5km      => 40.000 VNĐ

> 5km
=> 40.000 + (distance - 5) * 5.000
```

## VIP

```text
Distance Fee = 0
```

## Weight Fee

```text
< 10kg
=> 0%

10kg - 30kg
=> +20%

>30kg
=> +20% + 100.000
```

## Formula

```text
Total Fee = Distance Fee + Weight Surcharge
```

---

# Core Entities

## User

```text
user_id
email
phone
password_hash
role
status
```

## Customer

```text
customer_id
user_id
tier
vip_started_at
vip_expired_at
```

## Driver

```text
driver_id
user_id
vehicle_id
license_number
rating
current_location
```

## Vehicle

```text
vehicle_id
license_plate
vehicle_type
max_weight
```

## Order

```text
order_id
customer_id
driver_id
pickup_address
dropoff_address
distance_km
weight_kg
distance_fee
weight_surcharge
total_fee
status
```

## Payment

```text
payment_id
order_id
amount
method
status
```

## TrackingLog

```text
tracking_id
order_id
driver_id
latitude
longitude
tracked_at
```

## OrderStatusHistory

```text
history_id
order_id
old_status
new_status
changed_at
```

---

# ERD

```mermaid
erDiagram

USERS ||--o| CUSTOMERS : has
USERS ||--o| DRIVERS : has

CUSTOMERS ||--o{ ORDERS : creates
DRIVERS ||--o{ ORDERS : delivers

ORDERS ||--|| PAYMENTS : payment

ORDERS ||--o{ TRACKING_LOGS : tracks

ORDERS ||--o{ ORDER_STATUS_HISTORY : history
```

---

# Database Tables

1. users
2. customers
3. drivers
4. vehicles
5. orders
6. payments
7. pricing_rules
8. tracking_logs
9. order_status_history
10. ratings
11. notifications
12. driver_sessions

---

# Indexes

## Users

```sql
CREATE UNIQUE INDEX idx_users_email
ON users(email);

CREATE UNIQUE INDEX idx_users_phone
ON users(phone);
```

## Orders

```sql
CREATE INDEX idx_orders_customer
ON orders(customer_id);

CREATE INDEX idx_orders_driver
ON orders(driver_id);

CREATE INDEX idx_orders_status
ON orders(status);
```

## PostGIS

```sql
CREATE INDEX idx_driver_location
ON drivers
USING GIST(current_location);
```

---

# Performance Notes

## Snapshot Pricing

Lưu:

- distance_fee
- weight_surcharge
- total_fee

vào bảng orders.

## Tracking

Redis:
- Pub/Sub
- Socket Events

PostgreSQL:
- Tracking Logs

## Partition

```text
tracking_logs_2026_01
tracking_logs_2026_02
tracking_logs_2026_03
```

---

# Future Expansion

- Wallet
- Promotion
- Coupon
- Dynamic Pricing
- Fleet Management
- Warehouse
- Route Optimization
- Multi-stop Delivery
