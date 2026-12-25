# Tổng hợp Use Case và đặc tả UC cá nhân

Đặc tả này đối chiếu README với Servlet/Service/DAO và SQL trong project DSCC Care Center, mô tả hành vi hiện có trong code.

## Tổng quan Use Case

| Phân hệ | Actor | Use Case chính |
|---|---|---|
| Tài khoản | Khách, mọi role, Admin | Đăng ký Family; đăng nhập/đăng xuất; quên/đặt lại mật khẩu; cập nhật hồ sơ; Admin duyệt hồ sơ, khóa/mở khóa tài khoản, thu hồi phiên và xem Security & Audit |
| Tiếp nhận | Family, Doctor, Manager | Gửi yêu cầu; Doctor đánh giá; Manager quyết định và bố trí giường/nhân sự |
| Hồ sơ sức khỏe | Doctor, Nurse | Xem hồ sơ và dữ liệu khám/chăm sóc |
| Kế hoạch chăm sóc | Doctor | Xem bệnh nhân được phân công, xem lịch sử và tạo kế hoạch mô tả |
| Chăm sóc hàng ngày/hoạt động | Caregiver, Nurse, Manager | Giao/nhận nhiệm vụ, ghi kết quả, quản lý hoạt động |
| An toàn/sự cố | Caregiver, Nurse, Manager, Doctor, Family | Báo cáo và xử lý sự cố |
| Nhân sự/ca trực | Manager | Quản lý nhân viên, lịch trực và phân công |
| Cơ sở vật chất | Manager | Quản lý phòng/giường, bố trí/chuyển/giải phóng và xem lịch sử |
| Cổng Family | Family, Manager, Doctor | Theo dõi người thân; gửi/theo dõi yêu cầu; tải hồ sơ được phép |
| Tin tức/blog | Nurse, Caregiver, Manager, khách | Tạo bài, duyệt/từ chối, xem tin đã xuất bản |
| Báo cáo | Manager, Doctor | Xem dashboard và số liệu vận hành |

Hệ thống có các role ADMIN, MANAGER, DOCTOR, NURSE, CAREGIVER, FAMILY. Dashboard Admin tập trung quản lý tài khoản; Dashboard Manager tập trung vận hành và sức chứa.

## Đặc tả các UC bạn phụ trách

### UC-AUTH-01 — Đăng nhập

- **Actor:** Người dùng mọi role; **tiền điều kiện:** có tài khoản hợp lệ đang `ACTIVE`, chưa đăng nhập.
- **Mục tiêu/hậu điều kiện:** xác thực và lưu `currentUser` vào session, chuyển đến workspace phù hợp.
- **Luồng chính:** mở `/login` → nhập email/mật khẩu → AuthService xác thực → lưu session → điều hướng ADMIN `/admin/users`, MANAGER `/manager/dashboard`, DOCTOR `/doctor/patients`, NURSE/CAREGIVER `/care/my-tasks`, FAMILY `/care/family-portal`.
- **Ngoại lệ:** thông tin sai thì báo lỗi; DB lỗi thì báo không truy cập được; user đang đăng nhập mở login thì được chuyển thẳng về workspace.
- **Route/code:** `LoginController`, `AuthService`, `HomeController`.

### UC-AUTH-02 — Đăng xuất

- **Actor:** Người dùng đang đăng nhập; **tiền điều kiện:** session hoạt động.
- **Luồng:** chọn logout → hệ thống invalidate session → chuyển `/login?logout=1` và báo thành công.
- **Hậu điều kiện:** phiên đăng nhập kết thúc.
- **Route/code:** `GET/POST /logout`, `LogoutController`.

### UC-AUTH-05 — Từ chối truy cập theo vai trò

