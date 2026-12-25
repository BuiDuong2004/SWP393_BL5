<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="${pageTitle}"/></jsp:include>
<link href="${pageContext.request.contextPath}/assets/css/activity-management.css" rel="stylesheet">
<link href="${pageContext.request.contextPath}/assets/css/caregiver-activities.css" rel="stylesheet">
<div class="d-flex dscc-layout">
<jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="${activeMenu}"/></jsp:include>
<main class="flex-grow-1 dscc-main bp06 am-workspace cg-workspace">
<c:if test="${not roomsAvailable}">
<div class="alert alert-warning" role="status">Chưa có phòng hoạt động hoặc phục hồi chức năng đang mở. Bạn vẫn có thể lập bản nháp. Hãy liên hệ quản lý để bố trí phòng trước khi thêm buổi.</div>
</c:if>
<c:set var="assignedView" value="${listMode eq 'assigned'}"/>
<c:set var="selectedPlan" value="${empty plans ? null : plans[0]}"/>
<c:set var="myDraft" value="${not empty selectedPlan and selectedPlan.status eq 'DRAFT' and selectedPlan.created_by_staff_id eq staffId}"/>
<div class="cg-heading">
<div><span class="cg-kicker">CHƯƠNG TRÌNH CHĂM SÓC / CAREGIVER</span>
<h1>${assignedView ? 'Hoạt động được giao' : 'Đề xuất hoạt động'}</h1><p>${assignedView ? 'Theo dõi lịch tổ chức, điểm danh và kết quả của các buổi được phân công.' : 'Xây dựng kế hoạch, chuẩn bị nội dung và trình quản lý phê duyệt.'}</p>
</div>
<div class="am-actions"><a class="btn btn-outline-success" href="${pageContext.request.contextPath}/activities/notifications"><i class="bi bi-bell"></i> Thông báo</a>
<c:if test="${not assignedView}">
<c:choose><c:when test="${myDraft}"><a class="btn btn-success" href="${base}?plan=${selectedPlan.id}#am-add-activity"><i class="bi bi-plus-lg"></i> Đề xuất hoạt động</a></c:when><c:when test="${canCreatePlan and hasActiveManager}"><a class="btn btn-success" href="#cg-create"><i class="bi bi-plus-lg"></i> Đề xuất kế hoạch</a></c:when><c:otherwise><a class="btn btn-success" href="${base}?month=${nextMonth}"><i class="bi bi-calendar-plus"></i> Lập kế hoạch tháng sau</a></c:otherwise>
</c:choose>
</c:if>
</div>
</div>
<c:if test="${not empty flash}">
<div role="status" class="alert ${flash.startsWith('Không') ? 'alert-warning' : 'alert-success'}"><c:out value="${flash}"/>
</div>
</c:if>
<nav class="am-mode-nav" aria-label="Không gian Caregiver"><a class="${not assignedView ? 'active' : ''}" href="${base}?month=${month}"><i class="bi bi-pencil-square"></i> Đề xuất &amp; kế hoạch</a><a class="${assignedView ? 'active' : ''}" href="${base}?month=${month}&amp;mode=assigned"><i class="bi bi-calendar-check"></i> Hoạt động được giao</a>
</nav>
<div class="cg-monthbar">
<div class="cg-monthlinks"><a class="btn btn-outline-success" aria-label="Tháng trước" href="${base}?month=${previousMonth}&amp;mode=${listMode}"><i class="bi bi-chevron-left"></i></a><strong>Tháng ${fn:substring(month,5,7)}/${fn:substring(month,0,4)}</strong><a class="btn btn-outline-success" aria-label="Tháng sau" href="${base}?month=${nextMonth}&amp;mode=${listMode}"><i class="bi bi-chevron-right"></i></a><a class="btn btn-sm btn-outline-success" href="${base}?month=${currentMonth}&amp;mode=${listMode}">Tháng hiện tại</a>
</div>
<form method="get" action="${base}" class="cg-monthform">
<input type="hidden" name="mode" value="${listMode}">
<label for="cg-month" class="visually-hidden">Chọn tháng</label>
<input id="cg-month" type="month" name="month" class="form-control" value="${month}" required>
<button class="btn btn-success">Xem tháng</button>
</form>
</div>
<c:if test="${not assignedView}">
<section class="cg-process" aria-label="Quy trình đề xuất">
<div><span>01</span>
<div><strong>Lập kế hoạch</strong><small>Mục tiêu &amp; ngân sách</small>
</div>
</div>
<div><span>02</span>
<div><strong>Chuẩn bị hoạt động</strong><small>Nội dung, ảnh &amp; dự toán</small>
</div>
</div>
<div><span>03</span>
<div><strong>Gửi Manager duyệt</strong><small>Chờ quyết định</small>
</div>
</div>
<div><span>04</span>
<div><strong>Tổ chức thực hiện</strong><small>Điểm danh &amp; đánh giá</small>
</div>
</div>
</section>
<c:choose>
<c:when test="${not empty selectedPlan}">
<section class="cg-plan-card">
<div class="cg-plan-main">
<div class="cg-plan-icon"><i class="bi bi-calendar2-week"></i>
</div>
<div>
<div class="cg-kicker">KẾ HOẠCH THÁNG</div>
<h2><c:out value="${selectedPlan.title}"/></h2><p>Quản lý được phân công: <c:out value="${selectedPlan.manager_name}"/> · Phụ trách: <c:out value="${selectedPlan.coordinator_name}"/></p>
</div><span class="am-status am-status-${selectedPlan.status}"><c:out value="${statusLabels[selectedPlan.status]}"/></span>
</div>
<div class="cg-finance">
<div><small>Ngân sách đề xuất</small><strong><fmt:formatNumber value="${selectedPlan.budget_limit}" maxFractionDigits="0"/> ₫</strong>
</div>
<div><small>Tổng dự toán</small><strong><fmt:formatNumber value="${selectedPlan.estimated}" maxFractionDigits="0"/> ₫</strong>
</div>
<div><small>Chi phí đã duyệt</small><strong><fmt:formatNumber value="${selectedPlan.spent}" maxFractionDigits="0"/> ₫</strong>
</div>
</div>
<div class="cg-plan-bottom">
<div>
<c:choose><c:when test="${myDraft}"><strong>Bạn đang chuẩn bị bản nháp.</strong><p>Thêm các buổi, ảnh minh họa và dự toán rồi gửi quản lý.</p></c:when><c:when test="${selectedPlan.status eq 'SUBMITTED'}"><strong>Đang chờ Manager phản hồi.</strong><p>Không thể sửa trong lúc chờ duyệt.</p></c:when><c:when test="${selectedPlan.status eq 'REJECTED'}"><strong>Kế hoạch cần điều chỉnh.</strong><p>Mở chi tiết để xem phản hồi, mở lại bản nháp và gửi duyệt lại.</p></c:when><c:otherwise><strong>Tháng này đã có kế hoạch ${selectedPlan.status eq 'CLOSED' ? 'đóng' : 'được duyệt'}.</strong><p>Không thể thêm buổi vào kế hoạch đã duyệt. Chọn tháng khác để đề xuất mới.</p></c:otherwise>
</c:choose>
</div>
<div class="am-actions"><a class="btn btn-outline-success" href="${base}?plan=${selectedPlan.id}">Mở kế hoạch</a>
<c:if test="${myDraft}"><a class="btn btn-success" href="${base}?plan=${selectedPlan.id}#am-overview">Chuẩn bị gửi duyệt <i class="bi bi-arrow-right"></i></a>
</c:if>
<c:if test="${selectedPlan.status eq 'REJECTED'}"><a class="btn btn-success" href="${base}?plan=${selectedPlan.id}#am-overview">Chỉnh sửa đề xuất</a>
</c:if>
<c:if test="${selectedPlan.status eq 'APPROVED'}"><a class="btn btn-success" href="${base}?month=${month}&amp;mode=assigned">Xem lịch thực hiện</a>
</c:if>
</div>
</div>
</section>
</c:when>
<c:when test="${canCreatePlan and hasActiveManager}">
<section class="cg-plan-card cg-create" id="cg-create">
<div class="am-section-head">
<div><span class="cg-kicker">BƯỚC 01</span>
<h2>Đề xuất kế hoạch tháng mới</h2><p>Tháng chưa có kế hoạch. Điền thông tin để bắt đầu bản nháp.</p>
</div><span class="am-status am-status-DRAFT">Chưa lập</span>
</div>
<form method="post" action="${base}" class="cg-create-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="createPlan">
<label class="form-label cg-wide">Tên kế hoạch<input class="form-control" name="title" maxlength="200" required placeholder="Ví dụ: Kế hoạch hoạt động nhận thức tháng ${fn:substring(month,5,7)}"></label>
<label class="form-label cg-wide">Ngân sách dự kiến (VND)<input class="form-control" name="budgetLimit" type="number" min="1" max="1000000000000" step="1" required placeholder="10000000"></label>
<label class="form-label cg-wide">Mục tiêu tháng<textarea class="form-control" name="objectives" rows="3" maxlength="4000" required placeholder="Mục tiêu hỗ trợ sinh hoạt, giao tiếp và nhận thức của bệnh nhân"></textarea></label>
<div class="cg-wide cg-form-actions"><small>Hệ thống tự chọn quản lý tiếp nhận. Bạn có thể thêm hoạt động trước khi gửi duyệt.</small>
<button class="btn btn-success" type="submit">Tạo bản nháp <i class="bi bi-arrow-right"></i></button>
</div>
</form>
</section>
</c:when>
<c:otherwise>
<div class="cg-notice"><i class="bi bi-info-circle"></i>
<div><strong>Chưa có kế hoạch thuộc phạm vi của bạn.</strong><p>
<c:choose><c:when test="${not futureOrCurrent}">Không thể tạo kế hoạch cho tháng đã qua.</c:when><c:when test="${not canCreatePlan}">Tháng này đã có kế hoạch do người khác phụ trách. Mỗi tháng chỉ có một kế hoạch.</c:when><c:otherwise>Chưa có Manager đang hoạt động để tiếp nhận đề xuất.</c:otherwise>
</c:choose></p>
</div><a class="btn btn-outline-success" href="${base}?month=${nextMonth}">Tháng sau</a>
</div></c:otherwise>
</c:choose>
</c:if>
<c:set var="metricActivities" value="${monthActivities}"/><%@ include file="_metrics.jspf" %>
<section class="card-medical f5-panel am-board-panel"><c:set var="boardActivities" value="${monthActivities}"/><%@ include file="_activity_board.jspf" %>
</section>
<c:if test="${assignedView and not empty selectedPlan}">
<section class="cg-notice"><i class="bi bi-clipboard-check"></i>
<div><strong>Nhật ký và kết quả hoạt động</strong><p>Mở từng buổi để điểm danh, ghi chú, đánh giá và tải ảnh theo quyền được giao.</p>
</div><a class="btn btn-outline-success" href="${base}?plan=${selectedPlan.id}&amp;mode=assigned#f5-schedule">Chi tiết kế hoạch</a><a class="btn btn-outline-success" href="${base}?plan=${selectedPlan.id}&amp;mode=report">Báo cáo tháng</a>
</section>
</c:if>
<script src="${pageContext.request.contextPath}/assets/js/activity-management.js" defer></script></main>
</div><jsp:include page="/views/common/footer.jsp"/>
