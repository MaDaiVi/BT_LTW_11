# IOTSTAR SHOP – Website bán linh kiện điện tử và thiết bị IoT

### 1. Chức năng đã thêm ứng với bài tập 11
- Ở giao diện người dùng có một cái pop-up ở dưới bên phải. Người dùng có thể click vào và bắt đầu nhắn tin trò chuyện với admin
  <img width="1911" height="897" alt="image" src="https://github.com/user-attachments/assets/d3c90b06-fdd6-4373-8fe6-ae0dd6650392" />

- Còn ở phía admin thì có thểm một option ở trên thanh header là "Quản lý chat". Ở đây admin có thể thực hiện xem và nhắn tin với nhiều User được gửi về.
<img width="1917" height="912" alt="image" src="https://github.com/user-attachments/assets/55d87647-3cb1-4f84-866f-ac96b33eb7c7" />
<img width="1917" height="917" alt="image" src="https://github.com/user-attachments/assets/20f87a3d-a09d-47b9-b621-2b3bcf39d772" />

tài khoản kiểm thử là:
User: user01 và 123456
User: mdviz và 123456
Admin: user1 và 123456789

### Lưu ý khi test: nên bật một tab ẩn danh để đăng nhập vào tài khoản còn lại để test chức năng cho cả hai bên cùng một lúc 

### 2. Cụ thể chức năng Live Chat hỗ trợ khách hàng cho 2 vai trò như sau:
Đây là chức năng được triển khai nhằm giúp khách hàng liên hệ trực tiếp với Admin ngay trên website.

**Phía khách hàng:**
- Hiển thị khung chat tại góc dưới bên phải website.
- Tự động tạo cuộc hội thoại hoặc lấy lại cuộc hội thoại hiện có.
- Gửi và nhận tin nhắn theo thời gian thực.
- Xem lại lịch sử tin nhắn.

**Phía Admin:**
- Truy cập trang quản lý tại `/admin/chat`.
- Xem danh sách các cuộc hội thoại.
- Chọn cuộc hội thoại để xem nội dung trao đổi.
- Tiếp nhận cuộc hội thoại.
- Phản hồi tin nhắn trực tiếp cho khách hàng.

**Cơ chế hoạt động:**
- WebSocket kết hợp STOMP được sử dụng để truyền tin nhắn hai chiều.
- Tin nhắn được lưu vào SQL Server trước khi gửi đến người nhận.
- Mỗi cuộc hội thoại được liên kết với khách hàng và Admin phụ trách.
- Hệ thống sử dụng thông tin người dùng đã đăng nhập để xác định người gửi.

## 3. Kiến trúc chức năng Chat

### 3.1. Các bảng dữ liệu

**Bảng `conversations`**

Lưu thông tin các cuộc hội thoại.

| Trường | Ý nghĩa |
|---|---|
| id | Mã cuộc hội thoại |
| customer_id | Khách hàng tham gia |
| admin_id | Admin phụ trách |
| status | Trạng thái cuộc hội thoại |
| created_at | Thời gian tạo |
| updated_at | Thời gian cập nhật |

**Bảng `chat_messages`**

Lưu nội dung tin nhắn.

| Trường | Ý nghĩa |
|---|---|
| id | Mã tin nhắn |
| conversation_id | Cuộc hội thoại tương ứng |
| sender_id | Người gửi |
| content | Nội dung tin nhắn |
| created_at | Thời gian gửi |
| is_read | Trạng thái đã đọc |

### 3.2. Luồng hoạt động

1. Khách hàng đăng nhập vào website.
2. Khách hàng mở khung Live Chat.
3. Hệ thống tạo hoặc lấy cuộc hội thoại của khách hàng.
4. Khách hàng gửi tin nhắn đến Backend thông qua STOMP.
5. Backend xác định người gửi từ phiên đăng nhập.
6. Tin nhắn được lưu vào SQL Server.
7. Backend gửi tin nhắn đến các thành viên trong cuộc hội thoại.
8. Admin nhận được tin nhắn và có thể phản hồi ngay lập tức.
9. Nội dung trao đổi được lưu lại để xem sau.

## 4. Hướng dẫn cài đặt và chạy dự án

### 4.1. Yêu cầu môi trường

- JDK tương thích với cấu hình Java của project.
- Maven.
- SQL Server.
- IDE hỗ trợ Java như Spring Tool Suite hoặc IntelliJ IDEA.

### 4.2. Clone repository

```bash
git clone https://github.com/MaDaiVi/BT_LTW_11.git
cd BT_LTW_11
```

### 4.3. Cấu hình cơ sở dữ liệu
Tạo database trên SQL Server, sau đó cấu hình thông tin kết nối trong file `.env` tại thư mục gốc của project.

Ví dụ:

```properties
SERVER_PORT=8088

DB_URL=jdbc:sqlserver://localhost:1433;databaseName=webst4;encrypt=true;trustServerCertificate=true
DB_USERNAME=your_username
DB_PASSWORD=your_password

JWT_SECRET=your_base64_encoded_secret

MAIL_HOST=localhost
MAIL_PORT=25
MAIL_USERNAME=
MAIL_PASSWORD=

CLOUDINARY_CLOUD_NAME=
CLOUDINARY_API_KEY=
CLOUDINARY_API_SECRET=
```

Lưu ý:
- file .env chứa thông tin môi trường thực tế.
- Thay các giá trị mẫu bằng thông tin môi trường thực tế.
- `JWT_SECRET` phải là chuỗi Base64 giải mã được tối thiểu 32 bytes.

### 4.4. Build và chạy ứng dụng

Sử dụng Maven:

```bash
mvn clean install
```

Sau khi build thành công:

```bash
mvn spring-boot:run
```

Hoặc chạy trực tiếp class chính của Spring Boot trong IDE.

### 4.5. Truy cập website

| Khu vực | URL |
|---|---|
| Trang chủ | http://localhost:8088/ |
| Đăng nhập | http://localhost:8088/login |
| Quản lý chat Admin | http://localhost:8088/admin/chat |

Khách hàng cần đăng nhập để sử dụng khung chat. Admin cần đăng nhập bằng tài khoản có quyền `ADMIN`.

## 5. Quy trình kiểm thử chức năng Live Chat

### 5.1. Chuẩn bị

Để kiểm thử hoạt động đồng thời của Customer và Admin, sử dụng hai phiên trình duyệt độc lập:

- Phiên 1: Trình duyệt thông thường, đăng nhập bằng tài khoản Admin.
- Phiên 2: Tab ẩn danh, đăng nhập bằng tài khoản Customer.

Cách này giúp hai tài khoản hoạt động với hai phiên đăng nhập riêng biệt.

### 5.2. Kiểm thử tạo cuộc hội thoại

1. Đăng nhập bằng tài khoản Customer.
2. Truy cập trang chủ.
3. Mở khung Live Chat.
4. Gửi một tin nhắn bất kỳ.
5. Kiểm tra dữ liệu trong bảng `conversations` và `chat_messages`.

**Kết quả mong đợi:**
- Hệ thống tạo cuộc hội thoại cho khách hàng.
- Tin nhắn được lưu vào database.
- Tin nhắn có thông tin người gửi và thời gian gửi chính xác.

### 5.3. Kiểm thử Admin nhận tin nhắn

1. Đăng nhập bằng tài khoản Admin ở phiên trình duyệt còn lại.
2. Truy cập `/admin/chat`.
3. Kiểm tra danh sách cuộc hội thoại.
4. Chọn cuộc hội thoại của khách hàng vừa gửi tin nhắn.

**Kết quả mong đợi:**
- Cuộc hội thoại xuất hiện trong danh sách.
- Admin xem được nội dung tin nhắn của khách hàng.

### 5.4. Kiểm thử phản hồi hai chiều

1. Admin nhập nội dung phản hồi.
2. Nhấn nút gửi.
3. Kiểm tra phía Customer.
4. Customer tiếp tục gửi tin nhắn để kiểm tra chiều ngược lại.

**Kết quả mong đợi:**
- Customer nhận được phản hồi từ Admin.
- Admin nhận được tin nhắn mới từ Customer.
- Tin nhắn được cập nhật theo thời gian thực, không cần tải lại trang.

### 5.5. Kiểm thử lịch sử tin nhắn

1. Gửi một số tin nhắn giữa hai tài khoản.
2. Tải lại trang chat.
3. Mở lại cuộc hội thoại.

**Kết quả mong đợi:**
- Nội dung tin nhắn cũ được tải lại từ database.
- Tin nhắn không bị mất khi tải lại trang.

### 5.6. Kiểm thử phân quyền

1. Đăng nhập bằng tài khoản Customer.
2. Thử truy cập `/admin/chat`.
3. Đăng nhập bằng Admin và truy cập lại.

**Kết quả mong đợi:**
- Customer không được phép truy cập trang quản lý chat.
- Admin có quyền truy cập và sử dụng chức năng quản lý chat.

## 6. Kết quả kiểm thử

Chức năng Live Chat đã được kiểm thử thực tế bằng hai phiên trình duyệt độc lập, một phiên sử dụng tài khoản Admin và một phiên sử dụng tài khoản Customer.

Các luồng chính đã hoạt động:

- Tạo cuộc hội thoại.
- Lưu tin nhắn vào SQL Server.
- Admin nhận tin nhắn từ Customer.
- Admin phản hồi Customer.
- Hai bên trao đổi tin nhắn theo thời gian thực.
- Tải lại và xem lịch sử trao đổi.

**Kết luận:** Chức năng Live Chat hỗ trợ khách hàng đã hoạt động đúng theo các luồng kiểm thử chính trong môi trường phát triển local.

## 8. Repository

GitHub: https://github.com/MaDaiVi/BT_LTW_11.git