- **Actor:** Người dùng đã đăng nhập nhưng role không được phép dùng URL/chức năng; **tiền điều kiện:** session có `currentUser`.
- **Mục tiêu/hậu điều kiện:** chặn yêu cầu phía server và giải thích cho người dùng cách quay lại workspace được phép. Không trả trang lỗi 403 mặc định của Tomcat.
- **Luồng chính:** người dùng mở trực tiếp URL hoặc nhấn liên kết → `RoleAccessFilter` hoặc `AuthGuard` kiểm tra quyền hiện có → nếu không đủ quyền, ứng dụng giữ HTTP status `403`, forward tới `/views/common/access-denied.jsp` → trang nêu rằng tài khoản chưa được phép dùng chức năng, hiển thị role hiện tại nếu có và cung cấp liên kết về `/home` hoặc trang chủ.
- **Luồng chưa đăng nhập:** chuyển tới `/login`; không hiển thị trang từ chối như thể người dùng đã được xác thực.
- **Ngoại lệ:** đường dẫn không có trong danh sách quyền của filter cũng bị từ chối; kiểm tra quyền sở hữu tài liệu riêng vẫn được controller thực hiện và hiển thị cùng trang khi người dùng không phải chủ sở hữu/Admin.
- **Quy tắc:** trang thân thiện không cấp thêm quyền; HTTP `403` và kiểm tra server-side vẫn được giữ. Đường dẫn/role đưa ra view phải được encode khi render. CSRF sai là lỗi bảo vệ request riêng, không được ghi nhận nhầm thành lỗi role.
- **Lưu ý triển khai:** vì `RequestDispatcher.forward` có thể ném `ServletException`, các servlet gọi `AuthGuard.requireRole` cần khai báo/chuyển tiếp ngoại lệ này trong chữ ký `doGet`/`doPost`.
- **Route/code:** `RoleAccessFilter`, `AuthGuard`, `AdminUserDocumentController`, `ActivityManagementController`, `HomeController`, `web/views/common/access-denied.jsp`.

### UC-SEC-01 — Admin xem Security & Audit

- **Actor:** Admin đang hoạt động; **tiền điều kiện:** đăng nhập với role ADMIN và migration audit đã được chạy.
- **Luồng chính:** mở `/admin/security-audit` từ menu Security & Audit → hệ thống kiểm role ADMIN → tải lịch sử đăng nhập, audit trail, đăng nhập thất bại và lần truy cập bị từ chối → Admin tìm theo tài khoản/tên/tài nguyên, lọc theo trạng thái/action/khoảng ngày và chuyển trang.
- **Ngoại lệ:** role khác bị chặn tại `RoleAccessFilter` và nhận trang từ chối; DB hoặc migration lỗi thì dashboard báo không tải được dữ liệu, các luồng nghiệp vụ và đăng nhập vẫn hoạt động.
- **Quy tắc:** mỗi danh sách giới hạn 20 bản ghi/trang; mọi query dùng parameter binding; output được encode trong JSP. User-Agent, IP và metadata hiển thị chỉ dành cho Admin. Mốc thời gian lưu trong database theo UTC, hiển thị và lọc theo giờ Việt Nam (UTC+7); danh sách audit sắp xếp mới nhất trước.
- **Route/code:** `AdminSecurityController`, `SecurityAuditService`, `SecurityAuditDAO`, `admin/security-audit.jsp`, `RoleAccessFilter`.

### UC-SEC-02 — Ghi nhận sự kiện bảo mật và nghiệp vụ

