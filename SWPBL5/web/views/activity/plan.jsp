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
<p class="am-subtitle">Quản lý lịch tổ chức, ngân sách, chứng từ và quy trình phê duyệt.</p>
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
<a class="btn btn-sm btn-outline-success" href="${base}?month=${month}&amp;mode=${empty detailMode ? 'all' : detailMode}">← Danh sách tháng</a> <a class="btn btn-sm btn-outline-success" href="${base}?plan=${plan.id}&amp;mode=report">Báo cáo tháng</a>
<div class="am-plan-strip">
<div>
<h2><c:out value="${plan.title}"/></h2><p>Tháng ${month} · Phụ trách: <c:out value="${detailCoordinator}"/></p>
</div>
<div class="am-actions"><span class="am-status am-status-${plan.status}">${statusLabels[plan.status]}</span><a class="btn btn-outline-success btn-sm" href="#am-overview">Xem thông tin kế hoạch</a>
</div>
</div>
<c:set var="metricActivities" value="${allActivities}"/>
<%@ include file="_metrics.jspf" %>
<c:if test="${role eq 'CAREGIVER' and planner and plan.status eq 'DRAFT'}">
<section class="cg-plan-card cg-checklist">
<div class="am-section-head">
<div><span class="cg-kicker">BƯỚC 02–03 / CHUẨN BỊ ĐỀ XUẤT</span>
<h2>Nội dung đề xuất</h2><p>${proposalReady}/${proposalTotal} buổi đã có đủ ảnh minh họa và dự toán. Cần ít nhất một buổi.</p>
</div><a class="btn btn-success" href="#am-add-activity"><i class="bi bi-plus-lg"></i> Đề xuất hoạt động</a>
</div>
<c:if test="${empty proposalChecklist}">
<div class="cg-notice"><i class="bi bi-info-circle"></i> Chưa có buổi hoạt động. Nhấn Đề xuất hoạt động để bắt đầu.</div>
</c:if>
<c:if test="${not empty proposalChecklist}">
<div class="table-responsive"><table class="table am-table cg-check-table">
<thead>
<tr><th>Hoạt động</th><th>Ảnh minh họa</th><th>Dự toán</th>
</tr></thead>
<tbody>
<c:forEach var="item" items="${proposalChecklist}">
<tr><td><a href="${base}?plan=${plan.id}&amp;activity=${item.id}"><c:out value="${item.title}"/></a></td><td>
<c:choose><c:when test="${item.has_image}"><span class="am-status am-status-DONE">Đã có</span></c:when><c:otherwise><a class="btn btn-sm btn-outline-success" href="${base}?plan=${plan.id}&amp;activity=${item.id}#am-media">Thêm ảnh</a></c:otherwise>
</c:choose></td><td>
<c:choose><c:when test="${item.has_budget}"><span class="am-status am-status-DONE">Đã có</span></c:when><c:otherwise><a class="btn btn-sm btn-outline-success" href="#f5-finance">Thêm dự toán</a></c:otherwise>
</c:choose></td>
</tr>
</c:forEach>
</tbody>
</table>
</div>
</c:if>
<div class="cg-plan-bottom">
<div><strong>${canSubmitProposal ? 'Đã đủ các mục cơ bản để trình duyệt' : 'Cần hoàn thiện các mục còn thiếu'}</strong><p>Hệ thống sẽ kiểm tra ngân sách và các điều kiện nghiệp vụ khi gửi.</p>
</div><a class="btn ${canSubmitProposal ? 'btn-success' : 'btn-outline-success'}" href="#am-overview">${canSubmitProposal ? 'Gửi quản lý duyệt' : 'Xem thông tin đề xuất'} <i class="bi bi-arrow-right"></i></a>
</div>
</section>
</c:if>
<nav class="am-mode-nav" data-tabs data-default="${plan.status eq 'SUBMITTED' or detailMode eq 'review' ? 'overview' : detailMode eq 'finance' ? 'finance' : 'schedule'}" aria-label="Nội dung kế hoạch">
<a href="#f5-schedule" data-tab="schedule">Lịch hoạt động</a><a href="#am-overview" data-tab="overview">Thông tin &amp; phê duyệt</a><a href="#f5-finance" data-tab="finance">Ngân sách &amp; hóa đơn</a><a href="#am-history" data-tab="history">Lịch sử xử lý</a>
</nav>
<section id="am-overview" data-panel="overview" class="card-medical f5-panel">
<h2 class="h5">Thông tin kế hoạch và phê duyệt</h2>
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
<c:if test="${planner and plan.status eq 'DRAFT'}">
<details>
<summary>Chỉnh sửa thông tin kế hoạch</summary>
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="editPlan">
<input type="hidden" name="plan" value="${plan.id}">
<label class="form-label">Tên kế hoạch<input class="form-control" name="title" type="text" value="<c:out value="${plan.title}"/>" required maxlength="200">
</label>
<label class="form-label">Mục tiêu tháng<textarea class="form-control" name="objectives" rows="3" required maxlength="4000">
<c:out value="${plan.objectives}"/>
</textarea>
</label>
<label class="form-label">Trần ngân sách (VND)<input class="form-control" name="budgetLimit" type="number" value="${plan.budget_limit}" required min="1" max="1000000000000" step="1">
</label>
<p class="am-info">Hệ thống tự phân công Manager tiếp nhận kế hoạch.</p>
<button type="submit" class="btn btn-success">Cập nhật</button>
</form>
</details>
</c:if>
<c:if test="${planner and plan.status eq 'DRAFT'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="submitPlan">
<input type="hidden" name="plan" value="${plan.id}">
<p>Kiểm tra tất cả buổi có ảnh minh họa và dự toán trước khi gửi.</p>
<button type="submit" class="btn btn-success" ${role eq 'CAREGIVER' and not canSubmitProposal ? 'disabled' : ''}>Gửi quản lý duyệt</button>
</form>
</c:if>
<c:if test="${owner and plan.status eq 'SUBMITTED'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="reviewPlan">
<input type="hidden" name="plan" value="${plan.id}">
<label class="form-label">Quyết định<select class="form-select" name="decision" required>
<option value="APPROVED" >Duyệt</option>
<option value="REJECTED" >Từ chối</option>
</select>
</label>
<label class="form-label">Chỉ định một Caregiver đầu mối (khi duyệt)<select class="form-select" name="assignee">
<c:forEach var="cg" items="${caregivers}"><option value="${cg.id}" ${plan.coordinator_id eq cg.id ? 'selected' : ''}><c:out value="${cg.full_name}"/></option>
</c:forEach>
</select></label>
<label class="form-label">Nhận xét duyệt<textarea class="form-control" name="note" rows="3" required >
</textarea>
</label>
<button type="submit" class="btn btn-success">Lưu quyết định</button>
</form>
</c:if>
<c:if test="${planner and plan.status eq 'REJECTED'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="reopenPlan">
<input type="hidden" name="plan" value="${plan.id}">
<button type="submit" class="btn btn-success">Mở lại bản nháp</button>
</form>
</c:if>
<c:if test="${owner and plan.status eq 'APPROVED'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="closePlan">
<input type="hidden" name="plan" value="${plan.id}">
<p>Chỉ đóng khi các buổi, hóa đơn và ảnh đã xử lý xong.</p>
<button type="submit" class="btn btn-success">Đóng kế hoạch tháng</button>
</form>
</c:if>
</section>
<section id="f5-schedule" data-panel="schedule" class="card-medical f5-panel">
<div class="am-actions am-board-actions">
<c:if test="${planner and plan.status eq 'DRAFT'}">
<button type="button" class="btn btn-success" data-open="am-add-activity"><i class="bi bi-plus-lg"></i> Tạo hoạt động</button>
</c:if>
</div>
<c:set var="boardActivities" value="${allActivities}"/>
<%@ include file="_activity_board.jspf" %>
<c:if test="${planner and plan.status eq 'DRAFT'}">
<details id="am-add-activity">
<summary>Đề xuất buổi hoạt động mới</summary>
<p class="small text-muted mt-2">Gợi ý: ưu tiên sở thích và khả năng. Nhẹ/trung bình: nhận diện ảnh, hồi tưởng, trò chuyện nhóm; mức nặng: âm nhạc quen thuộc, hoạt động đơn giản có hỗ trợ. Bác sĩ xác định mức hỗ trợ, không tự coi gợi ý là chỉ định y tế.</p>
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="saveActivity">
<input type="hidden" name="plan" value="${plan.id}">
<label class="form-label">Tên hoạt động<input class="form-control" name="title" type="text" required maxlength="200">
</label>
<label class="form-label">Loại<select class="form-select" name="type" required>
<option value="MUSIC" >Âm nhạc</option>
<option value="ART" >Hội họa</option>
<option value="MEMORY_GAME" >Ghi nhớ / nhận diện</option>
<option value="READING" >Đọc sách</option>
<option value="GARDENING" >Làm vườn</option>
<option value="EXERCISE" >Vận động</option>
<option value="GROUP" >Giao tiếp nhóm</option>
<option value="OTHER" >Khác</option>
</select>
</label>
<label class="form-label">Mô tả<textarea class="form-control" name="description" rows="3" required >
</textarea>
</label>
<label class="form-label">Mục tiêu cụ thể<textarea class="form-control" name="objective" rows="3" required >
</textarea>
</label>
<label class="form-label">Dụng cụ, vật liệu<textarea class="form-control" name="materials" rows="3" required >
</textarea>
</label>
<label class="form-label">Các bước thực hiện<textarea class="form-control" name="steps" rows="3" required >
</textarea>
</label>
<label class="form-label">An toàn / điều chỉnh theo bệnh nhân<textarea class="form-control" name="safety" rows="3" required >
</textarea>
</label>
<label class="form-label">Nhóm mức độ nhận thức<select class="form-select" name="target" required>
<option value="ALL" >Mọi mức độ (cần cá thể hóa)</option>
<option value="MILD" >Nhẹ</option>
<option value="MODERATE" >Trung bình</option>
<option value="SEVERE" >Nặng</option>
</select>
</label>
<c:if test="${empty rooms}">
<div class="alert alert-warning">Chưa có phòng khả dụng. Vui lòng liên hệ quản lý để mở phòng hoạt động hoặc phục hồi chức năng.</div>
</c:if>
<label class="form-label">Phòng<select class="form-select" name="room" required>
<c:forEach var="r" items="${rooms}">
<option value="${r.id}" >
<c:out value="${r.room_code}"/> — <c:out value="${r.name}"/> (<c:out value="${r.capacity}"/> người)</option>
</c:forEach>
</select>
</label>
<label class="form-label">Số người tối đa<input class="form-control" name="capacity" type="number" value="10" required min="1" max="65535">
</label>
<label class="form-label">Bắt đầu<input class="form-control" name="start" type="datetime-local" required >
</label>
<label class="form-label">Kết thúc<input class="form-control" name="end" type="datetime-local" required >
</label>
<button type="submit" class="btn btn-success">Tạo hoạt động</button>
</form>
</details>
</c:if>
</section>
<section id="f5-finance" data-panel="finance" class="card-medical f5-panel">
<h2 class="h5">Ngân sách chi tiết (VND)</h2>
<c:set var="estimatedTotal" value="${0}"/>
<c:set var="spentTotal" value="${0}"/>
<c:set var="pendingTotal" value="${0}"/>
<c:forEach var="b" items="${budget}">
<c:set var="estimatedTotal" value="${estimatedTotal+b.line_total}"/>
<c:set var="spentTotal" value="${spentTotal+b.spent}"/>
</c:forEach>
<c:forEach var="i" items="${invoices}">
<c:if test="${i.status eq 'PENDING'}">
<c:set var="pendingTotal" value="${pendingTotal+i.amount}"/>
</c:if>
</c:forEach>
<div class="f5-summary">
<div>
<small>Dự toán</small>
<strong>
<fmt:formatNumber value="${estimatedTotal}" maxFractionDigits="0"/> ₫</strong>
</div>
<div>
<small>Chi đã duyệt</small>
<strong>
<fmt:formatNumber value="${spentTotal}" maxFractionDigits="0"/> ₫</strong>
</div>
<div>
<small>Chờ duyệt</small>
<strong>
<fmt:formatNumber value="${pendingTotal}" maxFractionDigits="0"/> ₫</strong>
</div>
<div>
<small>Trần còn lại sau chi đã duyệt</small>
<strong>
<fmt:formatNumber value="${plan.budget_limit-spentTotal}" maxFractionDigits="0"/> ₫</strong>
</div>
</div>
<c:if test="${empty budget}">
<p class="text-muted">Chưa lập dự toán.</p>
</c:if>
<div class="table-responsive">
<table class="table table-medical align-middle">
<thead>
<tr>
<th>Buổi</th>
<th>Khoản dự toán</th>
<th>Loại</th>
<th>SL</th>
<th>Đơn giá</th>
<th>Thành tiền</th>
<th>Đã duyệt</th>
<th>
</th>
</tr>
</thead>
<tbody>
<c:forEach var="b" items="${budget}">
<tr>
<td>
<c:out value="${b.activity_title}"/>
</td>
<td>
<c:out value="${b.item_name}"/>
</td>
<td>
<c:out value="${categoryLabels[b.category]}"/>
</td>
<td>
<c:out value="${b.quantity}"/>
</td>
<td>
<fmt:formatNumber value="${b.unit_price}" maxFractionDigits="0"/> ₫</td>
<td>
<fmt:formatNumber value="${b.line_total}" maxFractionDigits="0"/> ₫</td>
<td>
<fmt:formatNumber value="${b.spent}" maxFractionDigits="0"/> ₫</td>
<td>
<c:if test="${planner and plan.status eq 'DRAFT'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="removeBudget">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="line" value="${b.id}">
<button type="submit" class="btn btn-outline-danger btn-sm">Bỏ khoản</button>
</form>
</c:if>
<c:if test="${not empty b.no_expense_note}">
<p class="text-muted">Không phát sinh: <c:out value="${b.no_expense_note}"/>
</p>
</c:if>
<c:if test="${owner and plan.status eq 'APPROVED' and b.spent eq 0 and empty b.no_expense_note}">
<details>
<summary>Đối soát không phát sinh</summary>
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="settleNoExpense">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="line" value="${b.id}">
<label>Lý do<input class="form-control" name="note" required maxlength="2000">
</label>
<button class="btn btn-outline-success">Xác nhận 0 đ</button>
</form>
</details>
</c:if>
</td>
</tr>
</c:forEach>
</tbody>
</table>
</div>
<c:if test="${planner and plan.status eq 'DRAFT' and not empty allActivities}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="budget">
<input type="hidden" name="plan" value="${plan.id}">
<label class="form-label">Buổi hoạt động<select class="form-select" name="activity" required>
<c:forEach var="a" items="${allActivities}">
<option value="${a.id}" >
<c:out value="${a.title}"/>
</option>
</c:forEach>
</select>
</label>
<label class="form-label">Nhóm chi<select class="form-select" name="category" required>
<option value="MATERIAL" >Vật liệu</option>
<option value="FOOD" >Ăn uống</option>
<option value="SERVICE" >Dịch vụ</option>
<option value="TRANSPORT" >Đi lại</option>
<option value="OTHER" >Khác</option>
</select>
</label>
<label class="form-label">Tên khoản chi<input class="form-control" name="item" type="text" required maxlength="200">
</label>
<label class="form-label">Số lượng<input class="form-control" name="quantity" type="number" value="1" required min="1" max="100000">
</label>
<label class="form-label">Đơn giá VND<input class="form-control" name="unitPrice" type="number" required min="1" max="1000000000">
</label>
<button type="submit" class="btn btn-success">Thêm dự toán</button>
</form>
</c:if>
</section>
<section data-panel="finance" class="card-medical f5-panel">
<h2 class="h5">Hóa đơn / chứng từ</h2>
<c:if test="${empty invoices}">
<p class="text-muted">Chưa có hóa đơn.</p>
</c:if>
<div class="table-responsive">
<table class="table table-medical align-middle">
<thead>
<tr>
<th>Số hóa đơn / NCC</th>
<th>Ngày</th>
<th>Khoản chi</th>
<th>Số tiền</th>
<th>Trạng thái / nhận xét</th>
<th>Tệp</th>
<th>Duyệt</th>
</tr>
</thead>
<tbody>
<c:forEach var="i" items="${invoices}">
<tr>
<td>
<c:out value="${i.invoice_no}"/> — <c:out value="${i.vendor}"/>
</td>
<td>
<c:out value="${i.invoice_date}"/>
</td>
<td>
<c:out value="${i.item_name}"/>
</td>
<td>
<fmt:formatNumber value="${i.amount}" maxFractionDigits="0"/> ₫</td>
<td>
<span class="am-status am-status-${i.status}"><c:out value="${not empty statusLabels[i.status] ? statusLabels[i.status] : i.status}"/></span>
<br>
<c:out value="${i.review_note}"/>
</td>
<td>
<a class="btn btn-sm btn-outline-success" href="${pageContext.request.contextPath}/activities/file?kind=invoice&amp;id=${i.id}">Tải hóa đơn</a>
</td>
<td>
<c:if test="${owner and plan.status eq 'APPROVED' and i.status eq 'PENDING'}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="reviewInvoice">
<input type="hidden" name="plan" value="${plan.id}">
<input type="hidden" name="invoice" value="${i.id}">
<label class="form-label">Quyết định<select class="form-select" name="decision" required>
<option value="APPROVED" >Duyệt</option>
<option value="REJECTED" >Từ chối</option>
</select>
</label>
<label class="form-label">Lý do<textarea class="form-control" name="note" rows="3" required maxlength="2000">
</textarea>
</label>
<button type="submit" class="btn btn-success">Xác nhận</button>
</form>
</c:if>
</td>
</tr>
</c:forEach>
</tbody>
</table>
</div>
<c:if test="${executor and plan.status eq 'APPROVED' and not empty budget}">
<form method="post" action="${base}" enctype="multipart/form-data" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="addInvoice">
<input type="hidden" name="plan" value="${plan.id}">
<label class="form-label">Khoản dự toán<select class="form-select" name="line" required>
<c:forEach var="b" items="${budget}">
<option value="${b.id}" >
<c:out value="${b.activity_title}"/> / <c:out value="${b.item_name}"/>
</option>
</c:forEach>
</select>
</label>
<label class="form-label">Nhà cung cấp<input class="form-control" name="vendor" type="text" required maxlength="200">
</label>
<label class="form-label">Số hóa đơn<input class="form-control" name="invoiceNo" type="text" required maxlength="100">
</label>
<label class="form-label">Ngày hóa đơn<input class="form-control" name="invoiceDate" type="date" value="${today}" required >
</label>
<label class="form-label">Số tiền VND<input class="form-control" name="amount" type="number" required min="1" step="1">
</label>
<label class="form-label">Tệp hóa đơn PDF/JPG/PNG (≤ 5 MB)<input class="form-control" name="file" type="file" required accept="application/pdf,image/jpeg,image/png">
</label>
<button type="submit" class="btn btn-success">Nộp hóa đơn</button>
</form>
</c:if>
</section>
<section id="am-history" data-panel="history" class="card-medical f5-panel">
<h2 class="h5">Lịch sử duyệt</h2>
<div class="table-responsive">
<table class="table table-medical align-middle">
<thead>
<tr>
<th>Thao tác</th>
<th>Người xử lý</th>
<th>Thời gian</th>
<th>Ghi chú</th>
</tr>
</thead>
<tbody>
<c:forEach var="h" items="${history}">
<tr>
<td>
<c:out value="${h.decision}"/>
</td>
<td>
<c:out value="${h.full_name}"/>
</td>
<td>
<c:out value="${h.created_at}"/>
</td>
<td>
<c:out value="${h.note}"/>
</td>
</tr>
</c:forEach>
</tbody>
</table>
</div>
</section>
<section data-panel="history" class="card-medical f5-panel">
<h2 class="h5">Lịch sử xử lý hóa đơn / ảnh</h2>
<div class="table-responsive">
<table class="table table-medical">
<thead>
<tr>
<th>Loại</th>
<th>Mã</th>
<th>Quyết định</th>
<th>Người xử lý</th>
<th>Thời gian</th>
<th>Ghi chú</th>
</tr>
</thead>
<tbody>
<c:forEach var="ev" items="${reviewEvents}">
<tr>
<td>
<c:out value="${ev.object_type}"/>
</td>
<td>
<c:out value="${ev.object_id}"/>
</td>
<td>
<c:out value="${ev.decision}"/>
</td>
<td>
<c:out value="${ev.full_name}"/>
</td>
<td>
<c:out value="${ev.created_at}"/>
</td>
<td>
<c:out value="${ev.note}"/>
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
