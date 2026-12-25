<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/views/common/header.jsp">
<jsp:param name="pageTitle" value="${pageTitle}" />
</jsp:include>
<link href="${pageContext.request.contextPath}/assets/css/activity-management.css" rel="stylesheet">
<div class="d-flex dscc-layout">
<jsp:include page="/views/common/sidebar.jsp">
<jsp:param name="activeMenu" value="${activeMenu}" />
</jsp:include>
<main class="flex-grow-1 p-3 p-lg-4 dscc-main bp06">
<div class="f5-heading">
<div>
<div class="f5-eyebrow">ELDERLINK / HOẠT ĐỘNG &amp; AN TOÀN</div>
<h1 class="h3 fw-bold">
<c:out value="${pageTitle}" />
</h1>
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
<form method="get" action="${base}" class="f5-month">
<label class="form-label">Tháng <input type="month" name="month" class="form-control" value="${month}" required>
</label>
<button class="btn btn-bm-primary">Xem tháng</button>
</form>
<section class="card-medical f5-panel">
<h2 class="h5">Hướng dẫn gợi ý (không thay thế đánh giá của bác sĩ)</h2>
<p>Nên cá thể hóa theo sở thích, khả năng, nguy cơ và mức hỗ trợ. Nhẹ/trung bình: nhận diện hình ảnh quen thuộc, trò chuyện hồi tưởng, âm nhạc và hoạt động nhóm phù hợp. Mức nặng: hoạt động ngắn, đơn giản, có hỗ trợ như nghe nhạc quen thuộc. Nếu có biểu hiện mới hoặc giảm đột ngột, báo bác sĩ để đánh giá; không tự kết luận sa sút trí tuệ tiến triển.</p>
<p>
<a href="https://www.nice.org.uk/guidance/ng97/chapter/Recommendations" rel="noopener noreferrer" target="_blank">NICE NG97</a> · <a href="https://www.nia.nih.gov/health/alzheimers-caregiving/activities-do-family-member-or-friend-who-has-alzheimers-disease" rel="noopener noreferrer" target="_blank">NIA: điều chỉnh hoạt động</a>
</p>
</section>
<section class="card-medical f5-panel">
<h2 class="h5">Ghi chú bệnh nhân được phân công</h2>
<c:if test="${empty notes}">
<p class="text-muted">Chưa có kết quả hoặc chưa được phân công bệnh nhân.</p>
</c:if>
<c:forEach var="ap" items="${notes}">
<article class="f5-subpanel">
<h3 class="h6">
<c:out value="${ap.full_name}"/> · <c:out value="${ap.title}"/>
</h3>
<p>
<c:out value="${ap.start_time}"/> · <c:out value="${ap.cognitive_level}"/> · <c:out value="${ap.attendance}"/> · <c:out value="${ap.participation_level}"/>
</p>
<p>Quan sát trí nhớ: <strong>
<c:out value="${ap.memory_observation}"/>
</strong>
</p>
<p class="f5-note">
<c:out value="${ap.caregiver_note}"/>
</p>
<p>Phản ứng: <c:out value="${ap.reaction}"/>
</p>
<p>Hướng dẫn trước buổi: <c:out value="${ap.doctor_guidance}"/>
</p>
<c:if test="${ap.activity_status eq 'PLANNED'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="doctorGuidance">
<input type="hidden" name="participation" value="${ap.id}">
<label class="form-label">Lưu ý trước buổi / mức hỗ trợ / hoạt động phù hợp<textarea class="form-control" name="note" rows="3" required >
<c:out value="${ap.doctor_guidance}"/>
</textarea>
</label>
<button type="submit" class="btn btn-success">Lưu hướng dẫn</button>
</form>
</c:if>
<c:if test="${not empty ap.recorded_at and ap.activity_status eq 'DONE'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="doctorReview">
<input type="hidden" name="participation" value="${ap.id}">
<label class="form-label">Nhận xét chuyên môn / đề xuất hoạt động phù hợp<textarea class="form-control" name="note" rows="3" required >
<c:out value="${ap.doctor_note}"/>
</textarea>
</label>
<button type="submit" class="btn btn-success">Lưu nhận xét</button>
</form>
</c:if>
</article>
</c:forEach>
</section>
</main>
</div>
<jsp:include page="/views/common/footer.jsp" />