- **Actor:** Người dùng mọi role; **tác nhân hệ thống:** Servlet, Service, DAO.
- **Luồng:** hệ thống ghi login success/failure, logout, các thao tác quan trọng hiện có và authorization denial vào `login_history`/`audit_logs` → Admin tra cứu qua UC-SEC-01.
- **Sự kiện đã nối:** `CREATE_USER`, `LOCK_ACCOUNT`, `UNLOCK_ACCOUNT`, `FORCE_LOGOUT`, `LOCK_USER`, `UNLOCK_USER`, `ACTIVATE_USER`, `APPROVE_STAFF`, `CHANGE_ROLE`, `APPROVE_ADMISSION`, `REJECT_ADMISSION`, `ASSIGN_BED`, `RELEASE_BED`, `UPDATE_FACILITY`, `CREATE_CARE_PLAN`, `CREATE_CARE_REQUEST`, `SUBMIT_ADMISSION_REQUEST`, `RECORD_CARE_TASK_RESULT`, `LOGOUT`, `ACCESS_DENIED` cùng login thành công/thất bại. Source hiện chưa có thao tác từ chối hồ sơ ứng tuyển riêng nên không phát sinh `REJECT_STAFF`.
- **Quy tắc:** chỉ ghi action sau khi operation thành công; permission denial được ghi một lần tại guard/controller đã thực sự chặn request. Không lưu password/hash, OTP, token, session ID hoặc hồ sơ sức khỏe; không tin `X-Forwarded-For` nếu chưa cấu hình trusted proxy. Lỗi ghi audit được log phía server và không làm fail nghiệp vụ.
- **Code/schema:** `SecurityAuditService`, `SecurityAuditDAO`, `sql/20261224_security_audit_logging.sql`.

### UC-SEC-03 — Admin khóa/mở khóa tài khoản và thu hồi phiên

- **Actor chính:** Admin. **Actor bị ảnh hưởng:** người dùng thuộc mọi role ngoài ADMIN. **Tiền điều kiện:** Admin đã đăng nhập; tài khoản đích tồn tại và không phải tài khoản Admin được bảo vệ.
- **Mục tiêu:** ngăn tài khoản bị khóa đăng nhập hoặc tiếp tục sử dụng session cũ; cho phép Admin mở khóa sau đó; ghi lại thao tác để kiểm tra trong UC-SEC-01.
- **Luồng khóa:** Admin mở `/admin/users` → chọn tài khoản `ACTIVE` và gửi thao tác Khóa bằng POST kèm CSRF token → server kiểm role Admin, kiểm tra target và status → cập nhật có điều kiện `ACTIVE` → `LOCKED` trong MySQL → `SessionRegistry` thu hồi các session đang đăng ký của target trong instance Tomcat hiện tại → ghi `LOCK_ACCOUNT` vào `audit_logs` với Admin actor, target user ID, kết quả, số session bị thu hồi, IP, User-Agent và thời điểm → giao diện báo thành công.
- **Tài khoản offline:** cập nhật status vẫn hoàn tất; lần đăng nhập tiếp theo bị `AuthService` từ chối vì trạng thái `LOCKED`.
- **Tài khoản đang online:** session bị invalidate ngay khi registry tìm thấy session. `AccountStatusFilter` vẫn đọc status từ database ở mỗi request đã đăng nhập; nếu session cũ còn sót hoặc registry không có session đó thì server invalidate và chuyển về login với thông báo tài khoản bị khóa.
- **Luồng mở khóa:** Admin chọn tài khoản `LOCKED` → gửi POST kèm CSRF token → server cập nhật có điều kiện `LOCKED` → `ACTIVE` → ghi `UNLOCK_ACCOUNT` → người dùng đăng nhập lại. Session đã bị thu hồi không được khôi phục.
- **Ngoại lệ:** người không phải Admin bị chặn; target không tồn tại, đã ở trạng thái không phù hợp hoặc là role ADMIN thì thao tác không thay đổi dữ liệu và ghi audit thất bại; thiếu database thì lỗi được ghi server-side, không giả báo thành công. Lý do khóa là tùy chọn.
- **Quy tắc bảo mật:** thao tác trạng thái dùng POST, có CSRF; DAO chỉ cập nhật target không phải role ID 1 và chỉ khi status khớp trạng thái nguồn mong đợi. Không ghi session ID vào audit. Registry là bộ nhớ cục bộ cho một Tomcat instance; nhiều instance cần cơ chế chia sẻ session/revocation riêng.
- **Audit:** `LOCK_ACCOUNT` và `UNLOCK_ACCOUNT` lưu target ID trong `resource_id`; audit row lưu actor ID, `SUCCESS`/`FAILED`, IP, User-Agent và `created_at`. Thời điểm trên trang được hiển thị theo UTC+7.
- **Route/code:** `POST /admin/users` (`action=lock` hoặc `action=unlock`), `AdminUserController`, `AuthService`, `UserDAO`, `SessionRegistry`, `AccountStatusFilter`, `LoginController`, `LogoutController`, `SecurityAuditService`, `SecurityAuditDAO`.
- **Trạng thái giao diện:** trang Admin hiện có nút Khóa và Mở khóa theo status. Thao tác force logout được ghi audit nếu được gọi qua action phía server; nút riêng hiện không hiển thị trên giao diện.

