# Demo 2 – Spring Security 6 với DB (theo slide)

Flow 8 bước: (1) DB → (2) Kết nối → (3) Entity → (4) Repository → (5) Service (UserDetailsService) → (6) Convert UserInfo→UserDetails → (7) Sửa SecurityConfig dùng service + API thêm user → (8) Test.

## 1) Dependencies (pom.xml)
- Web, Security, Lombok, Thymeleaf (giống Demo 1)
- JPA: `spring-boot-starter-data-jpa`
- SQL Server driver: `com.microsoft.sqlserver:mssql-jdbc` (nếu dùng MySQL, đổi sang `mysql-connector-j` và cấu hình tương ứng)

## 2) Kết nối DB (src/main/resources/application.properties)
```
spring.datasource.url=jdbc:sqlserver://THANHNHAN;instanceName=MSSQLSERVER01;databaseName=Graphql;encrypt=false;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=123456
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```
Hãy sửa url/username/password/instanceName/databaseName theo máy của bạn.

## 3) Entity tối thiểu
- `vn.iotstar.entity.UserInfo`: id, username, password, roles (ví dụ: "ROLE_USER,ROLE_ADMIN"), enabled

## 4) Repository
- `vn.iotstar.repository.UserInfoRepository` extends `JpaRepository<UserInfo, Long>` và có `findByUsername`

## 5) Service (UserDetailsService)
- `vn.iotstar.service.UserInfoDetailService` implements `UserDetailsService` → load user từ DB theo username

## 6) Convert sang UserDetails
- `vn.iotstar.service.UserInfoUserDetails` → chuyển chuỗi roles sang authorities

## 7) SecurityConfig (không dùng in-memory nữa)
- `vn.iotstar.config.SecurityConfig` dùng `DaoAuthenticationProvider` + `UserInfoDetailService`
- Mở `/`, `/hello`, `/users` (POST tạo user); chặn `/customers/all` cho ADMIN; còn lại authenticated
- CSRF tắt để gọi POST /users bằng REST client dễ dàng

## 8) Controller & Endpoints
- `vn.iotstar.restcontroller.UserController`
	- POST `/users` → thêm user nhanh vào DB (mặc định roles=ROLE_USER nếu không gửi)
- `vn.iotstar.restcontroller.CustomerController`
	- GET `/hello` → mở (permitAll)
	- GET `/customers/all` → chỉ ADMIN
	- GET `/customers/{code}` →
		- USER: chỉ được xem đúng id của chính mình (code dạng 3 ký tự: 001, 002, 003...)
		- ADMIN: xem bất kỳ code nào
	- GET `/customers` → yêu cầu đăng nhập (giữ để test tổng quát)

---

## Chạy ứng dụng
PowerShell (Windows):
```powershell
mvn spring-boot:run
```

## Thêm user mẫu
- Tạo ADMIN:
```powershell
$body = @{ username = "admin"; password = "123"; roles = "ROLE_ADMIN" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/users -ContentType 'application/json' -Body $body
```
- Tạo USER (ghi nhận id trả về để biết code 3 chữ số):
```powershell
$body = @{ username = "user"; password = "123"; roles = "ROLE_USER" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/users -ContentType 'application/json' -Body $body
```

## Kiểm thử nhanh
- Mở endpoint public:
	- http://localhost:8080/hello → "Hello everyone"

- USER chỉ xem hồ sơ của chính mình (ví dụ id=3 → code=003):
```powershell
$pair = 'user:123'
$b64 = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($pair))
$headers = @{ Authorization = "Basic $b64" }
Invoke-WebRequest -UseBasicParsing -Headers $headers -Uri http://localhost:8080/customers/003 | Select-Object -Expand Content
```

- USER không được truy cập tất cả khách hàng:
```powershell
(Invoke-WebRequest -UseBasicParsing -Headers $headers -Uri http://localhost:8080/customers/all -MaximumRedirection 0 -ErrorAction SilentlyContinue).StatusCode
# Kết quả: 403
```

- ADMIN được truy cập tất cả khách hàng:
```powershell
$pair = 'admin:123'
$b64 = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($pair))
$headers = @{ Authorization = "Basic $b64" }
(Invoke-WebRequest -UseBasicParsing -Headers $headers -Uri http://localhost:8080/customers/all).StatusCode
# Kết quả: 200
```

## Ghi chú
- Nếu dùng MySQL: thay `mssql-jdbc` bằng `mysql-connector-j` và đổi `spring.datasource.*` theo MySQL.
- Nếu app không khởi động: kiểm tra chuỗi kết nối, database, quyền, driver.
- Quy ước code 3 ký tự cho id: 1→001, 2→002, 12→012 (dùng id thực nhận được sau khi tạo user).
