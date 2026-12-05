# TÀI LIỆU ĐẶC TẢ NGHIỆP VỤ, KIẾN TRÚC & PHÂN CHIA CÔNG VIỆC
**Dự án:** Dementia Specialized Care Center Management System (DSCC)  
**Công nghệ:** Java (NetBeans) + MySQL + Git/GitHub  
**Kiến trúc phần mềm:** 4-Layer Architecture (`models`, `service`, `controller`, `view`) + Module Isolation  

---

## PHẦN 1: BUSINESS MODEL (MÔ HÌNH NGHIỆP VỤ DỰ ÁN)

### 1. Project này làm cái gì? (WHAT)
**DSCC** là hệ thống phần mềm quản lý và điều phối toàn diện dành cho **Trung tâm chăm sóc chuyên biệt người cao tuổi mắc chứng sa sút trí tuệ (Dementia)** (lấy cảm hứng từ mô hình làng Hogeweyk và Dementia Special Care Unit tại Hà Lan).
Hệ thống không chỉ dừng lại ở việc lưu trữ hồ sơ hành chính như bệnh viện thông thường, mà tập trung số hóa **6 luồng nghiệp vụ khép kín**:
* Tiếp nhận bệnh nhân dựa trên năng lực đáp ứng thực tế của trung tâm.
* Khám, đánh giá mức độ suy giảm nhận thức và kê đơn y tế.
* Thiết kế **Kế hoạch chăm sóc cá nhân hóa (Personalized Care Plan)** cho từng bệnh nhân.
* Điều phối nhân sự chuyên biệt (Bác sĩ, Y tá lo y tế; Điều dưỡng lo sinh hoạt) và tổ chức các hoạt động kích thích nhận thức.
* Giám sát an toàn, cảnh báo và xử lý khẩn cấp các sự cố đặc thù (đi lạc, té ngã, kích động).
* Kết nối minh bạch giữa trung tâm và gia đình bệnh nhân theo thời gian thực.

### 2. Tại sao lại làm dự án này? (WHY)
* **Tính đặc thù của bệnh sa sút trí tuệ:** Người bệnh Dementia cần được chăm sóc theo thói quen, sở thích cá nhân và môi trường an toàn tuyệt đối (tránh đi lạc, té ngã), điều mà các phần mềm quản lý bệnh viện truyền thống (HIS) không đáp ứng được vì chỉ tập trung vào khám và chữa bệnh cấp tính.
* **Bài toán xung đột giữa Cơ sở vật chất và Nhân lực:** Một trung tâm có thể còn trống 15 giường bệnh, nhưng nếu số lượng Điều dưỡng (Caregiver) đang trực đã quá tải thì không thể nhận thêm bệnh nhân (vì người bệnh Dementia cần sự theo sát 24/7). Hệ thống giải quyết bài toán tính toán **Sức chứa thực tế (Real Capacity)** thay vì chỉ đếm giường trống.
* **Sự phối hợp đa vai trò & An tâm cho gia đình:** Phân tách rõ trách nhiệm giữa **Nurse** (chuyên môn y tế) và **Caregiver** (chăm sóc sinh hoạt), đồng thời giúp người nhà (Family) nắm bắt được tình trạng người thân hằng ngày mà không cần gọi điện làm phiền nhân viên y tế.

### 3. Làm thế nào để thực hiện? (HOW)
* **Về mặt Nghiệp vụ:** Chuẩn hóa toàn bộ hoạt động thành **11 nhóm quy trình (BP01 - BP11)** với sự tham gia của **6 Actor** (`Admin`, `Manager`, `Doctor`, `Nurse`, `Caregiver`, `Family`), xoay quanh trung tâm là hồ sơ bệnh nhân và kế hoạch chăm sóc cá nhân.
* **Về mặt Kỹ thuật:**
  * Sử dụng **MySQL** để thiết kế cơ sở dữ liệu quan hệ chặt chẽ, đảm bảo tính toàn vẹn dữ liệu giữa y lệnh, ca trực và nhật ký chăm sóc.
  * Xây dựng ứng dụng trên **Java (NetBeans)** áp dụng mô hình **4 tầng (`models`, `service`, `controller`, `view`)** giúp tách biệt giao diện, luồng điều hướng, logic nghiệp vụ phức tạp (như tính sức chứa, cảnh báo sự cố) và dữ liệu.
  * Chia nhỏ hệ thống thành **4 Module độc lập** tương ứng với 4 thành viên để phát triển song song, loại bỏ xung đột (conflict) khi làm việc nhóm trên Git.

---

## PHẦN 2: KIẾN TRÚC DỰ ÁN & CHIẾN LƯỢC CHỐNG CONFLICT (4 THÀNH VIÊN)

### 1. Cấu trúc thư mục chuẩn (`models`, `service`, `controller`, `view`)
Để áp dụng chuẩn mô hình 4 tầng mà **4 người push code không bao giờ đụng file của nhau**, nhóm sẽ tổ chức thư mục theo hướng **Tầng trước - Module sau** (hoặc Module trước - Tầng sau). Dưới đây là cấu trúc tối ưu nhất cho NetBeans:

```text
src/
 ├── common/                         <-- CHỈ LEADER TẠO LÚC ĐẦU (DBContext, AuthFilter, Constants)
 │
 ├── models/                         <-- Chứa các Entity / DTO ánh xạ bảng MySQL
 │    ├── m1_system/                 (User, Staff, WorkSchedule, Room, Bed, Equipment)
 │    ├── m2_patient_family/         (Patient, FamilyMember, AdmissionRequest, CareRequest)
 │    ├── m3_medical_careplan/       (MedicalRecord, Prescription, VitalSign, CarePlan, CarePlanTask)
 │    └── m4_daily_incident/         (DailyCareLog, Activity, ActivityParticipation, IncidentReport)
 │
 ├── service/                        <-- Xử lý Logic nghiệp vụ & Truy vấn DB (DAO + Business Logic)
 │    ├── m1_system/                 (AuthService, StaffService, FacilityCapacityService, ReportService)
 │    ├── m2_patient_family/         (AdmissionService, PatientService, FamilyRequestService)
 │    ├── m3_medical_careplan/       (MedicalService, CarePlanService, MedicationService)
 │    └── m4_daily_incident/         (DailyCareService, ActivityService, IncidentService)
 │
 └── controller/                     <-- Tiếp nhận Request từ View, gọi Service và trả kết quả
      ├── m1_system/                 (LoginController, StaffController, FacilityController...)
      ├── m2_patient_family/         (AdmissionController, PatientController, CareRequestController...)
      ├── m3_medical_careplan/       (MedicalController, CarePlanController, NurseTaskController...)
      └── m4_daily_incident/         (DailyCareController, ActivityController, IncidentController...)

web/views/ (hoặc src/view/ nếu làm Desktop Swing/JavaFX)
 ├── common/                         (header, sidebar, login - Leader quản lý)
 ├── m1_system/                      <-- Giao diện của Thành viên 1
 ├── m2_patient_family/              <-- Giao diện của Thành viên 2
 ├── m3_medical_careplan/            <-- Giao diện của Thành viên 3
 └── m4_daily_incident/              <-- Giao diện của Thành viên 4