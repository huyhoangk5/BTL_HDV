# FBookShop - Multi-Module Spring Boot Project

Dự án FBookShop là một hệ thống quản lý cửa hàng sách được xây dựng theo kiến trúc microservices với Spring Boot.

## Cấu trúc dự án

```
FBookShop/
├── admin-service/          # Service quản trị (Port: 8086)
├── auth-service/           # Service xác thực & JWT (Port: 8081)
├── catalog-service/        # Service quản lý danh mục sách (Port: 8082)
├── shop-service/           # Service quản lý giỏ hàng & đơn hàng (Port: 8083)
├── gift-service/           # Service quà tặng (Port: 8084)
├── payment/                # Service thanh toán (Port: 8085)
├── bank-service/           # Service ngân hàng (Port: 8087)
├── membership-service/     # Service thành viên (Port: 8088)
├── api-gateway/            # API Gateway (Port: 8089)
└── pom.xml                 # Parent POM
```

## Yêu cầu hệ thống

- Java 21
- Maven 3.6+
- MySQL 8.0+
- IDE: IntelliJ IDEA / Eclipse / VS Code

## Cấu hình Database

Tạo database MySQL:

```sql
CREATE DATABASE database CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Cấu hình kết nối trong file `application.properties` của mỗi service:
- URL: `jdbc:mysql://localhost:3306/database`
- Username: `root`
- Password: `123456`

## Cài đặt và chạy

### 1. Build toàn bộ dự án

```bash
mvn clean install
```

### 2. Chạy từng service riêng lẻ

#### Cách 1: Sử dụng Maven
```bash
# Auth Service (Port 8081)
cd auth-service
mvn spring-boot:run

# Catalog Service (Port 8082)
cd catalog-service
mvn spring-boot:run

# Shop Service (Port 8083)
cd shop-service
mvn spring-boot:run

# Gift Service (Port 8084)
cd gift
mvn spring-boot:run

# Payment Service (Port 8085)
cd payment
mvn spring-boot:run

# Admin Service (Port 8086)
cd admin-service
mvn spring-boot:run
```

#### Cách 2: Chạy file JAR
```bash
# Build trước
mvn clean package

# Chạy từng service
java -jar auth-service/target/auth-service-0.0.1-SNAPSHOT.jar
java -jar catalog-service/target/catalog-service-0.0.1-SNAPSHOT.jar
java -jar shop-service/target/shop-service-0.0.1-SNAPSHOT.jar
java -jar gift/target/gift-0.0.1-SNAPSHOT.jar
java -jar payment/target/payment-0.0.1-SNAPSHOT.jar
java -jar admin-service/target/admin-service-0.0.1-SNAPSHOT.jar
```

### 3. Chạy tất cả services cùng lúc (Windows)

Sử dụng script `start-all-services.bat`:

```bash
start-all-services.bat
```

## Ports của các service

| Service | Port | Mô tả |
|---------|------|-------|
| auth-service | 8081 | Xác thực & JWT |
| catalog-service | 8082 | Quản lý danh mục sách |
| shop-service | 8083 | Giỏ hàng & đơn hàng |
| gift-service | 8084 | Quà tặng |
| payment-service | 8085 | Thanh toán |
| admin-service | 8086 | Quản trị |
| bank-service | 8087 | Ngân hàng & chiết khấu |
| membership-service | 8088 | Quản lý thành viên |
| api-gateway | 8089 | API Gateway |

## Kiểm tra service đang chạy

Truy cập các URL sau để kiểm tra:

- Auth Service: http://localhost:8081
- Catalog Service: http://localhost:8082
- Shop Service: http://localhost:8083
- Gift Service: http://localhost:8084
- Payment Service: http://localhost:8085
- Admin Service: http://localhost:8086
- Bank Service: http://localhost:8087
- Membership Service: http://localhost:8088
- API Gateway: http://localhost:8089

## Troubleshooting

### Lỗi port đã được sử dụng
Kiểm tra và dừng process đang sử dụng port:
```bash
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

### Lỗi kết nối database
- Kiểm tra MySQL đang chạy
- Kiểm tra username/password trong application.properties (mặc định: root/123456)
- Đảm bảo database `database` đã được tạo

### Lỗi build Maven
```bash
mvn clean install -U
```

## Công nghệ sử dụng

- Spring Boot 3.5.7
- Spring Data JPA
- Spring Security
- JWT (JSON Web Token)
- MySQL
- Lombok
- Maven

## Tác giả

FBookShop Team
