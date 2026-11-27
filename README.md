# Lumina Books

Website bán sách trực tuyến — đồ án môn học, viết bằng Spring Boot.

## Chức năng

**Khách hàng**
- Đăng ký, đăng nhập bằng tài khoản hoặc Google, quên mật khẩu qua email
- Xem, tìm kiếm, lọc sách theo thể loại và giá
- Giỏ hàng (không cần đăng nhập), đặt hàng thanh toán khi nhận hàng (COD)
- Theo dõi và hủy đơn hàng, nhận thông báo khi đơn đổi trạng thái
- Chat trực tiếp với nhân viên hỗ trợ (realtime)

**Quản trị** (`/admin`)
- Dashboard doanh thu, đơn hàng theo tháng
- Quản lý sách (ảnh lưu trên Cloudinary), thể loại, đơn hàng
- Quản lý khách hàng, nhân viên *(chỉ ADMIN)*
- Trả lời chat của khách hàng

| Vai trò | Quyền |
|---|---|
| `USER` | Mua hàng, chat hỗ trợ |
| `STAFF` | Vào trang quản trị: sách, thể loại, đơn hàng, chat |
| `ADMIN` | Toàn quyền, thêm cả quản lý khách hàng và nhân viên |

## Công nghệ

Java 25 · Spring Boot 4 (Web MVC, Data JPA, Security, OAuth2 Client, Validation, Mail, WebSocket/STOMP) · SQL Server · Thymeleaf · Bootstrap 5 · Cloudinary · Lombok

## Cấu trúc thư mục

```
src/main/java/com/poly/lumina
├── config/        Cấu hình: Cloudinary, WebSocket, tạo dữ liệu ban đầu (DataInitializer)
├── controller/
│   ├── admin/     Trang quản trị
│   ├── auth/      Đăng ký, đăng nhập, quên mật khẩu
│   ├── client/    Trang khách hàng
│   └── ChatController   Chat (trang khách + trang admin + STOMP)
├── dto/           Dữ liệu trao đổi với giao diện
├── entity/        Bảng trong DB (JPA)
├── exception/     NotFoundException (→ trang 404), BusinessException (lỗi nghiệp vụ)
├── repository/    Truy vấn DB (Spring Data JPA)
├── security/      Spring Security: đăng nhập form, Google, phân quyền WebSocket
└── service/       Xử lý nghiệp vụ

src/main/resources
├── templates/     Giao diện Thymeleaf (layout/, fragment/, page/, error/)
└── static/assets/ CSS, JS
```

Luồng xử lý: **Controller** nhận request → gọi **Service** (nghiệp vụ, transaction) → **Repository** (DB). Controller không gọi thẳng repository.

## Cài đặt và chạy

1. Cài **JDK 25** và **SQL Server** (có thể chạy bằng Docker), tạo database tên `lumina`.
2. Sao chép file cấu hình rồi điền thông tin:
   ```bash
   cp .env.example .env
   ```
   | Biến | Ý nghĩa |
   |---|---|
   | `DB_*` | Kết nối SQL Server |
   | `CLOUDINARY_*` | Tài khoản Cloudinary để upload ảnh bìa |
   | `GOOGLE_CLIENT_ID/SECRET` | Đăng nhập Google (Google Cloud Console → OAuth client, redirect URI `http://localhost:8080/login/oauth2/code/google`) |
   | `MAIL_USERNAME/PASSWORD` | Gmail và **App Password** (Google Account → Security → App passwords) để gửi mail quên mật khẩu |
   | `REMEMBER_ME_KEY` | Chuỗi ngẫu nhiên bất kỳ |
   | `ADMIN_USERNAME/EMAIL/PASSWORD` | Tài khoản admin được tạo tự động ở lần chạy đầu (bỏ trống mật khẩu để không tạo) |
3. Chạy ứng dụng:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Mở http://localhost:8080. Bảng được tạo tự động (`ddl-auto=update`); các role `USER`, `STAFF`, `ADMIN` và tài khoản admin được tạo bởi `DataInitializer`.