### UC-AUTH-03 — Đăng ký Family

- **Actor:** Khách; **tiền điều kiện:** email chưa được dùng.
- **Luồng:** mở `/register` → nhập họ tên, email, điện thoại, mật khẩu và xác nhận → kiểm tra dữ liệu (mật khẩu ít nhất 8 ký tự, xác nhận trùng) → tạo tài khoản → báo đăng ký và hướng dẫn đăng nhập.
- **Ngoại lệ:** dữ liệu sai/email trùng thì hiển thị lỗi và giữ form; lỗi hệ thống thì báo đăng ký chưa thành công.
- **Quy tắc:** endpoint luôn gán role FAMILY (`role_id=6`), không cho khách tự chọn role. Tài khoản hiển thị thông báo chờ Admin phê duyệt.
- **Route/code:** `RegisterController`, `AuthService.register`.

### UC-AUTH-04 — Quên/đặt lại mật khẩu

- **Actor:** Người dùng chưa đăng nhập và Gmail SMTP; **tiền điều kiện:** email tài khoản nhận được thư.
- **Luồng:** nhập email tại `/forgot-password` → kiểm tra định dạng và giới hạn gửi 60 giây → nếu email tồn tại, tạo OTP 6 số, lưu hash trong session, gửi email → nhập OTP, mật khẩu mới và xác nhận ở `/reset-password` → xác thực OTP → cập nhật mật khẩu, xóa dữ liệu reset → về login.
- **Ngoại lệ:** email không tồn tại vẫn trả thông báo chung để không tiết lộ tài khoản; OTP hết hạn sau 10 phút; sai tối đa 5 lần; xác nhận mật khẩu sai; SMTP/DB lỗi đều báo lỗi phù hợp.
- **Route/code:** `ForgotPasswordController`, `ResetPasswordController`, `EmailService`, `AuthService`.

### UC-ADMIN-01 — Dashboard Admin/quản lý tài khoản

- **Actor:** Admin; **tiền điều kiện:** role ADMIN.
- **Luồng:** vào `/admin/users` → hệ thống kiểm quyền → tải thống kê, danh sách 10 tài khoản/trang và tài liệu → Admin xem, phân trang/tìm/lọc, duyệt/khóa/đổi role; có thể tạo nhân sự ở `/admin/users/add`.
- **Ngoại lệ:** chưa đăng nhập chuyển login; người đã đăng nhập sai role thấy trang từ chối truy cập; lỗi dữ liệu hiển thị lỗi tải. Tạo nhân sự có thể kèm tài liệu; mật khẩu ngẫu nhiên hiển thị một lần.
- **Quy tắc:** một tài khoản Admin; không thể khóa/mở khóa hoặc đổi role của tài khoản này. Tìm/lọc giao diện giới hạn trong trang đang mở.
- **Code:** `AdminUserController`, `admin-dashboard.jsp`.

### UC-MAN-01 — Dashboard Manager

