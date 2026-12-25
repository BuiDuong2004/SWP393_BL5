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
<c:if test="${not roomsAvailable}">
<div class="alert alert-warning" role="status">Chưa có phòng hoạt động hoặc phục hồi chức năng đang mở. <a href="${pageContext.request.contextPath}/manager/facility">Quản lý phòng</a>
</div>
</c:if>
<div class="f5-heading">
<div>
<div class="f5-eyebrow">CHĂM SÓC / HOẠT ĐỘNG NHẬN THỨC</div>
<h1 class="am-title">
<c:out value="${pageTitle}" />
</h1>
<p class="am-subtitle">Lập kế hoạch, theo dõi và tổ chức các hoạt động chăm sóc theo tháng.</p>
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
<nav class="am-mode-nav" aria-label="Chức năng hoạt động">
<a class="${listMode eq 'all' ? 'active' : ''}" href="${base}?month=${month}"><i class="bi bi-grid"></i> Tổng quan</a>
<c:choose><c:when test="${role eq 'MANAGER'}"><a class="${listMode eq 'review' ? 'active' : ''}" href="${base}?month=${month}&amp;mode=review">Chờ duyệt</a><a class="${listMode eq 'finance' ? 'active' : ''}" href="${base}?month=${month}&amp;mode=finance">Ngân sách &amp; hóa đơn</a><a class="${listMode eq 'report' ? 'active' : ''}" href="${base}?month=${month}&amp;mode=report">Báo cáo tháng</a></c:when><c:otherwise><a class="${listMode eq 'assigned' ? 'active' : ''}" href="${base}?month=${month}&amp;mode=assigned">Hoạt động được giao</a></c:otherwise>
</c:choose>
</nav>
<form method="get" action="${base}" class="f5-month am-month">
<input type="hidden" name="mode" value="${listMode}">
<label class="form-label">Tháng <input type="month" name="month" class="form-control" value="${month}" required>
</label>
<button class="btn btn-success">Xem tháng</button>
<c:if test="${role eq 'CAREGIVER' and listMode eq 'all' and empty plans and canCreatePlan}"><a class="btn btn-success ms-auto" href="#am-new-plan"><i class="bi bi-plus-lg"></i> Lập kế hoạch mới</a>
</c:if>
<c:forEach var="p" items="${plans}">
<c:if test="${listMode eq 'all'}"><a class="btn btn-success ms-auto" href="${base}?plan=${p.id}${role eq 'CAREGIVER' and p.status eq 'DRAFT' ? '#am-add-activity' : ''}"><i class="bi ${role eq 'CAREGIVER' and p.status eq 'DRAFT' ? 'bi-plus-lg' : 'bi-calendar-check'}"></i> ${role eq 'CAREGIVER' and p.status eq 'DRAFT' ? 'Tạo hoạt động' : role eq 'MANAGER' and p.status eq 'SUBMITTED' ? 'Xem và duyệt kế hoạch' : 'Mở kế hoạch tháng'}</a>
</c:if>
</c:forEach>
</form>
<c:set var="metricActivities" value="${monthActivities}"/>
<%@ include file="_metrics.jspf" %>
<c:if test="${role eq 'MANAGER' and listMode eq 'all'}">
<c:set var="waitPlan" value="${0}"/><c:set var="totalLimit" value="${0}"/><c:set var="totalEstimate" value="${0}"/><c:set var="totalApproved" value="${0}"/>
<c:forEach var="p" items="${plans}">
<c:if test="${p.status eq 'SUBMITTED'}"><c:set var="waitPlan" value="${waitPlan+1}"/>
</c:if><c:set var="totalLimit" value="${totalLimit+p.budget_limit}"/><c:set var="totalEstimate" value="${totalEstimate+p.estimated}"/><c:set var="totalApproved" value="${totalApproved+p.spent}"/>
</c:forEach>
<div class="am-management-strip"><a href="${base}?month=${month}&amp;mode=review"><i class="bi bi-clipboard-check"></i>
<div><small>Kế hoạch chờ duyệt</small><strong>${waitPlan}</strong>
</div><i class="bi bi-chevron-right"></i></a><a href="${base}?month=${month}&amp;mode=finance"><i class="bi bi-wallet2"></i>
<div><small>Chi đã duyệt / Trần ngân sách</small><strong><fmt:formatNumber value="${totalApproved}" maxFractionDigits="0"/> / <fmt:formatNumber value="${totalLimit}" maxFractionDigits="0"/> ₫</strong><small>Dự toán: <fmt:formatNumber value="${totalEstimate}" maxFractionDigits="0"/> ₫</small>
</div><i class="bi bi-chevron-right"></i></a><a href="${base}?month=${month}&amp;mode=report"><i class="bi bi-bar-chart"></i>
<div><small>Báo cáo tháng</small><strong>Xem tổng hợp</strong>
</div><i class="bi bi-chevron-right"></i></a>
</div>
</c:if>
<c:if test="${listMode eq 'all' or listMode eq 'assigned'}">
<section class="card-medical f5-panel am-board-panel"><c:set var="boardActivities" value="${monthActivities}"/><%@ include file="_activity_board.jspf" %>
</section>
</c:if>
<section class="card-medical f5-panel">
<div class="am-section-head">
<div>
<h2>Kế hoạch tháng ${month}</h2><p>Trạng thái phê duyệt, người phụ trách và ngân sách.</p>
</div>
</div>
<c:if test="${empty plans}">
<p class="text-muted">Không có kế hoạch phù hợp trong tháng này.</p>
</c:if>
<div class="table-responsive">
<table class="table table-medical align-middle">
<thead>
<tr>
<th>Tên kế hoạch</th>
<th>Quản lý</th>
<th>Người phụ trách</th>
<th>Trạng thái</th>
<th class="am-nowrap">Ngân sách</th>
<th class="am-nowrap">Dự toán</th>
<th class="am-nowrap">Chi đã duyệt</th>
<th>
</th>
</tr>
</thead>
<tbody>
<c:forEach var="p" items="${plans}">
<tr>
<td>
<c:out value="${p.title}"/>
</td>
<td>
<c:out value="${p.manager_name}"/>
</td>
<td>
<c:out value="${p.coordinator_name}"/>
</td>
<td>
<span class="am-status am-status-${p.status}">${statusLabels[p.status]}</span>
</td>
<td class="am-money">
<fmt:formatNumber value="${p.budget_limit}" maxFractionDigits="0"/> ₫</td>
<td class="am-money">
<fmt:formatNumber value="${p.estimated}" maxFractionDigits="0"/> ₫</td>
<td class="am-money">
<fmt:formatNumber value="${p.spent}" maxFractionDigits="0"/> ₫</td>
<td>
<c:choose>
<c:when test="${listMode eq 'report'}"><a class="btn btn-sm btn-outline-success am-nowrap" href="${base}?plan=${p.id}&amp;mode=report">Mở báo cáo</a></c:when>
<c:when test="${listMode eq 'finance'}"><a class="btn btn-sm btn-outline-success am-nowrap" href="${base}?plan=${p.id}&amp;mode=finance#f5-finance">Ngân sách &amp; hóa đơn</a></c:when>
<c:when test="${listMode eq 'review'}"><a class="btn btn-sm btn-outline-success am-nowrap" href="${base}?plan=${p.id}&amp;mode=review">Xem và duyệt</a></c:when>
<c:when test="${listMode eq 'assigned'}"><a class="btn btn-sm btn-outline-success am-nowrap" href="${base}?plan=${p.id}&amp;mode=assigned#f5-schedule">Mở lịch</a></c:when>
<c:otherwise><a class="btn btn-sm btn-outline-success am-nowrap" href="${base}?plan=${p.id}">Chi tiết</a></c:otherwise>
</c:choose>
</td>
</tr>
</c:forEach>
</tbody>
</table>
</div>
</section>
<c:if test="${role eq 'CAREGIVER' and listMode eq 'all' and not empty plans}">
<div class="am-info"><i class="bi bi-info-circle"></i> Mỗi tháng có một kế hoạch. Mở chi tiết để bổ sung hoạt động khi còn là bản nháp; chọn tháng tiếp theo để lập kế hoạch mới.</div>
</c:if>
<c:if test="${role eq 'CAREGIVER' and listMode eq 'all' and empty plans and canCreatePlan}">
<section id="am-new-plan" class="card-medical f5-panel">
<div class="am-section-head">
<div>
<h2>Lập kế hoạch mới</h2><p>Nhập mục tiêu và dự kiến ngân sách tháng.</p>
</div>
</div>
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="createPlan">
<label class="form-label">Tên kế hoạch<input class="form-control" name="title" type="text" required maxlength="200">
</label>
<label class="form-label">Mục tiêu tháng<textarea class="form-control" name="objectives" rows="3" required maxlength="4000">
</textarea>
</label>
<label class="form-label">Trần ngân sách (VND)<input class="form-control" name="budgetLimit" type="number" required min="1" max="1000000000000" step="1">
</label>
<p class="am-info">Hệ thống tự phân công Manager tiếp nhận kế hoạch.</p>
<button type="submit" class="btn btn-success">Tạo bản nháp</button>
</form>
</section>
</c:if>
<c:if test="${role eq 'MANAGER' and not empty legacy}">
<section class="card-medical f5-panel">
<h2 class="h5">Hoạt động cũ chưa thuộc kế hoạch tháng (chỉ xem)</h2>
<div class="table-responsive">
<table class="table table-medical align-middle">
<thead>
<tr>
<th>Hoạt động</th>
<th>Bắt đầu</th>
<th>Kết thúc</th>
<th>Trạng thái</th>
</tr>
</thead>
<tbody>
<c:forEach var="a" items="${legacy}">
<tr>
<td>
<c:out value="${a.title}"/>
</td>
<td>
<c:out value="${a.start_time}"/>
</td>
<td>
<c:out value="${a.end_time}"/>
</td>
<td>
<span class="am-status am-status-${a.status}"><c:out value="${not empty statusLabels[a.status] ? statusLabels[a.status] : a.status}"/></span>
</td>
</tr>
</c:forEach>
</tbody>
</table>
</div>
</section>
</c:if>
<script src="${pageContext.request.contextPath}/assets/js/activity-management.js" defer></script>
</main>
</div>
<jsp:include page="/views/common/footer.jsp" />
