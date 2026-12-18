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
- **Kế hoạch chăm sóc (`BP04`):** Doctor xem phòng có bệnh nhân đang được mình phân công, chọn bệnh nhân nội trú trong phòng và lưu kế hoạch dạng mô tả tại `/doctor/care-plans`. Mỗi kế hoạch gắn với bác sĩ, bệnh nhân và thời điểm tạo; quyền phụ trách được xác thực lại ở server khi ghi.
- **Phòng, giường và sức chứa (`BP09`):** Manager quản lý phòng/giường, bố trí, chuyển hoặc giải phóng giường, tra cứu lịch sử phân công và lịch sử phòng tại `/manager/facility`. Quy tắc dữ liệu và cách sử dụng được mô tả trong [ROOM_BED_MANAGEMENT.md](SWPBL5/ROOM_BED_MANAGEMENT.md).
- Các route nghiệp vụ này kiểm tra session và role ở server; controller nghiệp vụ tiếp tục tự kiểm tra role trước khi đọc hoặc thay đổi dữ liệu.

### Màn hình và use case đã có trong mã nguồn

| Vai trò | Màn hình/route | Use case chính |
|---|---|---|
| Khách và mọi role | `/`, `/about`, `/news`, `/login`, `/forgot-password`, `/reset-password` | Xem trang chủ, giới thiệu và tin đã duyệt; đăng nhập/đăng xuất; gửi OTP và tự đặt lại mật khẩu. |
| Người dùng đã đăng nhập | `/home` | Mở không gian làm việc sau đăng nhập. Trang tiếp thị công khai nằm tại `/`. |
| Khách | `/register`, `/staff-application` | Tự đăng ký tài khoản Family; hoặc gửi hồ sơ ứng tuyển Doctor/Nurse/Caregiver với ảnh và chứng chỉ để Admin xét duyệt. |
| Mọi role đã đăng nhập | `/profile` | Sửa họ tên/số điện thoại, cập nhật ảnh đại diện; mở popup đổi mật khẩu; nhân viên chuyên môn xem ảnh/chứng chỉ đã nộp. |
| Admin | `/admin/users`, `/admin/users/add` | Xem tài khoản theo trang, tìm/lọc trong trang hiện tại, duyệt/khóa và đổi role; tạo tài khoản nhân sự kèm giấy tờ. Mật khẩu ngẫu nhiên hiện một lần trong popup. |
| Manager | `/manager/dashboard` | Xem tài khoản, sức chứa phòng/giường, hồ sơ nhân viên kèm ảnh đại diện và bằng cấp/chứng chỉ; lọc báo cáo theo tháng về nhiệm vụ chăm sóc, kết quả, tải công việc và ghi nhận sức khỏe; xem xu hướng sáu tháng. Thuốc chưa có bảng dữ liệu trong schema hiện tại. |
| Y tá, điều dưỡng | `/staff/news` | Tạo bài chia sẻ, xem mọi trạng thái, đọc lý do từ chối và sửa/gửi lại bài bị từ chối. Có lối tắt **Đăng tin** trên header. |
| Manager | `/manager/news` | Xem tất cả bài, tìm kiếm, lọc theo trạng thái, phân trang; duyệt để xuất bản hoặc từ chối kèm lý do. |
| Family | `/care/family-portal` | Theo dõi thông tin và hoạt động của người thân. |
| Family | `/care/admission-request`, `/care/check-exam-file` | Gửi yêu cầu tiếp nhận/khám, thông tin bệnh nhân và hồ sơ DOCX; kiểm tra tệp trước khi gửi. |
| Family | `/care/care-request`, `/care/care-requests` | Gửi câu hỏi/yêu cầu chăm sóc, theo dõi, chỉnh sửa hoặc hủy yêu cầu còn mở. |
| Family | `/care/medical-file` | Tải hồ sơ y tế của bệnh nhân trong phạm vi tài khoản được liên kết. |
| Manager | `/manager/care-requests` | Nhận, phân loại, giao Doctor/nhân viên xử lý, phản hồi hoặc từ chối yêu cầu Family. |
| Doctor | `/doctor/care-requests` | Đánh giá chuyên môn hồ sơ tiếp nhận/yêu cầu và gửi tư vấn. |
| Manager | `/manager/admission`, `/manager/patients` | Xem sức chứa, đánh giá Doctor, duyệt/từ chối tiếp nhận, gán giường/nhân sự và xem hồ sơ bệnh nhân. |
| Doctor | `/doctor/patients`, `/doctor/patient-health`, `/doctor/patient-health/file` | Chọn hồ sơ tiếp nhận được giao, xem dữ liệu sức khỏe đã trích từ DOCX và tải lại tệp gốc. |
| Doctor | `/doctor/care-plans` | Xem phòng/bệnh nhân được phân công phụ trách, xem lịch sử và tạo kế hoạch chăm sóc bằng mô tả. |
| Manager | `/manager/facility` | Quản lý phòng/giường, lọc/tìm kiếm, bố trí bệnh nhân, chuyển hoặc giải phóng giường và xem lịch sử. Chi tiết ở [ROOM_BED_MANAGEMENT.md](SWPBL5/ROOM_BED_MANAGEMENT.md). |

