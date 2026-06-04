# Ecommerce Data Generator

Tool sinh dữ liệu giả cho database ecommerce (MySQL).

## Yêu cầu

- Java 17+
- Maven
- MySQL đang chạy với database `ecommerce1` đã tạo sẵn

## Cách dùng

### 1. Cấu hình kết nối DB

Mở file `data-generator/src/main/java/com/ecommerce/data_generator/DBConnection.java` và thay:

```java
return DriverManager.getConnection(url, "YOUR_DB_USER", "YOUR_DB_PASSWORD");
```

thành thông tin DB của bạn, ví dụ:

```java
return DriverManager.getConnection(url, "root", "123456");
```

> Nếu tên database khác `ecommerce1`, đổi luôn trong phần `url` phía trên.

### 2. Chạy

Mở file `data-generator/src/main/java/com/ecommerce/data_generator/DataGenerator.java`, click chuột phải → **Run Java**.

Mặc định sẽ sinh: 500k users · 200k products · 5M orders · 12M order items (~5–15 phút).

> Muốn chạy thử nhanh để kiểm tra kết nối, sửa dòng `return new RunConfig(...)` ở cuối file thành số nhỏ trước.
