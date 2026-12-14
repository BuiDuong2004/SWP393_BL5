# DSCC Care Center

> Hệ thống quản lý chăm sóc người sa sút trí tuệ tại trung tâm.

Ứng dụng hỗ trợ quản lý tài khoản, bệnh nhân, chăm sóc y tế và sinh hoạt, ca trực, sự cố an toàn, cơ sở vật chất và thông tin dành cho gia đình.

## Mục lục

1. [Vai trò và phân quyền](#1-vai-trò-và-phân-quyền)
2. [Phân hệ nghiệp vụ](#2-phân-hệ-nghiệp-vụ)
3. [Luồng nghiệp vụ chính](#3-luồng-nghiệp-vụ-chính)
4. [Cấu trúc dự án](#4-cấu-trúc-dự-án)
5. [Quy chuẩn giao diện](#5-quy-chuẩn-giao-diện)
6. [Chạy dự án](#6-chạy-dự-án)
7. [Phân chia công việc](#7-phân-chia-công-việc)

## 1. Vai trò và phân quyền

| Vai trò | Trách nhiệm chính |
|---|---|
| `ADMIN` | Quản lý tài khoản, phê duyệt, khóa/mở khóa và phân quyền. |
| `MANAGER` | Điều hành trung tâm, tiếp nhận bệnh nhân, phân ca và quản lý cơ sở vật chất. |
| `DOCTOR` | Khám, quản lý bệnh án, kê đơn và lập kế hoạch chăm sóc. |
| `NURSE` | Thực hiện y lệnh, cấp phát thuốc, tiêm và theo dõi chỉ số sức khỏe. |
| `CAREGIVER` | Hỗ trợ sinh hoạt hằng ngày và tổ chức hoạt động nhận thức. |
| `FAMILY` | Theo dõi chăm sóc người thân và gửi yêu cầu hỗ trợ. |

**Nurse** phụ trách chăm sóc y tế; **Caregiver** phụ trách sinh hoạt hằng ngày. Đây là hai vai trò riêng trong phân quyền.

Hệ thống chỉ có một tài khoản `ADMIN`. Không thể cấp vai trò Admin cho tài khoản khác; tài khoản Admin hiện hữu không thể bị khóa, mở khóa hoặc đổi vai trò trong màn hình quản lý.

## 2. Phân hệ nghiệp vụ

| Mã | Phân hệ | Vai trò liên quan | Kết quả cần đạt |
|---|---|---|---|
| `BP01` | Tài khoản và truy cập | Admin, tất cả vai trò | Cấp tài khoản, phê duyệt, khóa/mở khóa và áp dụng RBAC. |
| `BP02` | Tiếp nhận bệnh nhân | Family, Manager, Doctor | Gửi yêu cầu, đánh giá và duyệt tiếp nhận theo sức chứa thực tế. |
| `BP03` | Hồ sơ y tế | Doctor, Nurse | Quản lý bệnh án, chẩn đoán, thuốc, y lệnh và kết quả thực hiện. |
| `BP04` | Kế hoạch chăm sóc cá nhân | Doctor, Manager, Nurse, Caregiver | Lập lịch chăm sóc theo thói quen, sở thích và nguy cơ của bệnh nhân. |
| `BP05` | Chăm sóc hằng ngày | Caregiver | Ghi nhận ăn uống, vệ sinh, đi lại và giấc ngủ. |
| `BP06` | Hoạt động nhận thức | Manager, Caregiver, Doctor | Tổ chức hoạt động và ghi nhận mức độ tham gia. |
| `BP07` | An toàn và sự cố | Caregiver, Nurse, Manager, Doctor, Family | Báo cáo, xử lý sự cố và thông báo cho gia đình. |
| `BP08` | Nhân sự và ca trực | Manager | Phân ca, giao việc theo tải công việc và năng lực nhân sự. |
| `BP09` | Cơ sở vật chất và sức chứa | Manager | Quản lý phòng, giường, thiết bị và sức chứa thực tế. |
| `BP10` | Cổng thông tin gia đình | Family, Manager, Doctor | Theo dõi nhật ký và gửi/theo dõi Care Request. |
| `BP11` | Báo cáo vận hành | Manager, Doctor | Theo dõi tình hình vận hành và dữ liệu liên quan. |

**Sức chứa thực tế** được tính theo giới hạn thấp hơn giữa số giường trống và năng lực nhân sự ca trực. Còn giường không đồng nghĩa có thể nhận thêm bệnh nhân nếu tải nhân sự đã đạt giới hạn.

### Các luồng đã được bổ sung trong project

- **Tiếp nhận bệnh nhân (`BP02`):** Family gửi hồ sơ/yêu cầu tiếp nhận tại `/care/admission-request`; Doctor xem hàng đợi và ghi đánh giá tại `/doctor/care-requests`; Manager theo dõi sức chứa, bố trí nhân sự/giường và chấp nhận hoặc từ chối tại `/manager/admission`. Hồ sơ bệnh nhân được xem tại `/manager/patients`.
- **Cổng gia đình (`BP10`):** Family theo dõi yêu cầu của mình tại `/care/care-requests`, gửi Care Request tại `/care/care-request`, và theo dõi thông tin người thân tại `/care/family-portal`. File y tế được phục vụ qua `/care/medical-file` với kiểm tra quyền sở hữu hồ sơ của Family.
- **Hồ sơ sức khỏe (`BP03`):** Doctor xem hồ sơ khám và biểu mẫu đánh giá tại `/doctor/patient-health`; tải file chuyên môn qua `/doctor/patient-health/file`.
- **Phòng, giường và sức chứa (`BP09`):** Manager quản lý phòng/giường, bố trí, chuyển hoặc giải phóng giường, tra cứu lịch sử phân công và lịch sử phòng tại `/manager/facility`. Quy tắc dữ liệu và cách sử dụng được mô tả trong [ROOM_BED_MANAGEMENT.md](SWPBL5/ROOM_BED_MANAGEMENT.md).
- Các route nghiệp vụ này kiểm tra session và role ở server; controller nghiệp vụ tiếp tục tự kiểm tra role trước khi đọc hoặc thay đổi dữ liệu.

## 3. Luồng nghiệp vụ chính

1. **Tiếp nhận (`BP02`, `BP09`):** Family gửi hồ sơ → Manager kiểm tra sức chứa → Doctor đánh giá → Manager duyệt, xếp phòng/giường và liên kết tài khoản Family.
2. **Lập kế hoạch (`BP04`):** Doctor lập kế hoạch theo hồ sơ và nguy cơ → Manager giao việc cho Nurse và Caregiver → nhân sự cập nhật kết quả → Doctor đánh giá, điều chỉnh.
3. **Chăm sóc và hoạt động (`BP05`, `BP06`):** Caregiver hỗ trợ theo lịch → ghi nhận sinh hoạt, tương tác và biểu hiện bất thường.
4. **Chăm sóc y tế (`BP03`):** Doctor cập nhật chẩn đoán, thuốc và y lệnh → Nurse thực hiện → ghi nhận chỉ số sức khỏe để theo dõi.
5. **Xử lý sự cố (`BP07`):** Caregiver/Nurse báo cáo → Manager điều phối và Doctor/Nurse can thiệp → thông báo Family → đóng sự cố.
6. **Yêu cầu từ gia đình (`BP10`):** Family theo dõi nhật ký hoặc gửi Care Request → Manager phân loại → Doctor tư vấn/cập nhật kế hoạch → phản hồi Family.

### Bảo mật tài khoản và kiểm soát truy cập

- Mật khẩu mới được băm bằng `PBKDF2-HMAC-SHA256`, salt ngẫu nhiên riêng cho từng tài khoản và 600.000 vòng lặp; ứng dụng lưu chuỗi hash vào cột `users.password` (không cần đổi kiểu cột `VARCHAR(255)`). Đây là băm một chiều, không phải mã hóa có thể giải ngược.
- Tài khoản cũ đang có mật khẩu dạng chữ thường vẫn đăng nhập được; sau lần đăng nhập thành công đầu tiên, mật khẩu đó được thay bằng hash. Nên yêu cầu người dùng đổi mật khẩu yếu như `123456`.
- Mật khẩu đăng ký/đặt lại tối thiểu 8 ký tự. Không hiển thị hoặc đưa hash vào session hay danh sách quản trị.
- Hồ sơ tại `/profile` cho phép sửa họ tên và số điện thoại. Email đăng nhập được giữ chỉ đọc cho tới khi có luồng xác minh đổi email.
- `RoleAccessFilter` kiểm tra session và role ở server cho các không gian `/admin/*`, `/manager/*`, `/doctor/*`, `/care/*`; `/admin/users` còn tự kiểm tra quyền tại controller. Các phân hệ ngoài admin chưa có servlet trong project sẽ được bảo vệ ngay khi được triển khai dưới đúng URL prefix.
- Dashboard admin truy vấn 10 tài khoản mỗi trang; bộ tìm kiếm/lọc trên giao diện hiện lọc trong trang đang mở.
- JSP dashboard admin đặt trong `WEB-INF`, không thể mở trực tiếp bằng URL; đăng nhập cũng đổi session ID để giảm nguy cơ session fixation, cookie session bật `HttpOnly`.

## 4. Cấu trúc dự án

Mở thư mục `SWPBL5` trong NetBeans; đây là thư mục chứa `build.xml` và `nbproject`.

```text
SWPBL5/
├── src/java/
│   ├── controller/   # Servlet điều hướng và xử lý yêu cầu
│   ├── dao/          # Truy vấn cơ sở dữ liệu
│   ├── service/      # Quy tắc nghiệp vụ
│   ├── model/        # Đối tượng dữ liệu
│   └── common/       # Kết nối và thành phần dùng chung
└── web/
    ├── views/        # JSP giao diện
    ├── assets/css/   # Design system dùng chung
    └── WEB-INF/lib/  # Thư viện JDBC và JSTL
```

Luồng xử lý thông thường: **JSP → Controller → Service → DAO → MySQL**.

## 5. Quy chuẩn giao diện

### Màu sắc và chữ

Giao diện dùng tông **xanh lá y tế – trắng**, nền xanh rất nhạt và chữ xám đậm để dễ đọc. Token màu chỉ khai báo tại `web/assets/css/dscc-theme.css`:

| Token | Ý nghĩa |
|---|---|
| `--bm-primary` | Xanh lá chính cho điều hướng, tiêu đề và nút chính. |
| `--bm-primary-dark` | Xanh đậm khi hover/focus. |
| `--bm-teal` | Màu nhấn phụ cho trạng thái chăm sóc. |
| `--bm-bg` | Nền xanh nhạt của trang. |
| `--bm-surface` | Nền trắng của card. |
| `--bm-border` | Viền nhẹ giữa các vùng nội dung. |

Dùng font **Be Vietnam Pro**. Màn hình nhân viên mặc định 14px; Family Portal dùng 16px.

### Thành phần và trạng thái

- Dùng class chung như `card-medical`, `card-medical-header`, `btn-bm-primary` và `btn-bm-teal`.
- Hoàn thành/an toàn: `badge bg-success-subtle text-success`.
- Đang thực hiện/chờ duyệt: `badge bg-warning-subtle text-warning-emphasis`.
- Khẩn cấp: `badge bg-danger`.
- Nurse: `badge bg-primary-subtle text-primary`; Caregiver: `badge bg-info-subtle text-info-emphasis`.
- Nút duyệt/mở bị vô hiệu hóa khi tài khoản đã `ACTIVE`; nút khóa bị vô hiệu hóa khi tài khoản đã `LOCKED`.

### Quy tắc JSP

- Trang chức năng phải include `/views/common/header.jsp`, sidebar theo vai trò và `/views/common/footer.jsp`.
- Không viết lại `<html>`, `<head>`, `<body>` hoặc nhúng CDN riêng trong JSP chức năng.
- Đặt nội dung nghiệp vụ trong `<main>`; dùng Bootstrap 5 và class design system, tránh CSS inline.
- Trang xác thực có thể ẩn sidebar; vẫn dùng header, footer và design system chung.

> Mẫu khung JSP:

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Tên chức năng" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="ma_menu" />
    </jsp:include>
    <main class="flex-grow-1 p-4 dscc-main">
        <!-- Nội dung chức năng -->
    </main>
</div>

<jsp:include page="/views/common/footer.jsp" />
```

## 6. Chạy dự án

1. Cài JDK 11, Apache Tomcat 10 và MySQL.
2. Tạo/import database `dementia_care`, sau đó chạy schema và dữ liệu seed tương ứng với database này.
3. Kiểm tra thông tin kết nối trong `src/java/common/DBContext.java`. Cấu hình hiện tại là MySQL `localhost:3306`, database `dementia_care`, user `root`; đổi URL, tài khoản và mật khẩu cho khớp máy cá nhân/schema đã tạo.
4. Trong NetBeans, mở thư mục `SWPBL5`, chọn Tomcat 10 làm server và chạy project.
5. Mở đường dẫn gốc ứng dụng do Tomcat hiển thị để vào trang chủ; chọn **Đăng nhập** hoặc **Đăng ký tài khoản** từ đó.

Tài khoản seed trong schema:

| Email đăng nhập | Password | Trạng thái | Ghi chú |
|---|---|---|---|
| `admin@dscc.vn` | `123456` | `ACTIVE` | Có thể đăng nhập để quản lý tài khoản. |
| `an.nguyen@gmail.com` | `123456` | `PENDING` | Không đăng nhập được cho đến khi Admin duyệt. |

Đăng nhập dùng email trong cột `email`. Để tương thích với schema hiện tại (cột `username` vẫn bắt buộc), ứng dụng tự điền email vào cột nội bộ này khi tạo tài khoản mới; người dùng không cần tạo tên đăng nhập riêng.

### Gửi mã đặt lại mật khẩu qua Gmail

Ứng dụng gửi mã qua Gmail SMTP TLS cổng 465. Tạo App Password cho một tài khoản Gmail chuyên gửi thư (Gmail cần bật xác minh hai bước), rồi khai báo hai biến môi trường trước khi khởi động Tomcat:

- `DSCC_SMTP_EMAIL`: địa chỉ Gmail gửi mã.
- `DSCC_SMTP_APP_PASSWORD`: App Password của Gmail, không phải mật khẩu đăng nhập Gmail.

Mã có 6 chữ số, hiệu lực 10 phút và giới hạn 5 lần nhập sai. Google OAuth chưa bật; khi tích hợp cần tạo OAuth Client ID/Secret và cấu hình callback cho ứng dụng. Email đang là định danh để liên kết tài khoản khi thêm bước đó.

## 7. Phân chia công việc

| Thành viên | Phạm vi chính |
|---|---|
| 1 – Core/Admin/Manager | `common/`, `BP01`, `BP08`, `BP09`, `BP11`. |
| 2 – Admission/Family | Admission controllers/views, `BP02`, `BP10`. |
| 3 – Doctor/Medical | Doctor controllers/views, `BP03`, `BP04`. |
| 4 – Nurse/Caregiver/Incident | Care controllers/views, `BP03`, `BP05`, `BP06`, `BP07`. |

Mỗi chức năng nên hoàn thiện theo lớp **model → DAO → service → controller → view** trong phạm vi được giao.
