<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/views/common/header.jsp">
<jsp:param name="pageTitle" value="${pageTitle}" />
</jsp:include>
<link href="${pageContext.request.contextPath}/assets/css/activity-management.css" rel="stylesheet">
<div class="d-flex dscc-layout">
<jsp:include page="/views/common/sidebar.jsp">
<jsp:param name="activeMenu" value="${activeMenu}" />
</jsp:include>
<main class="flex-grow-1 p-3 p-lg-4 dscc-main bp06 am-workspace">
<div class="f5-heading">
<div>
<div class="f5-eyebrow">CHĂM SÓC / HOẠT ĐỘNG NHẬN THỨC</div>
<h1 class="am-title">
<c:out value="${pageTitle}" />
</h1>
<p class="am-subtitle">Tổng hợp tiến độ hoạt động, lượt tham gia và ngân sách.</p>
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
<a class="btn btn-sm btn-outline-success" href="${base}?plan=${plan.id}">← Kế hoạch tháng</a> <button class="btn btn-outline-success" type="button" onclick="window.print()">In / Lưu PDF</button>
<section class="card-medical f5-panel">
<h2 class="h5">Báo cáo tháng <c:out value="${month}"/>
</h2>
<div class="f5-summary">
<div>
<small>Tháng</small>
<strong>
<c:out value="${month}"/>
</strong>
</div>
<div>
<small>Trạng thái</small>
<strong>
<span class="am-status am-status-${plan.status}">${statusLabels[plan.status]}</span>
</strong>
</div>
<div>
<small>Ngân sách được đề xuất</small>
<strong>
<fmt:formatNumber value="${plan.budget_limit}" maxFractionDigits="0"/> ₫</strong>
</div>
</div>
<h2 class="h4">
<c:out value="${plan.title}"/>
</h2>
<p class="f5-note">
<c:out value="${plan.objectives}"/>
</p>
<c:set var="totalExpected" value="${0}"/>
<c:set var="totalSpent" value="${0}"/>
<c:set var="totalEnrolled" value="${0}"/>
<c:set var="totalAttended" value="${0}"/>
<c:set var="totalDone" value="${0}"/>
<c:forEach var="rr" items="${report}">
<c:set var="totalExpected" value="${totalExpected + rr.estimated}"/>
<c:set var="totalSpent" value="${totalSpent + rr.spent}"/>
<c:set var="totalEnrolled" value="${totalEnrolled + rr.enrolled}"/>
<c:set var="totalAttended" value="${totalAttended + rr.attended}"/>
<c:if test="${rr.status eq 'DONE'}">
<c:set var="totalDone" value="${totalDone + 1}"/>
</c:if>
</c:forEach>
<div class="f5-summary">
<div>
<small>Đã hoàn thành</small>
<strong>
<c:out value="${totalDone}"/>
</strong>
</div>
<div>
<small>Lượt tham gia / đăng ký</small>
<strong>
<c:out value="${totalAttended}"/>/<c:out value="${totalEnrolled}"/>
</strong>
</div>
<div>
<small>Tổng dự toán</small>
<strong>
<fmt:formatNumber value="${totalExpected}" maxFractionDigits="0"/> ₫</strong>
</div>
<div>
<small>Chi được duyệt</small>
<strong>
<fmt:formatNumber value="${totalSpent}" maxFractionDigits="0"/> ₫</strong>
</div>
<div>
<small>Còn lại so với trần</small>
<strong>
<fmt:formatNumber value="${plan.budget_limit - totalSpent}" maxFractionDigits="0"/> ₫</strong>
</div>
</div>
<div class="table-responsive">
<table class="table table-medical align-middle">
<thead>
<tr>
<th>Hoạt động</th>
<th>Trạng thái</th>
<th>Đăng ký</th>
<th>Có mặt</th>
<th>Vắng</th>
<th>Cần bác sĩ xem xét</th>
<th>Chưa được xem xét</th>
<th>Dự toán</th>
<th>Chi duyệt</th>
<th>Đánh giá</th>
</tr>
</thead>
<tbody>
<c:forEach var="rr" items="${report}">
<tr>
<td>
<c:out value="${rr.title}"/>
</td>
<td>
<span class="am-status am-status-${rr.status}"><c:out value="${not empty statusLabels[rr.status] ? statusLabels[rr.status] : rr.status}"/></span>
</td>
<td>
<c:out value="${rr.enrolled}"/>
</td>
<td>
<c:out value="${rr.attended}"/>
</td>
<td>
<c:out value="${rr.absent}"/>
</td>
<td>
<c:out value="${rr.concern}"/>
</td>
<td>
<c:out value="${rr.unreviewed}"/>
</td>
<td>
<fmt:formatNumber value="${rr.estimated}" maxFractionDigits="0"/> ₫</td>
<td>
<fmt:formatNumber value="${rr.spent}" maxFractionDigits="0"/> ₫</td>
<td>
<c:out value="${rr.evaluation}"/>
</td>
</tr>
</c:forEach>
</tbody>
</table>
</div>
</section>
<section class="card-medical f5-panel">
<h2 class="h5">Danh sách chứng từ</h2>
<div class="table-responsive">
<table class="table table-medical align-middle">
<thead>
<tr>
<th>Số hóa đơn</th>
<th>NCC</th>
<th>Ngày</th>
<th>Số tiền</th>
<th>Trạng thái</th>
</tr>
</thead>
<tbody>
<c:forEach var="i" items="${invoices}">
<tr>
<td>
<c:out value="${i.invoice_no}"/>
</td>
<td>
<c:out value="${i.vendor}"/>
</td>
<td>
<c:out value="${i.invoice_date}"/>
</td>
<td>
<fmt:formatNumber value="${i.amount}" maxFractionDigits="0"/> ₫</td>
<td>
<span class="am-status am-status-${i.status}"><c:out value="${not empty statusLabels[i.status] ? statusLabels[i.status] : i.status}"/></span>
</td>
</tr>
</c:forEach>
</tbody>
</table>
</div>
</section>
<script src="${pageContext.request.contextPath}/assets/js/activity-management.js" defer></script>
</main>
</div>
<jsp:include page="/views/common/footer.jsp" />
