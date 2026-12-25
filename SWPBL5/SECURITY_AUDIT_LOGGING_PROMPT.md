# Prompt hoàn chỉnh: Security Audit Logging cho DSCC Care Center

Bạn đang làm việc trực tiếp trong repository hiện có của **DSCC Care Center**. Hãy phân tích source trước, sau đó triển khai module Security Audit Logging theo từng phần nhỏ, có thể xem xét và kiểm tra. Không dừng lại chỉ ở việc đưa kế hoạch nếu đã có đủ thông tin để tiếp tục. Không tái cấu trúc hoặc dựng lại ứng dụng.

## 1. Bối cảnh repository đã xác nhận

- Ứng dụng dùng Java Servlet/JSP, Jakarta Servlet API, JDK 11, Apache Tomcat 10 và NetBeans/Ant.
- Source Java ở `src/java`; JSP giao diện ở `web/views`; script schema/migration ở `sql`; test hiện có ở `test`.
- Kết nối runtime hiện dùng `common.DBContext` tới MySQL database `dementia_care`. Trước khi viết migration, kiểm tra version/schema và quy ước SQL đang chạy thực tế. Một số migration trong repository có cú pháp PostgreSQL, vì vậy không được suy luận DB runtime chỉ từ tên migration.
- Role hiện có: `ADMIN`, `MANAGER`, `DOCTOR`, `NURSE`, `CAREGIVER`, `FAMILY`.
- Đăng nhập nằm ở `controller.admin.LoginController` và xác thực qua `service.AuthService`; logout ở `controller.admin.LogoutController`.
- Authorization hiện có trong `controller.admin.RoleAccessFilter` và `common.AuthGuard`; một số controller/service còn có kiểm tra quyền riêng.
- Người đã đăng nhập nhưng không đủ quyền được giữ HTTP status 403 và forward tới `web/views/common/access-denied.jsp`. Người chưa đăng nhập được chuyển tới `/login`. Không thay đổi các quy tắc quyền hiện hành.
- Project có build artifacts trong `build/web`; đây là output sinh ra. Không dùng chúng làm source chuẩn, không ghi đè các chỉnh sửa cục bộ có sẵn ở đó.

## 2. Mục tiêu

Thêm một module audit gọn nhẹ để Admin theo dõi:

1. Lịch sử đăng nhập thành công/thất bại, bao gồm email đã thử, IP, User-Agent và lý do thất bại nội bộ.
2. Những hành động nghiệp vụ quan trọng đã thực sự tồn tại trong source.
3. Những lần authorization từ chối do role/quyền không phù hợp.
4. Dashboard chỉ dành cho Admin, có tìm kiếm/lọc và phân trang.

Module phải là best-effort: lỗi ghi audit không làm hỏng đăng nhập, logout hay nghiệp vụ chính. Lỗi ghi audit phải được ghi nhận ở server log mà không làm lộ bí mật cho người dùng.

## 3. Bước phân tích bắt buộc

Đọc source và ghi lại ngắn gọn kết quả trước khi tích hợp:

- Luồng login thành công/thất bại và cách `AuthService.login` biểu diễn lỗi.
- Thời điểm logout làm mất session và dữ liệu user cần chụp trước khi invalidate.
- Tất cả điểm authorization chính trong `RoleAccessFilter`, `AuthGuard` và controller/service liên quan.
- Các action thật sự có trong `AdminUserController`, luồng tiếp nhận, cơ sở vật chất, hồ sơ sức khỏe, kế hoạch chăm sóc, chăm sóc hàng ngày và family request.
- Cách DAO mở connection, bind parameter, map `ResultSet`; quy ước model/service; pattern pagination/filter trong dashboard hiện có.
- Schema/version DB khả dụng và migration convention phù hợp với MySQL runtime.

Liệt kê file dự kiến thêm/sửa và lý do. Sau đó tiếp tục thực hiện trong cùng lượt. Nếu một event không có trong code, bỏ event đó và ghi rõ; không tạo route hoặc nghiệp vụ giả để khớp danh sách mong muốn.

## 4. Schema

Tạo migration additive, không sửa/xóa bảng cũ, gồm:

### `login_history`

- ID khóa chính.
- `user_id` nullable để lưu cả email không khớp tài khoản; dùng liên kết phù hợp với schema hiện có nếu an toàn.
- `attempted_email`, `ip_address`, `user_agent`.
- `status` gồm `SUCCESS`/`FAILED`.
- `failure_reason` là mã/lý do nội bộ đã làm sạch, không chứa password hoặc dữ liệu xác thực.
- `created_at`.

### `audit_logs`

- ID khóa chính; `user_id` nullable nếu phù hợp.
- `action`, `resource_type`, `resource_id`, `ip_address`, `user_agent`, `status`, `details`, `created_at`.
- Chọn JSON hoặc text theo version MySQL/schema thực tế.
- Thêm index phục vụ các truy vấn dashboard theo user, status, action, IP và thời gian.

Không lưu password, password hash, OTP, token, session ID, full medical record hoặc nội dung nhạy cảm không cần thiết. Dùng PreparedStatement cho mọi query. Ghi rõ cách chạy migration và điều kiện DB cần thiết.

## 5. Login/logout logging

- Ghi login thành công sau khi xác thực thành công, lấy đúng user ID và email từ user đã xác thực.
- Ghi login thất bại kể cả email không tồn tại. Chỉ lấy ID khi có thể xác định an toàn mà không thay thuật toán xác thực; tuyệt đối không đổi thông báo lỗi hiện tại để tiết lộ tài khoản có tồn tại hay không.
- Không ghi mật khẩu, hash hay request parameter khác ngoài email đã thử.
- Ghi logout trước khi invalidate session, nếu lấy được user hiện tại.
- Không để lỗi DB audit đổi kết quả login/logout hoặc phá session flow.

