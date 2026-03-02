# Lucky-Spin - Hệ thống vòng quay may mắn

Hệ thống vòng quay trúng thưởng với xác suất động, bảng xếp hạng realtime
# Tính Năng Chính

### Core Features

- **Vòng quay xác suất động**: Hệ thống trọng số tự động điều chỉnh (tổng = 100%)
- **Dual spin system**: Free spins (5/ngày) + Paid spins (mua thêm)
- **Cấp độ giải thưởng**: Đặc Biệt → Nhất → Nhì → Ba → Khuyến Khích → Khác
- **Quản lý tồn kho**: Giảm quantity tự động, giải thưởng hết hàng tự động bỏ qua

### Dashboard & Ranking

- **Dashboard Winners**: Top 20 người trúng giải gần nhất (cache Redis 10 phút)
- **Leaderboard**: Bảng xếp hạng theo tổng số lượt quay (Redis Sorted Set)
- **Realtime updates**: Tự động cập nhật khi có winner mới

### Realtime Notifications

- **WebSocket popup**: Thông báo "User X vừa trúng Giải Y" broadcast tới tất cả client đang online
- **STOMP over SockJS**: Hỗ trợ fallback khi WebSocket bị block

### Security & Concurrency

- **JWT Authentication**: Access token + refresh token
- **Role-based Access Control**: USER / ADMIN
- **Pessimistic Locking**: Tránh race condition khi quay đồng thời nhiều device
- **Password encryption**: BCrypt hashing

## Tech Stack
### Backend: Java Spring Boot, Spring Security
### Database & Caching: MySQL, Redis

## Cài đặt:
git clone https://github.com/mavryk256/Lucky-Spin.git

