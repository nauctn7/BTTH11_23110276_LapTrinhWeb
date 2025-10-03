# Demo 1: Spring Security 6 Cơ Bản - Cài đặt, Cấu hình, Phân quyền

## Tổng quan
Demo 1 thực hiện theo đúng slide "03_springsecurity6" với Spring Boot 3.x và Spring Security 6.

## Cấu trúc Project

### Dependencies (pom.xml)
- Spring Boot Starter Web
- Spring Boot Starter Security  
- Spring Boot Starter Thymeleaf
- Spring Boot DevTools
- Lombok

### Classes chính

1. **CustomerController** (`vn.iotstar.restcontroller.CustomerController`)
   - `/hello` - Endpoint mở (permitAll)
   - `/customers` - Endpoint cần đăng nhập (authenticated)

2. **SecurityConfig** (`vn.iotstar.config.SecurityConfig`)
   - Cấu hình Spring Security 6 với SecurityFilterChain
   - Tạo 2 user trong bộ nhớ: user/123 và admin/123
   - Sử dụng BCryptPasswordEncoder

## Cách test

### Bước 1: Chạy ứng dụng
```bash
mvn spring-boot:run
```
Ứng dụng sẽ chạy trên http://localhost:8080

### Bước 2: Test endpoint mở
Truy cập: http://localhost:8080/hello
- **Kết quả mong đợi**: Hiển thị "Hello everyone" mà không cần đăng nhập

### Bước 3: Test endpoint cần xác thực
Truy cập: http://localhost:8080/customers
- **Kết quả mong đợi**: Tự động chuyển hướng đến trang đăng nhập `/login`

### Bước 4: Đăng nhập
Tại trang login, sử dụng một trong hai tài khoản:
- **User**: username=`user`, password=`123`
- **Admin**: username=`admin`, password=`123`

### Bước 5: Xem kết quả sau đăng nhập
Sau khi đăng nhập thành công, truy cập lại http://localhost:8080/customers
- **Kết quả mong đợi**: Hiển thị JSON `["An","Binh","Chau"]`

## Các tính năng Spring Security 6

1. **SecurityFilterChain** thay cho WebSecurityConfigurerAdapter (deprecated)
2. **InMemoryUserDetailsManager** để tạo user test
3. **BCryptPasswordEncoder** để mã hóa mật khẩu
4. **Form Login** và **HTTP Basic** authentication
5. **Phân quyền URL** với `permitAll()` và `authenticated()`

## Notes
- Demo 1 tập trung vào cấu hình cơ bản Spring Security
- Không sử dụng Database (in-memory users)
- Không sử dụng JWT (sẽ có ở Demo tiếp theo)
- Tuân thủ đúng theo slide hướng dẫn

## Logout
Để logout, truy cập: http://localhost:8080/logout