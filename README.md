Hướng dẫn các chức năng trên Menu
Menu 1: Quản lý Sách
Thêm sách mới: Nhập mã sách (không trùng), tên sách, tác giả, số lượng tồn kho (>= 0).
Sửa thông tin sách: Nhập mã sách cần sửa; nhấn Enter để trống ở trường nào muốn giữ nguyên giá trị cũ.
Xóa sách: Nhập mã sách cần xóa. Nếu sách đang có người mượn chưa trả, hệ thống sẽ báo lỗi và chặn xóa.
Hiển thị tất cả sách: In toàn bộ sách trong thư viện theo thứ tự tăng dần mã sách (duyệt in-order trên cây AVL).
Menu 2: Tìm kiếm Sách
Tìm sách theo mã: Nhập chính xác mã sách (ví dụ BK011), tra cứu trên cây AVL trong O(log n) và hiển thị kèm thời gian tìm (nanoseconds).
Tìm sách theo chuỗi bắt đầu của tên: Nhập tiền tố tên sách (không phân biệt hoa/thường, ví dụ lập trình), tìm nhanh bằng cây Trie.
Menu 3: Mượn / Trả Sách
Mượn sách: Nhập mã sách, tên người mượn và số ngày mượn (để trống mặc định 14 ngày). Hệ thống tự giảm tồn kho đi 1, tăng lượt mượn lên 1 và cấp mã phiếu (dạng R0001). Nếu sách hết tồn kho sẽ báo lỗi.
Trả sách: Nhập mã phiếu mượn (ví dụ PM0001 hoặc R0001). Hệ thống đánh dấu đã trả và cộng lại 1 vào tồn kho.
Liệt kê sách đang được mượn: Hiển thị tất cả phiếu chưa trả, sắp xếp theo hạn trả.
Liệt kê sách quá hạn: Hiển thị các phiếu chưa trả có hạn trả trước ngày hiện tại.
Menu 4: Thống kê & Benchmark
Top 10 sách được mượn nhiều nhất: Dùng MinHeap kích thước 10 lọc và in 10 đầu sách có lượt mượn cao nhất theo thứ tự giảm dần.
Benchmark 100.000 sách: Tự động sinh 100.000 sách giả trong bộ nhớ (không ảnh hưởng dữ liệu thật trong data/), chạy 1.000 lượt tìm theo mã ngẫu nhiên để so sánh tốc độ giữa cây AVL O(log n) và tìm tuần tự O(n).
Menu 0: Lưu dữ liệu & Thoát
Lưu lại toàn bộ data/books.txt và data/borrows.txt rồi kết thúc chương trình.