Các URL trên được đối chiếu với `@WebServlet` trong mã nguồn. `RoleAccessFilter` còn liệt kê một số URL dành cho module tương lai; route chỉ có trong filter nhưng chưa có Servlet/JSP tương ứng chưa được tính là màn hình đã triển khai.

### Luồng use case chính

**Tiếp nhận bệnh nhân:**

```mermaid
flowchart LR
    F[Family gửi yêu cầu] --> M[Manager nhận và phân loại]
    M --> D[Doctor ghi đánh giá]
    D --> A{Manager quyết định}
    A -->|Chấp nhận| C[Kiểm tra sức chứa, giường và nhân sự]
    C --> P[Tạo hồ sơ bệnh nhân và liên kết Family]
    P --> N[Ghi phân công và thông báo]
    A -->|Từ chối / khám ngoại trú| R[Cập nhật trạng thái và phản hồi]
    N --> F
    R --> F
```

**Quản lý giường:** Manager chỉ bố trí bệnh nhân `ADMITTED` vào phòng `ACTIVE` và giường `AVAILABLE`. Chuyển giường đóng phân công cũ, mở phân công mới và cập nhật hai giường trong cùng transaction; giải phóng kết thúc phân công nhưng không tự đổi trạng thái nhập viện. Chi tiết quy tắc khóa và lịch sử nằm trong `ROOM_BED_MANAGEMENT.md`.

**Gửi yêu cầu chăm sóc:** Family tạo Care Request → Manager nhận và giao Doctor/nhân viên → cập nhật trạng thái `RECEIVED`, `ASSESSING`, `IN_PROGRESS`, `RESOLVED` hoặc `CLOSED` → thông báo/phản hồi để Family theo dõi. Yêu cầu tiếp nhận có các trạng thái kết thúc riêng như `ACCEPTED` và `REJECTED`.

**Hồ sơ sức khỏe khi xin tiếp nhận:** Family điền yêu cầu và có thể tải biểu mẫu khám DOCX → trình duyệt gọi `/care/check-exam-file` để kiểm tra sơ bộ → server kiểm tra định dạng/kích thước và đọc các trường trong biểu mẫu → khi gửi yêu cầu, tệp được lưu riêng ngoài webroot, dữ liệu biểu mẫu được ghi vào `health_exam_form` → Doctor mở `/doctor/patients`, chọn hồ sơ được giao, xem dữ liệu và tải tệp gốc. Không có migration mới cho luồng này; nó dùng các bảng nghiệp vụ đã có.

**Quên mật khẩu:** Người dùng nhập email → ứng dụng giới hạn gửi lại 60 giây → tạo OTP 6 số và chỉ lưu hash trong session → gửi Gmail SMTP → OTP hết hạn sau 10 phút, tối đa 5 lần nhập sai → xác nhận mật khẩu mới → ghi hash mật khẩu bằng PBKDF2. Nếu Gmail/SMTP hoặc MySQL lỗi, màn hình hiển thị lỗi cấu hình/kết nối tương ứng.

**Hồ sơ nhân sự:** Ứng viên chuyên môn nộp hồ sơ riêng → tài khoản ở `PENDING` → Admin xem ảnh/chứng chỉ và duyệt. Admin cũng có thể tạo nhân sự trực tiếp; tài khoản kích hoạt ngay và popup hiển thị email/mật khẩu tạm một lần. Mọi role có thể cập nhật avatar và tự đổi mật khẩu trong `/profile`.

**Tin tức từ nhân viên:** Y tá/Điều dưỡng gửi tiêu đề, tóm tắt, nội dung và một ảnh JPG/PNG/WEBP → bài ở `PENDING`, ảnh nằm ngoài webroot → Manager tìm/lọc hàng đợi, duyệt hoặc từ chối kèm ghi chú → chỉ bài `PUBLISHED` mới xuất hiện ở `/news` và trang chủ. Người đăng xem mọi bài/trạng thái của mình; bài `REJECTED` có lý do và có thể chỉnh sửa/gửi lại để trở về `PENDING`. Ảnh bài chưa xuất bản chỉ tác giả và Manager truy cập được.

### Thay đổi cơ sở dữ liệu

