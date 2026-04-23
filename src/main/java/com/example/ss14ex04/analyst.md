PHẦN 1: Phân tích & Đề xuất
1. I/O
   🔹 Input
   userId
   productId
   quantity
   action: add_to_cart / checkout / payment / cancel
   🔹 Output
   Trường hợp	Kết quả
   Thêm giỏ thành công	"Đã giữ hàng 15 phút"
   Thanh toán thành công	"Đặt hàng thành công"
   Hết thời gian	"Đã hoàn kho"
   Hết hàng	"Hết hàng"
2. Giải pháp 1: Transaction + trạng thái PENDING
    Ý tưởng
   Khi checkout:
   Trừ kho ngay
   Tạo order = PENDING
   Lưu expireTime = now + 15 phút
   Khi thanh toán:
   Update → SUCCESS
   Khi hết hạn:
   Update → CANCELLED
   Hoàn kho
   Vấn đề
   Nếu giữ transaction 15 phút →  deadlock
   Phải tách transaction ngắn
3. Giải pháp 2: Scheduled Task (khuyến nghị)
    Ý tưởng
   Checkout:
   Trừ kho
   Tạo order PENDING
   Lưu expireTime
   Background job chạy mỗi 1 phút:
   Tìm order hết hạn
   Hoàn kho
   Update CANCELLED
   Ưu điểm
   Không giữ transaction lâu
   Scale tốt
   Tránh deadlock
    PHẦN 2: So sánh
   Tiêu chí	Giải pháp 1	Giải pháp 2
   Tốc độ	Trung bình	Nhanh
   An toàn dữ liệu	OK	Rất tốt
   Deadlock	Dễ xảy ra	Không
   Memory	Tốn	Tối ưu
   Bảo trì	Khó	Dễ
    Chốt chọn

Giải pháp 2 (Scheduled Task)
→ Phù hợp hệ thống lớn (Shopee, Lazada dùng kiểu này)

PHẦN 3: Thiết kế & Code
1. Flow đơn giản
   Checkout:
   BEGIN
   check stock
   trừ kho
   tạo order (PENDING + expireTime)
   COMMIT

Scheduler:
tìm order hết hạn
hoàn kho
update CANCELLED