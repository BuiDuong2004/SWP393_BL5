# Room & Bed Management

Module dùng Servlet/JSP/JDBC và schema `dementia_care` hiện có; không cần thay đổi cấu trúc database.

## Sử dụng

1. Clean and Build rồi chạy dự án bằng JDK 11 trở lên và Tomcat 10.1.
2. Đăng nhập tài khoản ứng dụng có vai trò `MANAGER`, trạng thái `ACTIVE`. Manager được chuyển tới `/manager/facility` hoặc có thể mở mục **Quản lý phòng & giường** ở menu.
3. Màn tổng quan chỉ hiển thị thống kê và các thẻ phòng. Dùng nút **Thêm phòng** để mở popup; có thể tìm theo mã/tên phòng hoặc lọc trạng thái.
4. Bấm **Vào phòng** để mở màn chi tiết riêng (`?view=room&roomId=...`). Nút **Thêm giường** mở popup trong đúng phòng; mỗi thẻ giường có nút sửa và các thao tác theo trạng thái.
5. Bấm **Bố trí bệnh nhân** trên giường trống để mở popup đã chọn sẵn phòng/giường. Hoặc dùng nút bố trí ở màn tổng quan, chọn bệnh nhân, phòng và giường. Danh sách giường thay đổi theo phòng đã chọn.
6. Dùng **Chuyển giường** hoặc **Giải phóng** ngay trên giường có bệnh nhân. Popup hiển thị bệnh nhân và giường hiện tại để kiểm tra trước khi xác nhận.
7. Nút **Lịch sử phân công** hoặc **Lịch sử phòng** mở màn lịch sử riêng (`?view=history`), có tìm kiếm, lọc phòng và phân trang. Khi lưu, hệ thống quay lại màn đang làm việc; nếu gặp lỗi sẽ mở lại popup cùng dữ liệu đã nhập.

Tài khoản MySQL `root` là tài khoản kết nối database, khác tài khoản Manager đăng nhập ứng dụng. Các thao tác bố trí/chuyển/giải phóng yêu cầu Manager có bản ghi `staff` với `employment_status = 'WORKING'`, vì `patient_assignment.assigned_by` tham chiếu `staff.id`.

## Quy tắc dữ liệu

- Số giường không vượt sức chứa. Phòng có giường phải giữ loại `PATIENT_ROOM`.
- Chỉ phòng `ACTIVE` và giường `AVAILABLE` không có phân công đang hiệu lực mới nhận bệnh nhân `ADMITTED`.
- Giường có bệnh nhân không thể tự đổi trạng thái; phòng có bệnh nhân không thể đóng hoặc bảo trì.
- Mỗi lần chuyển đóng phân công cũ, giải phóng giường cũ, tạo phân công mới và chiếm giường mới trong cùng transaction. Giải phóng chỉ kết thúc phân công và trả trạng thái giường về trống, không tự thay đổi trạng thái nhập viện của bệnh nhân.
- Các thao tác khóa dòng phòng, giường và bệnh nhân; khóa nhiều phòng theo thứ tự ID. Unique keys hiện có trên phân công đang hiệu lực bảo vệ thêm tính duy nhất cho bệnh nhân và giường. Biểu mẫu cũ có phân công đã kết thúc sẽ bị từ chối.
- Không xóa phân công cũ hay ghi đè ghi chú gốc. Ghi chú phân công mới khi chuyển giường có mã giường nguồn.
- Theo schema hiện tại, `from_date` và `to_date` là `DATE`, lưu ngày theo múi giờ Việt Nam. Thứ tự nhiều lần chuyển cùng ngày dựa trên ID phân công; module không lưu giờ phút chuyển giường.

## Kiểm thử

Chạy từ PowerShell:

```powershell
.\test\run-facility-tests.ps1 -JdkHome 'C:\Program Files\Java\jdk-17'
```

Bộ kiểm thử tạo schema `swpbl5_facility_test_<UUID>` riêng, sao chép cấu trúc bảy bảng liên quan, thêm dữ liệu giả và xóa schema tạm khi hoàn tất. Tài khoản kết nối cần quyền tạo/xóa schema kiểm thử. Dữ liệu nghiệp vụ trong `dementia_care` không được sửa.

Các kiểm tra bao gồm giới hạn sức chứa, quyền/trạng thái người phân công, trạng thái nhập viện, phòng/giường không sẵn sàng, bố trí trùng, phòng/giường đang sử dụng, lịch sử và phân trang, rollback khi lỗi giữa quá trình chuyển, cùng các cuộc đua bố trí/chuyển/giải phóng và tạo giường đồng thời.