| Thay đổi | Cách áp dụng | Ghi chú |
|---|---|---|
| Thêm bảng `user_documents` | Chạy một lần `SWPBL5/sql/20261214_user_documents.sql` trên database `dementia_care`. | Lưu metadata avatar/chứng chỉ: `user_id`, loại tài liệu, khóa lưu file, tên gốc, MIME, kích thước, thời điểm tạo. Có foreign key tới `users(user_id)` và xóa metadata theo tài khoản. |
| Mật khẩu | Không thêm cột hay đổi kiểu cột. | Hash PBKDF2 nằm trong `users.password` hiện có; username nội bộ nhận email theo schema hiện tại. Không có cột theo dõi đổi mật khẩu lần đầu. |
| Ảnh đại diện, hồ sơ/chứng chỉ, ảnh Tin tức và hồ sơ bệnh án | Không lưu nội dung file trong MySQL. | File nằm trong thư mục riêng được Google Drive for desktop đồng bộ; DB chỉ lưu khóa/metadata hoặc mã hồ sơ dùng để suy ra khóa. Backend kiểm tra quyền rồi mới trả file. |
| Admission, Family, hồ sơ sức khỏe, Room/Bed | Không có migration mới kèm các module này trong nhánh. | Code dùng schema `dementia_care` hiện có như `family_request`, `patient`, `patient_family`, `health_exam_form`, `room`, `bed`, `patient_assignment`, `staff`, `notification` và view `v_admission_capacity`. Biểu mẫu khám được bóc tách vào `health_exam_form`; file DOCX nằm trong thư mục Google Drive đang đồng bộ. Module Room/Bed không đổi cấu trúc DB. |
| Dashboard Manager | Không thay đổi schema. | Thống kê tài khoản và sức chứa từ `users`, `roles`, `room`, `bed`, `patient_assignment`; báo cáo tháng về nhiệm vụ chăm sóc, tải công việc và ghi nhận sức khỏe từ `care_task`/`health_record`, kèm xu hướng sáu tháng. Schema hiện tại không có bảng thuốc/y lệnh thuốc nên báo cáo nêu rõ mục này chưa có dữ liệu. |
| Tin tức | Chạy một lần `SWPBL5/sql/20261215_news_posts.sql` trên `dementia_care`. | `news_posts` lưu bài, trạng thái duyệt, người duyệt, ghi chú và khóa ảnh. Ảnh nằm trong thư mục Google Drive đang đồng bộ; endpoint chỉ trả ảnh khi bài được xuất bản hoặc người xem có quyền xem bản nháp. |
| Kế hoạch chăm sóc | Chạy một lần `SWPBL5/sql/20261218_care_plans.sql` trên `dementia_care`. | `care_plan` lưu `patient_id`, `doctor_staff_id`, mô tả và thời điểm tạo. Doctor chỉ xem/tạo kế hoạch với bệnh nhân có phân công `DOCTOR` còn hiệu lực. |

Repository hiện không chứa bản dump/schema khởi tạo đầy đủ cho toàn bộ database. Vì vậy, migration `user_documents` chỉ bổ sung bảng này; không thay thế schema nghiệp vụ đã có trong MySQL.

## 3. Luồng nghiệp vụ chính

1. **Tiếp nhận (`BP02`, `BP09`):** Family gửi hồ sơ → Manager kiểm tra sức chứa → Doctor đánh giá → Manager duyệt, xếp phòng/giường và liên kết tài khoản Family.
2. **Lập kế hoạch (`BP04`):** Doctor mở danh sách phòng có bệnh nhân đang được phân công → xem hồ sơ và nguy cơ của bệnh nhân → lưu kế hoạch chăm sóc dạng mô tả → kế hoạch được lưu kèm Doctor và bệnh nhân để tra cứu lại.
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

### Đăng ký Family, hồ sơ ứng tuyển và tài khoản nhân sự

