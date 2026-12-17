# 🏦 FinCore Banking — Full-Stack Digital Banking System

Hệ thống ngân hàng số mô phỏng kiến trúc Full-Stack thực tế, tập trung vào **tính toàn vẹn dữ liệu giao dịch tài chính**, **bảo mật JWT kết hợp Redis**, **xử lý bất đồng bộ**, **lập lịch tự động**, **kiểm thử đơn vị** và **đóng gói hoàn toàn bằng Docker**.

---

## 🛠️ Tech Stack

- **Backend:** Java 21, Spring Boot 4.x, Spring Security 6 (JWT), Spring Data JPA, Hibernate
- **Database & Cache:** PostgreSQL 16, Redis 7
- **Async & Scheduling:** `@Async` (`ThreadPoolTaskExecutor`), `@Scheduled`
- **Testing:** JUnit 5, Mockito
- **Frontend:** ReactJS (Vite), Axios, Nginx
- **DevOps:** Docker (Multi-stage Build), Docker Compose

---

## ✨ Tính năng nổi bật

1. **Giao dịch chuyển tiền an toàn & toàn vẹn dữ liệu**
   - Sử dụng **Pessimistic Locking** khi truy vấn tài khoản nguồn/đích để chống lỗi tranh chấp đồng thời (Race Condition / Double Spending).
   - Hỗ trợ **Idempotency Key** (`X-Idempotency-Key`) đảm bảo gửi trùng request không bị trừ tiền lần 2.
   - Đảm bảo tính nguyên tử với `@Transactional` khi trừ tiền, cộng tiền, tính phí và ghi sổ cái.
2. **Tối ưu hiệu năng & Bảo mật với Redis 7**
   - **Cache-Aside:** Cache thông tin tài khoản vào RAM, tự động xóa cache (`evictCache`) ngay khi số dư thay đổi.
   - **JWT Blacklist:** Thu hồi token ngay lập tức khi gọi `/api/v1/auth/logout` (token cũ bị chặn với `403 Forbidden`).
   - **Rate Limiting:** Chặn spam chuyển tiền vượt quá giới hạn trong 1 phút (`429 Too Many Requests`).
3. **Xử lý bất đồng bộ & Tác vụ định kỳ**
   - **`@Async`:** Tách luồng gửi biên lai giao dịch sang `notificationExecutor` để API phản hồi nhanh chóng (< 100ms).
   - **`@Scheduled`:** Tự động tính và cộng lãi hàng tháng cho các tài khoản tiết kiệm (`SAVINGS`).
4. **Kiểm thử tự động (Unit Testing)**
   - `TransferServiceTest` (JUnit 5 + Mockito) bao phủ các kịch bản: chuyển tiền thành công, trùng Idempotency Key, không đủ số dư, và tài khoản bị khóa.
5. **Đóng gói chuẩn DevOps**
   - Áp dụng **Multi-stage Build** cho cả Backend (Maven → JRE Alpine) và Frontend (Node 20 → Nginx Alpine) để tối ưu dung lượng image.

---

## 📂 Cấu trúc thư mục

```text
Fincore/
├── fincore-api/          # Backend Spring Boot + Dockerfile (Multi-stage)
├── fincore-web/          # Frontend ReactJS (Vite) + Dockerfile (Nginx)
├── docker-compose.yml    # Điều phối trọn bộ 4 container
└── README.md
```

---

## 🚀 Hướng dẫn chạy dự án

### Yêu cầu
- Đã cài đặt **Docker** và **Docker Compose**

### Khởi chạy toàn bộ hệ thống (1 câu lệnh)

Tại thư mục gốc `Fincore/`:

```bash
docker compose up -d --build
```

Kiểm tra trạng thái các container:

```bash
docker compose ps
```

Xem log của Backend:

```bash
docker compose logs -f fincore-api
```

### Địa chỉ truy cập

| Dịch vụ | Địa chỉ |
| :--- | :--- |
| **Frontend (ReactJS + Nginx)** | `http://localhost:5173` |
| **Backend API (Spring Boot)** | `http://localhost:8080/api/v1` |
| **PostgreSQL 16 (host port)** | `localhost:5435` |
| **Redis 7 (host port)** | `localhost:6380` |

### Tài khoản demo
- **Username:** `hoangnam`
- **Password:** `Password123`

---

## 🧪 Chạy Unit Test (Backend)

```bash
cd fincore-api
./mvnw test -Dtest=TransferServiceTest
```

---

## 🔗 Danh sách API chính

| Method | Endpoint | Mô tả |
| :--- | :--- | :--- |
| `POST` | `/api/v1/auth/login` | Đăng nhập & nhận JWT Access Token |
| `POST` | `/api/v1/auth/logout` | Đăng xuất & đưa JWT vào Redis Blacklist |
| `GET` | `/api/v1/accounts` | Lấy danh sách tài khoản |
| `GET` | `/api/v1/accounts/{accountNumber}` | Chi tiết tài khoản (có Redis Cache-Aside) |
| `GET` | `/api/v1/accounts/{accountNumber}/transactions?page=0&size=5` | Lịch sử giao dịch có phân trang |
| `POST` | `/api/v1/transfers` | Chuyển tiền (`X-Idempotency-Key`, có Rate Limit `429`) |

---

## 🧹 Dừng và dọn dẹp container

```bash
# Dừng các container (giữ nguyên dữ liệu PostgreSQL)
docker compose down

# Dừng và xóa toàn bộ volume dữ liệu
docker compose down -v
```