- **Actor:** Manager; **tiền điều kiện:** role MANAGER.
- **Luồng:** vào `/manager/dashboard` → xác thực role → chọn tháng → tổng hợp thống kê tài khoản, phòng/giường, công việc chăm sóc, kết quả, tải việc và hồ sơ sức khỏe → hiển thị số liệu/xu hướng sáu tháng.
- **Ngoại lệ:** tháng sai trả lỗi 400; DB lỗi báo dashboard không tải được; chưa đăng nhập chuyển login; sai role thấy trang từ chối truy cập.
- **Quy tắc:** schema hiện chưa có bảng thuốc/y lệnh thuốc nên không có báo cáo thuốc.
- **Code:** `ManagerDashboardController`, `ManagerDashboardService`, `ManagerDashboardDAO`.

### UC-PROFILE-01 — Cập nhật hồ sơ

- **Actor:** Người dùng đã đăng nhập; **tiền điều kiện:** session hợp lệ.
- **Luồng:** mở `/profile` → sửa họ tên/điện thoại, tùy chọn avatar → kiểm tra CSRF và dữ liệu → lưu hồ sơ, thay avatar nếu có → báo thành công. Đổi mật khẩu là nhánh riêng: nhập mật khẩu hiện tại, mật khẩu mới và xác nhận.
- **Ngoại lệ:** chưa đăng nhập chuyển login; CSRF sai bị từ chối; dữ liệu/avatar lỗi hiển thị thông báo; lỗi DB báo không cập nhật được.
- **Quy tắc:** email chỉ đọc; avatar tối đa 3 MB; nhân viên chuyên môn xem được tài liệu chứng chỉ của mình.
- **Code:** `ProfileController`, `AuthService`, `profile.jsp`.

### UC-NEWS-01 — Tạo/gửi bài blog

- **Actor:** Nurse hoặc Caregiver ACTIVE; **tiền điều kiện:** đăng nhập và trạng thái ACTIVE.
- **Luồng:** vào `/staff/news` → tạo bài, nhập tiêu đề/tóm tắt/nội dung/ảnh bìa → gửi → hệ thống kiểm tra role, trạng thái, CSRF, nội dung/tệp → lưu bài trạng thái `PENDING` → thông báo đã gửi.
- **Ngoại lệ:** sai role/trạng thái, CSRF hết hạn, dữ liệu/ảnh không hợp lệ hoặc lỗi DB thì từ chối và báo lỗi; bài bị từ chối có thể được sửa và gửi lại.
- **Quy tắc:** ảnh tối đa 5 MB; bài chỉ công khai khi Manager xuất bản.
- **Code:** `StaffNewsController`, `NewsService`, bảng `news_posts`.

### UC-NEWS-02 — Duyệt bài blog

- **Actor:** Manager; **tiền điều kiện:** Manager đăng nhập, có bài cần duyệt.
- **Luồng:** vào `/manager/news` → lọc/tìm bài → đọc nội dung → chọn xuất bản → hệ thống kiểm tra quyền/CSRF/trạng thái → cập nhật `PUBLISHED`, người duyệt và thời điểm → bài xuất hiện công khai.
- **Ngoại lệ:** từ chối phải có lý do (tối đa 500 ký tự), chuyển bài `REJECTED`; bài đã bị cập nhật đồng thời báo dữ liệu cũ; lỗi quyền/CSRF/DB bị từ chối hoặc báo lỗi.
- **Quy tắc:** bỏ xuất bản cũng cần ghi chú; trang public chỉ lấy bài `PUBLISHED`.
- **Code:** `NewsReviewController`, `NewsDAO`, bảng `news_posts`.

### UC-CARE-01 — Bác sĩ lập kế hoạch chăm sóc

