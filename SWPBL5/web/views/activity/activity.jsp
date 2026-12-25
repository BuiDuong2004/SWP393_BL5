<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/views/common/header.jsp">
<jsp:param name="pageTitle" value="${pageTitle}" />
</jsp:include>
<link href="${pageContext.request.contextPath}/assets/css/activity-management.css" rel="stylesheet">
<c:if test="${role eq 'CAREGIVER'}"><link href="${pageContext.request.contextPath}/assets/css/caregiver-activities.css" rel="stylesheet">
</c:if>
<div class="d-flex dscc-layout">
<jsp:include page="/views/common/sidebar.jsp">
<jsp:param name="activeMenu" value="${activeMenu}" />
</jsp:include>
<main class="flex-grow-1 p-3 p-lg-4 dscc-main bp06 am-workspace ${role eq 'CAREGIVER' ? 'cg-workspace' : ''}">
<div class="f5-heading">
<div>
<div class="f5-eyebrow">CHĂM SÓC / HOẠT ĐỘNG NHẬN THỨC</div>
<h1 class="am-title">
<c:out value="${pageTitle}" />
</h1>
<p class="am-subtitle">Theo dõi nội dung buổi, người tham gia và kết quả thực hiện.</p>
</div>
<a class="btn btn-outline-success" href="${pageContext.request.contextPath}/activities/notifications">
<i class="bi bi-bell">
</i> Thông báo</a>
</div>
<c:if test="${not empty flash}">
<div role="status" class="alert ${flash.startsWith('Không') ? 'alert-warning' : 'alert-success'}">
<c:out value="${flash}"/>
</div>
</c:if>
<a class="btn btn-sm btn-outline-success" href="${base}?plan=${plan.id}">← Kế hoạch tháng</a>
<c:if test="${role eq 'CAREGIVER' and planner and plan.status eq 'DRAFT'}">
<section class="cg-notice"><i class="bi bi-clipboard-check"></i>
<div><strong>Hoàn thiện đề xuất hoạt động</strong><p>Thêm ảnh minh họa cho buổi này, rồi bổ sung dự toán trong kế hoạch tháng trước khi gửi Manager.</p>
</div><a class="btn btn-outline-success" href="#am-media">Ảnh minh họa</a><a class="btn btn-success" href="${base}?plan=${plan.id}#f5-finance">Thêm dự toán</a><a class="btn btn-outline-success" href="${base}?plan=${plan.id}#am-add-activity">Đề xuất buổi khác</a>
</section>
</c:if>
<nav class="am-mode-nav" data-tabs data-default="information" aria-label="Chi tiết buổi"><a href="#am-information" data-tab="information">Thông tin &amp; thực hiện</a><a href="#am-participants" data-tab="participants">Bệnh nhân</a><a href="#am-media" data-tab="media">Hình ảnh</a>
</nav>
<section id="am-information" data-panel="information" class="card-medical f5-panel">
<h2 class="h5">
<c:out value="${activity.title}"/>
</h2>
<div class="f5-summary">
<div>
<small>Trạng thái</small>
<strong>
<span class="am-status am-status-${activity.status}">${statusLabels[activity.status]}</span>
</strong>
</div>
<div>
<small>Bắt đầu</small>
<strong>
<fmt:formatDate value="${activity.start_time}" pattern="dd/MM/yyyy HH:mm"/>
</strong>
</div>
<div>
<small>Số người tối đa</small>
<strong>
<c:out value="${activity.max_participants}"/>
</strong>
</div>
</div>
<h3 class="h6">Mô tả</h3>
<p class="f5-note">
<c:out value="${activity.description}"/>
</p>
<h3 class="h6">Mục tiêu</h3>
<p class="f5-note">
<c:out value="${activity.objective}"/>
</p>
<h3 class="h6">Dụng cụ</h3>
<p class="f5-note">
<c:out value="${activity.materials}"/>
</p>
<h3 class="h6">Quy trình</h3>
<p class="f5-note">
<c:out value="${activity.procedure_steps}"/>
</p>
<h3 class="h6">An toàn</h3>
<p class="f5-note">
<c:out value="${activity.safety_notes}"/>
</p>
<h3 class="h6">Mức độ nhận thức</h3>
<p class="f5-note">
<c:out value="${activity.target_level}"/>
</p>
<h3 class="h6">Đánh giá</h3>
<p class="f5-note">
<c:out value="${activity.evaluation}"/>
</p>
<c:if test="${planner and plan.status eq 'DRAFT' and activity.status eq 'PLANNED'}">
<details>
<summary>Sửa buổi hoạt động</summary>
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="saveActivity">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<label class="form-label">Tên hoạt động<input class="form-control" name="title" type="text" value="<c:out value="${activity.title}"/>" required maxlength="200">
</label>
<label class="form-label">Loại<select class="form-select" name="type" required>
<option value="MUSIC" ${activity.activity_type eq 'MUSIC' ? 'selected' : ''}>Âm nhạc</option>
<option value="ART" ${activity.activity_type eq 'ART' ? 'selected' : ''}>Hội họa</option>
<option value="MEMORY_GAME" ${activity.activity_type eq 'MEMORY_GAME' ? 'selected' : ''}>Ghi nhớ / nhận diện</option>
<option value="READING" ${activity.activity_type eq 'READING' ? 'selected' : ''}>Đọc sách</option>
<option value="GARDENING" ${activity.activity_type eq 'GARDENING' ? 'selected' : ''}>Làm vườn</option>
<option value="EXERCISE" ${activity.activity_type eq 'EXERCISE' ? 'selected' : ''}>Vận động</option>
<option value="GROUP" ${activity.activity_type eq 'GROUP' ? 'selected' : ''}>Giao tiếp nhóm</option>
<option value="OTHER" ${activity.activity_type eq 'OTHER' ? 'selected' : ''}>Khác</option>
</select>
</label>
<label class="form-label">Mô tả<textarea class="form-control" name="description" rows="3" required >
<c:out value="${activity.description}"/>
</textarea>
</label>
<label class="form-label">Mục tiêu cụ thể<textarea class="form-control" name="objective" rows="3" required >
<c:out value="${activity.objective}"/>
</textarea>
</label>
<label class="form-label">Dụng cụ, vật liệu<textarea class="form-control" name="materials" rows="3" required >
<c:out value="${activity.materials}"/>
</textarea>
</label>
<label class="form-label">Các bước thực hiện<textarea class="form-control" name="steps" rows="3" required >
<c:out value="${activity.procedure_steps}"/>
</textarea>
</label>
<label class="form-label">An toàn / điều chỉnh theo bệnh nhân<textarea class="form-control" name="safety" rows="3" required >
<c:out value="${activity.safety_notes}"/>
</textarea>
</label>
<label class="form-label">Nhóm mức độ nhận thức<select class="form-select" name="target" required>
<option value="ALL" ${activity.target_level eq 'ALL' ? 'selected' : ''}>Mọi mức độ (cần cá thể hóa)</option>
<option value="MILD" ${activity.target_level eq 'MILD' ? 'selected' : ''}>Nhẹ</option>
<option value="MODERATE" ${activity.target_level eq 'MODERATE' ? 'selected' : ''}>Trung bình</option>
<option value="SEVERE" ${activity.target_level eq 'SEVERE' ? 'selected' : ''}>Nặng</option>
</select>
</label>
<c:if test="${empty rooms}">
<div class="alert alert-warning">Chưa có phòng khả dụng. Vui lòng liên hệ quản lý để mở phòng hoạt động hoặc phục hồi chức năng.</div>
</c:if>
<label class="form-label">Phòng<select class="form-select" name="room" required>
<c:forEach var="r" items="${rooms}">
<option value="${r.id}" ${activity.room_id eq r.id ? 'selected' : ''}>
<c:out value="${r.room_code}"/> — <c:out value="${r.name}"/> (<c:out value="${r.capacity}"/> người)</option>
</c:forEach>
</select>
</label>
<label class="form-label">Số người tối đa<input class="form-control" name="capacity" type="number" value="${activity.max_participants}" required min="1" max="65535">
</label>
<label class="form-label">Bắt đầu<input class="form-control" name="start" type="datetime-local" value="${startInput}" required >
</label>
<label class="form-label">Kết thúc<input class="form-control" name="end" type="datetime-local" value="${endInput}" required >
</label>
<button type="submit" class="btn btn-success">Cập nhật</button>
</form>
</details>
</c:if>
<c:if test="${activity.status eq 'PLANNED' and ((planner and plan.status eq 'DRAFT') or (owner and plan.status eq 'APPROVED'))}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="cancel">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<label class="form-label">Lý do hủy<textarea class="form-control" name="note" rows="3" required >
</textarea>
</label>
<button type="submit" class="btn btn-outline-danger">Hủy buổi</button>
</form>
</c:if>
<c:if test="${executor and plan.status eq 'APPROVED' and activity.status eq 'PLANNED'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="start">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<button type="submit" class="btn btn-success">Bắt đầu hoạt động</button>
</form>
</c:if>
<c:if test="${executor and plan.status eq 'APPROVED' and activity.status eq 'ONGOING'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="finish">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<button type="submit" class="btn btn-success">Hoàn thành hoạt động</button>
</form>
</c:if>
<c:if test="${executor and plan.status eq 'APPROVED' and activity.status eq 'DONE'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="evaluate">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<label class="form-label">Đánh giá buổi, đề xuất cải thiện<textarea class="form-control" name="note" rows="3" required >
<c:out value="${activity.evaluation}"/>
</textarea>
</label>
<button type="submit" class="btn btn-success">Lưu đánh giá</button>
</form>
</c:if>
</section>
<section id="am-media" data-panel="media" class="card-medical f5-panel">
<h2 class="h5">Ảnh minh họa &amp; ảnh tham gia</h2>
<div class="f5-gallery">
<c:forEach var="im" items="${media}">
<article class="f5-photo">
<img loading="lazy" alt="Ảnh hoạt động" src="${pageContext.request.contextPath}/activities/file?kind=photo&amp;id=${im.id}">
<p>
<c:out value="${im.caption}"/>
</p>
<small>
<c:out value="${im.kind}"/> · <span class="am-status am-status-${im.status}"><c:out value="${not empty statusLabels[im.status] ? statusLabels[im.status] : im.status}"/></span>
</small>
<c:if test="${planner and plan.status eq 'DRAFT' and im.kind eq 'ILLUSTRATION'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<input type="hidden" name="action" value="removeIllustration">
<input type="hidden" name="media" value="${im.id}">
<button class="btn btn-outline-danger btn-sm">Bỏ ảnh minh họa</button>
</form>
</c:if>
<c:if test="${owner and im.kind eq 'PATIENT_PHOTO' and plan.status eq 'APPROVED' and im.status eq 'PENDING'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="reviewPhoto">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<input type="hidden" name="media" value="${im.id}">
<label class="form-label">Duyệt chia sẻ<select class="form-select" name="decision" required>
<option value="APPROVED" >Cho phép gia đình xem</option>
<option value="REJECTED" >Từ chối</option>
</select>
</label>
<label class="form-label">Lý do duyệt / từ chối / thu hồi<textarea name="note" class="form-control" maxlength="2000" required rows="2"></textarea></label>
<button type="submit" class="btn btn-success">Lưu</button>
</form>
</c:if>
<c:if test="${owner and im.status eq 'APPROVED'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="reviewPhoto">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<input type="hidden" name="media" value="${im.id}">
<input type="hidden" name="decision" value="REVOKED">
<label class="form-label">Lý do duyệt / từ chối / thu hồi<textarea name="note" class="form-control" maxlength="2000" required rows="2"></textarea></label>
<button type="submit" class="btn btn-outline-danger btn-sm">Thu hồi quyền xem</button>
</form>
</c:if>
</article>
</c:forEach>
</div>
<c:if test="${empty media}">
<p class="text-muted">Chưa có ảnh.</p>
</c:if>
<c:if test="${planner and plan.status eq 'DRAFT'}">
<form method="post" action="${base}" enctype="multipart/form-data" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="uploadPhoto">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<label class="form-label">Chú thích minh họa<input class="form-control" name="caption" type="text" required maxlength="250">
</label>
<label class="form-label">Ảnh minh họa JPEG/PNG ≤ 5 MB<input class="form-control" name="file" type="file" required accept="image/jpeg,image/png">
</label>
<button type="submit" class="btn btn-success">Thêm ảnh minh họa</button>
</form>
</c:if>
</section>
<c:if test="${role eq 'MANAGER' or role eq 'CAREGIVER'}">
<section id="am-participants" data-panel="participants" class="card-medical f5-panel">
<h2 class="h5">Danh sách bệnh nhân</h2>
<c:if test="${empty participants}">
<p class="text-muted">Chưa có bệnh nhân tham gia.</p>
</c:if>
<c:forEach var="ap" items="${participants}">
<article class="f5-subpanel">
<h3 class="h6">
<c:out value="${ap.patient_code}"/> — <c:out value="${ap.full_name}"/>
</h3>
<p>Mức độ: <c:out value="${ap.cognitive_level}"/> / Vận động: <c:out value="${ap.mobility_level}"/> / Nguy cơ ngã: <c:out value="${ap.fall_risk}"/>
</p>
<p class="small text-muted">Nếu nhận thấy biểu hiện mới hoặc giảm trí nhớ đột ngột, báo bác sĩ ngay; không tự chẩn đoán.</p>
<p>Điểm danh: <c:out value="${ap.attendance}"/> · Tham gia: <c:out value="${ap.participation_level}"/> · Quan sát: <c:out value="${ap.memory_observation}"/>
</p>
<p>Ghi chú: <c:out value="${ap.caregiver_note}"/>
</p>
<p>Lưu ý bác sĩ trước buổi: <c:out value="${ap.doctor_guidance}"/>
</p>
<p>Phản hồi bác sĩ: <c:out value="${ap.doctor_note}"/>
</p>
<c:if test="${owner and activity.status eq 'PLANNED' and plan.status eq 'APPROVED'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="unenroll">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<input type="hidden" name="patient" value="${ap.patient_id}">
<button type="submit" class="btn btn-outline-danger btn-sm">Bỏ đăng ký</button>
</form>
</c:if>
<c:if test="${executor and plan.status eq 'APPROVED' and activity.status eq 'ONGOING'}">
<details>
<summary>Ghi nhận bệnh nhân</summary>
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="record">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<input type="hidden" name="participation" value="${ap.id}">
<label class="form-label">Điểm danh<select class="form-select" name="attendance" required>
<option value="ATTENDED" ${ap.attendance eq 'ATTENDED' ? 'selected' : ''}>Có tham gia</option>
<option value="ABSENT" ${ap.attendance eq 'ABSENT' ? 'selected' : ''}>Vắng</option>
</select>
</label>
<label class="form-label">Mức độ tham gia<select class="form-select" name="level" required>
<option value="NONE" ${ap.participation_level eq 'NONE' ? 'selected' : ''}>Không tham gia</option>
<option value="LOW" ${ap.participation_level eq 'LOW' ? 'selected' : ''}>Thấp</option>
<option value="MEDIUM" ${ap.participation_level eq 'MEDIUM' ? 'selected' : ''}>Trung bình</option>
<option value="HIGH" ${ap.participation_level eq 'HIGH' ? 'selected' : ''}>Cao</option>
</select>
</label>
<label class="form-label">Phản ứng<input class="form-control" name="reaction" type="text" value="<c:out value="${ap.reaction}"/>" maxlength="255">
</label>
<label class="form-label">Ghi chú cho Doctor<textarea class="form-control" name="note" rows="3" required >
<c:out value="${ap.caregiver_note}"/>
</textarea>
</label>
<label class="form-label">Quan sát trí nhớ (không phải chẩn đoán)<select class="form-select" name="memory" required>
<option value="NOT_ASSESSED" ${ap.memory_observation eq 'NOT_ASSESSED' ? 'selected' : ''}>Không đánh giá</option>
<option value="UNCHANGED" ${ap.memory_observation eq 'UNCHANGED' ? 'selected' : ''}>Không thấy thay đổi</option>
<option value="CONCERN" ${ap.memory_observation eq 'CONCERN' ? 'selected' : ''}>Có dấu hiệu cần xem xét</option>
<option value="POSITIVE" ${ap.memory_observation eq 'POSITIVE' ? 'selected' : ''}>Phản ứng tích cực</option>
</select>
</label>
<button type="submit" class="btn btn-success">Lưu kết quả</button>
</form>
</details>
</c:if>
<c:if test="${executor and plan.status eq 'APPROVED' and ap.attendance eq 'ATTENDED' and (activity.status eq 'ONGOING' or activity.status eq 'DONE')}">
<details>
<summary>Thêm ảnh cho gia đình</summary>
<form method="post" action="${base}" enctype="multipart/form-data" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="uploadPhoto">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<input type="hidden" name="participation" value="${ap.id}">
<label class="form-label">Chú thích ảnh riêng<input class="form-control" name="caption" type="text" required maxlength="250">
</label>
<label class="form-label">JPEG/PNG ≤ 5 MB<input class="form-control" name="file" type="file" required accept="image/jpeg,image/png">
</label>
<label class="form-check">
<input type="checkbox" name="consent" value="yes" required class="form-check-input"> Đã có đồng ý hợp lệ cho việc chia sẻ ảnh riêng của bệnh nhân này với gia đình, không có người khác trong ảnh.</label>
<button type="submit" class="btn btn-success">Gửi ảnh chờ duyệt</button>
</form>
</details>
</c:if>
</article>
</c:forEach>
<c:if test="${owner and activity.status eq 'PLANNED' and plan.status eq 'APPROVED' and not empty patients}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="enroll">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="activity" value="${activity.id}">
<label class="form-label">Bệnh nhân (đã tiếp nhận)<select class="form-select" name="patient" required>
<c:forEach var="pt" items="${patients}">
<option value="${pt.id}" >
<c:out value="${pt.patient_code}"/> — <c:out value="${pt.full_name}"/> / <c:out value="${pt.cognitive_level}"/> / nguy cơ ngã <c:out value="${pt.fall_risk}"/>
</option>
</c:forEach>
</select>
</label>
<button type="submit" class="btn btn-success">Thêm bệnh nhân</button>
</form>
</c:if>
</section>
</c:if>
<script src="${pageContext.request.contextPath}/assets/js/activity-management.js" defer></script>
</main>
</div>
<jsp:include page="/views/common/footer.jsp" />
