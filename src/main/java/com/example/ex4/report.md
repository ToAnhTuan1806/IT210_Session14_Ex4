Phần 1: Phân tích

1. Phân tích bài toán
Input:
   productId
   quantity
   userId (người thêm vào giỏ)

Output:
    Khi checkout:
        Thành công → đơn hàng được xác nhận, trừ kho vĩnh viễn
        Không thanh toán trong 15 phút → tự động hoàn kho
    Khi lỗi:
        Không làm mất dữ liệu kho

* Giải pháp 1: Transaction + trạng thái Pending
Ý tưởng:
    Khi user checkout:
        Tạo Order với trạng thái PENDING
        Trừ stock ngay
    Sau 15 phút:
        Nếu chưa thanh toán → chuyển CANCELLED và hoàn kho

Ưu điểm:
    Dễ triển khai
    Logic rõ ràng

Nhược điểm:
    Phải có cơ chế xử lý timeout riêng
    Nếu không xử lý tốt → dễ quên hoàn kho

* Giải pháp 2: Scheduled Task (khuyến nghị)
Ý tưởng:
    Khi checkout:
        Tạo Order PENDING
        Trừ stock
        Lưu thêm expireTime
    Một job chạy mỗi phút:
        Quét các order hết hạn
        Hoàn kho + update trạng thái

Ưu điểm:
    Không cần giữ transaction lâu
    Phù hợp hệ thống lớn
    Dễ mở rộng

Nhược điểm:
    Cần thêm job xử lý nền


2. So sánh & lựa chọn
   Tiêu chí	            Giải pháp 1 (Transaction)	            Giải pháp 2 (Scheduled Task)
   Tốc độ	                Nhanh	                                Nhanh
   An toàn dữ liệu	        Trung bình	                            Cao
   Tài nguyên	            Tốn (giữ trạng thái lâu)	            Tối ưu
   Deadlock	                Có thể xảy ra	                        Hầu như không
   Bảo trì	                Dễ	                                    Trung bình

=> Kết luận: Giải pháp 2 (Scheduled Task) là lựa chọn tốt hơn cho hệ thống thực tế, đảm bảo an toàn dữ liệu và tối ưu tài nguyên


3. Thiết kế & triển khai
 Flow xử lý
   User checkout
   Begin transaction
   Kiểm tra stock
   Trừ stock
   Tạo Order:
       status = PENDING
       expireTime = now + 15 phút
   Commit