## 6. Action audit

Chỉ instrument các operation đã xác nhận trong source, sau khi thao tác nghiệp vụ thành công/commit:

- **ADMIN:** tạo/cập nhật user, khóa/mở khóa, đổi role, duyệt/từ chối hồ sơ nhân viên.
- **MANAGER:** duyệt/từ chối admission, gán giường, cập nhật facility nếu action đó tồn tại.
- **DOCTOR:** tạo/cập nhật medical record nếu có; tạo/cập nhật care plan.
- **NURSE:** cập nhật health metric hoặc thực hiện y lệnh nếu có.
- **CAREGIVER:** tạo/cập nhật daily-care record nếu có.
- **FAMILY:** tạo care request nếu có.

Không log mọi lần mở trang. `details` chỉ chứa metadata tối thiểu (ví dụ ID, trạng thái trước/sau, lý do đã giới hạn độ dài), không chứa hồ sơ sức khỏe hoặc nội dung biểu mẫu nhạy cảm. Nếu operation dùng transaction, ghi audit sau commit hoặc chọn cơ chế best-effort không làm rollback nghiệp vụ khi audit insert thất bại.

## 7. Authorization-denied logging

- Tận dụng điểm từ chối sẵn có trong `RoleAccessFilter`, `AuthGuard` và các guard/controller đã được xác nhận; không tạo một authorization system song song.
- Ghi nhận user ID/role nếu có, HTTP method, path, IP, User-Agent, status `DENIED` và thời điểm.
- Ghi path không kèm query string để tránh lưu dữ liệu cá nhân trong URL.
- Không log static resources (CSS/JS/image), CSRF failure như role denial, hoặc cùng một request nhiều lần.
- Giữ nguyên behavior hiện tại: anonymous chuyển `/login`; signed-in user bị từ chối vẫn thấy trang `access-denied.jsp` với HTTP 403. Audit logging không được thay đổi permission map hoặc điều hướng.
- Nếu filter forward hoặc route gọi qua nhiều guard, đảm bảo event chỉ được ghi một lần cho request bị chặn.

## 8. Dashboard Admin

Thêm endpoint mới, ví dụ `/admin/security-audit`, và JSP theo convention hiện có. Cấu hình Admin-only qua `RoleAccessFilter`; kiểm tra quyền phía server. Reuse layout, Bootstrap, sidebar và style Admin hiện có, chỉ thêm menu item cần thiết **Security & Audit**.

Dashboard cần có:

1. Login history: account/email, IP, User-Agent, status, thời gian.
2. Audit trail: user, role nếu truy vấn được, action, resource, status, IP, thời gian.
3. Failed login attempts: email, IP, failure reason nội bộ, thời gian.
4. Access denied: user nếu có, requested path, IP, thời gian.

Hỗ trợ tìm theo email/username, lọc status/action và date range. Dùng phân trang DB theo pattern hiện có; đặt giới hạn page size. Validate tham số, parameterize SQL và encode mọi dữ liệu khi render JSP. Chỉ role ADMIN được xem dữ liệu audit.

## 9. Quy tắc triển khai

- Theo MVC hiện tại; có thể thêm model, DAO, service và controller riêng nếu phù hợp.
- Dùng `DBContext`, không tạo connection utility/framework mới.
- Không đổi password verification, session attribute `currentUser`, role permissions, URL hiện hữu hoặc validation nghiệp vụ.
- Không thêm dependency nếu không cần.
- Không ghi log qua audit DAO bằng cách để exception thoát khỏi nghiệp vụ chính; bắt lỗi audit riêng và dùng `ServletContext.log` hoặc logger sẵn có.
- Không sửa các file người dùng đã thay đổi ngoài phạm vi. Không sửa output trong `build/web` thay cho source.
- SQL migration phải an toàn khi triển khai lần đầu; không drop/rename dữ liệu hiện hữu.
- Nếu repository không cho biết một chi tiết quan trọng, tiếp tục phần độc lập và nêu rõ giả định/rủi ro; chỉ hỏi khi thực sự không thể triển khai an toàn.

## 10. Kiểm tra và bàn giao

Sau khi triển khai, chạy build/test phù hợp với project nếu môi trường có đủ dependencies/DB; không sửa test để làm xanh giả. Báo rõ lệnh và kết quả. Kiểm tra tối thiểu:

- Login thành công, login sai với email có tài khoản, email không tồn tại và logout.
- Từng nhóm action audit được instrument có ghi sau khi thành công.
- Role không đủ quyền vào trang Admin: trả trang từ chối hiện tại và có một access-denied log.
- Anonymous vào trang role-specific: chuyển login và không bị gán nhầm thành user đã đăng nhập.
- Admin xem/lọc/phân trang; role khác không đọc được dashboard.
- Lỗi DB audit không làm fail login/logout/nghiệp vụ chính.
- Các role, route và hành vi nghiệp vụ trước đó không đổi.

Khi hoàn tất, cung cấp:

1. Tóm tắt kiến trúc đã kiểm tra.
2. Danh sách file mới và file sửa.
3. Migration SQL và hướng dẫn chạy.
4. Các event thực tế đã instrument, cùng event bị bỏ vì không tồn tại.
5. Kết quả build/test và checklist thao tác thủ công nếu cần.
6. Giải thích ngắn cách giữ nguyên role permissions và cô lập lỗi audit.