- `/register` chỉ tạo tài khoản `FAMILY`; controller luôn gán `role_id = 6`, không tin role gửi từ trình duyệt.
- Ứng viên `DOCTOR`, `NURSE` hoặc `CAREGIVER` dùng đường dẫn riêng `/staff-application`. Form hiện trong popup riêng, yêu cầu thông tin cơ bản, mật khẩu, ảnh đại diện và ít nhất một chứng chỉ/bằng cấp. Hồ sơ tạo tài khoản `PENDING` để Admin xét duyệt. Không có đăng ký công khai cho `MANAGER` hoặc `ADMIN`.
- Admin dùng **Thêm nhân sự** trong `/admin/users/add` để tạo tài khoản `MANAGER`, `DOCTOR`, `NURSE` hoặc `CAREGIVER`, kèm ảnh và chứng chỉ. Mật khẩu không nhập trên form: hệ thống sinh ngẫu nhiên và chỉ hiện một lần cùng email trong popup. Nhân viên có thể dùng ngay hoặc tự đổi trong trang hồ sơ.
- Mọi role có thể cập nhật ảnh đại diện tại `/profile`; Doctor, Nurse và Caregiver cũng xem được chứng chỉ của chính mình. Admin xem hồ sơ trong dashboard. Trang hồ sơ cho phép mọi role tự mở popup để đổi mật khẩu khi muốn.
- Trước khi chạy các form hồ sơ, chạy migration `sql/20261214_user_documents.sql` trong database `dementia_care`. Bảng này chỉ lưu metadata và `storage_key`, không lưu nội dung ảnh/chứng chỉ.
- File tải lên được lưu trong thư mục Google Drive for desktop đang đồng bộ, không nằm trong DB hoặc webroot. Chỉ chia sẻ thư mục với tài khoản cần thiết; backend vẫn kiểm tra quyền trước khi trả hồ sơ. Ảnh giới hạn 3 MB; mỗi chứng chỉ PDF/JPG/PNG giới hạn 10 MB, tối đa 3 chứng chỉ.
- Ảnh minh họa cố định của giao diện vẫn được đóng gói tại `web/assets/img/`; file do người dùng tải lên được lưu trong thư mục Google Drive riêng.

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
2. Tạo/import database `dementia_care`, sau đó chạy schema và dữ liệu seed tương ứng; chạy các migration `SWPBL5/sql/20261214_user_documents.sql`, `SWPBL5/sql/20261215_news_posts.sql` và `SWPBL5/sql/20261218_care_plans.sql`.
3. Kiểm tra thông tin kết nối trong `src/java/common/DBContext.java`. Cấu hình hiện tại là MySQL `localhost:3306`, database `dementia_care`, user `root`; đổi URL, tài khoản và mật khẩu cho khớp máy cá nhân/schema đã tạo.
4. Cài Google Drive for desktop, đăng nhập đúng tài khoản Google cần dùng và bật đồng bộ một thư mục riêng, ví dụ `My Drive/DSCC Uploads`.
5. Khai báo biến môi trường Windows `DSCC_GOOGLE_DRIVE_DIR` trỏ tới đường dẫn thư mục đó trên máy, ví dụ `G:\My Drive\DSCC Uploads`. Tomcat và Drive for desktop cần chạy cùng tài khoản Windows.
6. Đóng rồi mở lại NetBeans để IDE nhận biến môi trường, sau đó chạy **Clean and Build** và chạy project trên Tomcat.
7. Mở đường dẫn gốc ứng dụng do Tomcat hiển thị để vào trang chủ; chọn **Đăng nhập** hoặc **Đăng ký tài khoản** từ đó.

#### Cấu hình Google Drive for desktop

1. Cài Google Drive for desktop, đăng nhập tài khoản Google miễn phí của bạn, rồi đợi ứng dụng đồng bộ xong.
2. Trong My Drive, tạo thư mục riêng `DSCC Uploads`. Không chia sẻ thư mục công khai; dữ liệu demo vẫn được backend phân quyền khi xem trên web.
3. Tìm đường dẫn thư mục trên Windows, thường là `G:\My Drive\DSCC Uploads` hoặc thư mục bạn chọn trong Drive for desktop. Chọn chế độ **Mirror files** nếu muốn đường dẫn có sẵn trên máy khi Tomcat cần đọc file.
4. Trong Windows **Environment Variables**, tạo User variable `DSCC_GOOGLE_DRIVE_DIR` với giá trị là đường dẫn thư mục đồng bộ, không đặt dấu ngoặc kép quanh giá trị. Thoát hoàn toàn NetBeans rồi mở lại.
5. Chạy **Clean and Build**, chạy Tomcat, rồi thử tải một ảnh đại diện. File sẽ xuất hiện trong thư mục sync và Drive for desktop sẽ tải nó lên Google Drive.

Các tệp nằm trong các thư mục con `avatar/`, `certificate/`, `news/`, `medical-records/`, `activity-media/` và `activity-invoices/`. Tài khoản Google cá nhân có tối đa 15 GB dùng chung với Gmail và Google Photos. File local cũ hoặc BLOB Flow 5 được chuyển dần qua thư mục Drive khi có lượt đọc hợp lệ; BLOB Flow 5 được xóa khỏi DB sau khi bản sao đã ghi thành công. Luồng ảnh và hóa đơn Flow 5 cần chạy migration PostgreSQL `SWPBL5/sql/20261215_flow5_cloud_storage_postgresql.sql` trước khi dùng. Ảnh giới thiệu cố định trong `web/assets/img/` vẫn đóng gói cùng ứng dụng.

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
