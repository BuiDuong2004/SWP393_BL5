# Ảnh dùng chung cho giao diện

Đặt ảnh minh họa công khai của website trong thư mục này, ví dụ ảnh trang chủ, banner, hoạt động chăm sóc và không gian trung tâm. Tham chiếu từ JSP bằng đường dẫn có context path:

```jsp
<img src="${pageContext.request.contextPath}/assets/img/senior-care-garden.jpg" alt="Khu vườn chăm sóc">
```

Tên file nên viết thường, không dấu, dùng dấu gạch nối; tối ưu kích thước trước khi thêm để trang tải nhanh.

Ảnh đại diện và chứng chỉ do người dùng tải lên không đặt ở đây vì đây là thư mục web công khai. Chúng được lưu riêng tư ngoài webroot và chỉ tải qua controller kiểm tra quyền.