- **Actor:** Doctor; **tiền điều kiện:** đăng nhập role DOCTOR, có staff profile và bệnh nhân được phân công.
- **Luồng:** mở `/doctor/care-plans` → hệ thống lấy staffId và phòng/bệnh nhân được giao → Doctor chọn phòng/bệnh nhân → xem thông tin, lịch sử kế hoạch và tối đa 20 hồ sơ sức khỏe gần đây → nhập mô tả → hệ thống kiểm CSRF, xác thực lại quyền và nội dung → lưu `care_plan` gắn bệnh nhân/bác sĩ/thời điểm → báo thành công.
- **Ngoại lệ:** thiếu staff profile, bệnh nhân ngoài phạm vi, CSRF sai, dữ liệu không hợp lệ hoặc DB lỗi thì không lưu và hiển thị lỗi.
- **Quy tắc:** kiểm tra quyền được thực hiện lại phía server khi ghi; kế hoạch là mô tả văn bản, không phải y lệnh thuốc.
- **Code:** `CarePlanController`, `CarePlanService`, `CarePlanDAO`, bảng `care_plan`.

## Cách vẽ Swimlane

Swimlane là Activity Diagram chia hoạt động theo người/hệ thống chịu trách nhiệm. Mỗi bước đặt trong lane phù hợp; mũi tên nối thứ tự; hình thoi biểu diễn quyết định và nhánh ghi điều kiện. Bắt đầu từ trigger của UC, vẽ luồng chính rồi thêm lỗi quan trọng. Với nghiệp vụ project, UC lập kế hoạch chăm sóc là ví dụ trực tiếp: Doctor chọn bệnh nhân/nhập mô tả; hệ thống xác thực quyền; DB truy vấn/lưu dữ liệu.

Mã PlantUML dưới đây có thể dán vào PlantText hoặc extension PlantUML. Nếu bài yêu cầu lane theo tác nhân nghiệp vụ, gộp Controller và Service thành một lane `Hệ thống`.

```plantuml
@startuml
title UC-CARE-01 — Bác sĩ lập kế hoạch chăm sóc
|Doctor|
start
:Mở trang Kế hoạch chăm sóc;
|Web app / Controller|
:Xác thực session và role DOCTOR;
if (Đúng role?) then (Có)
  :Tạo/lấy CSRF token;
  |CarePlanService|
  :Lấy staffId và phạm vi phân công;
  |Database|
  :Truy vấn phòng và bệnh nhân được giao;
  |Doctor|
  :Chọn phòng và bệnh nhân;
  |Web app / Controller|
  :Kiểm tra bệnh nhân thuộc phạm vi;
  if (Bệnh nhân hợp lệ?) then (Có)
    |CarePlanService|
    :Tải kế hoạch cũ và hồ sơ sức khỏe gần đây;
    |Database|
    :Trả thông tin bệnh nhân;
    |Doctor|
    :Nhập mô tả kế hoạch và gửi;
    |Web app / Controller|
    :Kiểm tra CSRF token;
    if (Token hợp lệ?) then (Có)
      |CarePlanService|
      :Xác thực lại quyền phụ trách;
      :Kiểm tra mô tả kế hoạch;
      if (Quyền và dữ liệu hợp lệ?) then (Có)
        |Database|
        :INSERT care_plan;
        if (Lưu thành công?) then (Có)
          |Doctor|
          :Xem thông báo lưu thành công;
          stop
        else (Không)
          |Web app / Controller|
          :Báo lỗi lưu dữ liệu;
          |Doctor|
          :Xem lỗi và thử lại;
          stop
        endif
      else (Không)
        |Web app / Controller|
        :Từ chối và hiển thị lỗi quyền/dữ liệu;
        stop
      endif
    else (Không)
      |Web app / Controller|
      :Từ chối, yêu cầu tải lại form;
      stop
    endif
  else (Không)
    :Báo bệnh nhân ngoài phạm vi phân công;
    stop
  endif
else (Không)
  :Nếu chưa đăng nhập thì chuyển /login;
  :Nếu đã đăng nhập sai role thì hiển thị trang từ chối truy cập;
  stop
endif
@enduml
```

**Lưu ý:** sơ đồ Use Case hệ thống mô tả actor và mục tiêu; Swimlane là Activity Diagram chi tiết luồng của một UC, không thay thế sơ đồ Use Case.
