<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setTimeZone value="Asia/Ho_Chi_Minh" />
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Security & Audit" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="admin-security-audit" /></jsp:include>
    <main class="flex-grow-1 p-4 dscc-main security-audit-page">
        <section class="security-audit-hero mb-4">
            <div class="d-flex align-items-start gap-3">
                <span class="hero-mark"><i class="bi bi-shield-check"></i></span>
                <div>
                    <div class="small text-white-50 mb-1">QUẢN TRỊ HỆ THỐNG · BẢO MẬT</div>
                    <h1 class="h3 fw-bold mb-2">Security &amp; Audit</h1>
                    <p class="mb-0">Theo dõi đăng nhập, hành động quản trị và truy cập bị từ chối. Thời gian hiển thị theo múi giờ Việt Nam (UTC+7).</p>
                </div>
            </div>
        </section>

        <c:if test="${not empty error}"><div class="alert alert-warning" role="alert"><i class="bi bi-exclamation-circle me-2"></i><c:out value="${error}" /></div></c:if>

        <div class="row g-3 mb-4">
            <div class="col-6 col-xl-3"><div class="audit-stat-card d-flex align-items-center gap-3"><span class="stat-icon bg-primary-subtle text-primary"><i class="bi bi-box-arrow-in-right"></i></span><div><div class="small text-muted">Lượt đăng nhập</div><strong class="fs-4"><c:out value="${loginCount}" /></strong></div></div></div>
            <div class="col-6 col-xl-3"><div class="audit-stat-card d-flex align-items-center gap-3"><span class="stat-icon bg-danger-subtle text-danger"><i class="bi bi-shield-exclamation"></i></span><div><div class="small text-muted">Đăng nhập thất bại</div><strong class="fs-4"><c:out value="${failedCount}" /></strong></div></div></div>
            <div class="col-6 col-xl-3"><div class="audit-stat-card d-flex align-items-center gap-3"><span class="stat-icon bg-success-subtle text-success"><i class="bi bi-activity"></i></span><div><div class="small text-muted">Audit events</div><strong class="fs-4"><c:out value="${auditCount}" /></strong></div></div></div>
            <div class="col-6 col-xl-3"><div class="audit-stat-card d-flex align-items-center gap-3"><span class="stat-icon bg-warning-subtle text-warning"><i class="bi bi-slash-circle"></i></span><div><div class="small text-muted">Truy cập bị từ chối</div><strong class="fs-4"><c:out value="${deniedCount}" /></strong></div></div></div>
        </div>

        <form method="get" action="${pageContext.request.contextPath}/admin/security-audit" class="card audit-filter-card p-3 p-lg-4 mb-4">
            <div class="d-flex align-items-center gap-2 mb-3"><i class="bi bi-funnel text-success"></i><strong>Bộ lọc nhật ký</strong><a class="small text-decoration-none ms-auto" href="${pageContext.request.contextPath}/admin/security-audit">Xóa bộ lọc</a></div>
            <div class="row g-3 align-items-end">
                <div class="col-12 col-md-6 col-xl-3"><label class="form-label small fw-semibold" for="q">Email, tên hoặc mã tài khoản</label><input class="form-control" id="q" name="q" value="<c:out value='${q}'/>" maxlength="100" placeholder="Tìm kiếm..." /></div>
                <div class="col-6 col-md-3 col-xl-2"><label class="form-label small fw-semibold" for="loginStatus">Đăng nhập</label><select class="form-select" id="loginStatus" name="loginStatus"><option value="">Tất cả</option><option value="SUCCESS" ${loginStatus == 'SUCCESS' ? 'selected' : ''}>Thành công</option><option value="FAILED" ${loginStatus == 'FAILED' ? 'selected' : ''}>Thất bại</option></select></div>
                <div class="col-6 col-md-3 col-xl-2"><label class="form-label small fw-semibold" for="auditStatus">Kết quả audit</label><select class="form-select" id="auditStatus" name="auditStatus"><option value="">Tất cả</option><option value="SUCCESS" ${auditStatus == 'SUCCESS' ? 'selected' : ''}>Thành công</option><option value="FAILED" ${auditStatus == 'FAILED' ? 'selected' : ''}>Thất bại</option><option value="DENIED" ${auditStatus == 'DENIED' ? 'selected' : ''}>Bị từ chối</option></select></div>
                <div class="col-12 col-md-6 col-xl-2"><label class="form-label small fw-semibold" for="action">Hành động</label><select class="form-select" id="action" name="action"><option value="">Tất cả hành động</option>
                    <c:forEach var="item" items="${['CREATE_USER','LOCK_ACCOUNT','UNLOCK_ACCOUNT','FORCE_LOGOUT','LOCK_USER','UNLOCK_USER','ACTIVATE_USER','CHANGE_ROLE','APPROVE_STAFF','APPROVE_ADMISSION','REJECT_ADMISSION','ASSIGN_BED','RELEASE_BED','UPDATE_FACILITY','CREATE_CARE_PLAN','CREATE_CARE_REQUEST','SUBMIT_ADMISSION_REQUEST','RECORD_CARE_TASK_RESULT','LOGOUT','ACCESS_DENIED']}"><option value="${item}" ${action == item ? 'selected' : ''}><c:out value="${item}" /></option></c:forEach>
                </select></div>
                <div class="col-6 col-md-3 col-xl-1"><label class="form-label small fw-semibold" for="from">Từ ngày</label><input class="form-control" type="date" id="from" name="from" value="<c:out value='${from}'/>" /></div>
                <div class="col-6 col-md-3 col-xl-1"><label class="form-label small fw-semibold" for="to">Đến ngày</label><input class="form-control" type="date" id="to" name="to" value="<c:out value='${to}'/>" /></div>
                <div class="col-12 col-xl-1 d-grid"><button class="btn btn-success" type="submit"><i class="bi bi-search me-1"></i>Lọc</button></div>
            </div>
        </form>

        <section class="card audit-section mb-4">
            <div class="card-header bg-white d-flex align-items-center justify-content-between"><div class="d-flex align-items-center gap-2"><span class="stat-icon bg-primary-subtle text-primary"><i class="bi bi-clock-history"></i></span><div><strong>Lịch sử đăng nhập</strong><div class="small text-muted">Các lần xác thực trong phạm vi lọc</div></div></div><span class="badge rounded-pill text-bg-light border"><c:out value="${loginCount}" /> lượt</span></div>
            <div class="table-responsive"><table class="table table-hover align-middle mb-0"><thead><tr><th>Tài khoản</th><th>Địa chỉ IP</th><th>User-Agent</th><th>Kết quả</th><th>Lý do</th><th>Thời gian · GMT+7</th></tr></thead><tbody>
                <c:forEach var="row" items="${loginHistory}"><tr><td><strong><c:out value="${row.account}" /></strong></td><td><c:out value="${row.ip_address}" /></td><td class="text-break small" style="max-width:18rem"><c:out value="${row.user_agent}" /></td><td><span class="badge ${row.status == 'SUCCESS' ? 'text-bg-success' : 'text-bg-danger'}"><c:out value="${row.status}" /></span></td><td><c:out value="${row.failure_reason}" /></td><td class="audit-time"><fmt:formatDate value="${row.created_at}" pattern="dd/MM/yyyy HH:mm:ss" /></td></tr></c:forEach>
                <c:if test="${empty loginHistory}"><tr><td colspan="6" class="audit-empty"><i class="bi bi-inbox fs-3 d-block mb-2"></i>Chưa có lượt đăng nhập phù hợp.</td></tr></c:if>
            </tbody></table></div>
            <div class="card-footer table-footer bg-white d-flex flex-wrap align-items-center gap-2 small text-muted"><span>Trang <c:out value="${loginPage}" /> / <c:out value="${loginPages}" /> · Thất bại: <c:out value="${failedCount}" /></span>
                <form method="get" class="ms-auto d-flex gap-2"><input type="hidden" name="q" value="<c:out value='${q}'/>"><input type="hidden" name="loginStatus" value="<c:out value='${loginStatus}'/>"><input type="hidden" name="auditStatus" value="<c:out value='${auditStatus}'/>"><input type="hidden" name="action" value="<c:out value='${action}'/>"><input type="hidden" name="from" value="<c:out value='${from}'/>"><input type="hidden" name="to" value="<c:out value='${to}'/>"><button class="btn btn-sm btn-outline-secondary" name="loginPage" value="${loginPage - 1}" ${loginPage <= 1 ? 'disabled' : ''}>Trước</button><button class="btn btn-sm btn-outline-secondary" name="loginPage" value="${loginPage + 1}" ${loginPage >= loginPages ? 'disabled' : ''}>Sau</button></form>
            </div>
        </section>

        <section class="card audit-section mb-4">
            <div class="card-header bg-white d-flex align-items-center justify-content-between"><div class="d-flex align-items-center gap-2"><span class="stat-icon bg-success-subtle text-success"><i class="bi bi-list-check"></i></span><div><strong>Audit trail</strong><div class="small text-muted">Ai đã thực hiện hành động nào trên tài khoản nào</div></div></div><span class="badge rounded-pill text-bg-light border"><c:out value="${auditCount}" /> sự kiện</span></div>
            <div class="table-responsive"><table class="table table-hover align-middle mb-0"><thead><tr><th>Người thực hiện</th><th>Vai trò</th><th>Hành động</th><th>Tài khoản mục tiêu</th><th>Kết quả</th><th>IP</th><th>Thời gian · GMT+7</th></tr></thead><tbody>
                <c:forEach var="row" items="${auditHistory}">
                    <tr><td><strong><c:out value="${row.actor}" /></strong></td><td><span class="badge text-bg-light border"><c:out value="${row.actor_role}" /></span></td><td><span class="audit-event ${row.action == 'LOCK_ACCOUNT' or row.action == 'ACCESS_DENIED' ? 'is-lock' : ''}"><i class="bi bi-shield-check"></i><c:out value="${row.action}" /></span></td><td><span class="text-muted"><c:out value="${row.resource_type}" /></span> <strong>#<c:out value="${row.resource_id}" /></strong></td><td><span class="badge ${row.status == 'SUCCESS' ? 'text-bg-success' : (row.status == 'DENIED' ? 'text-bg-warning' : 'text-bg-danger')}"><c:out value="${row.status}" /></span></td><td><c:out value="${row.ip_address}" /></td><td class="audit-time"><fmt:formatDate value="${row.created_at}" pattern="dd/MM/yyyy HH:mm:ss" /></td></tr>
                    <c:if test="${not empty row.details}"><tr class="audit-detail-row"><td colspan="7"><i class="bi bi-info-circle me-1"></i><strong>Chi tiết:</strong> <c:out value="${row.details}" /></td></tr></c:if>
                </c:forEach>
                <c:if test="${empty auditHistory}"><tr><td colspan="7" class="audit-empty"><i class="bi bi-journal-check fs-3 d-block mb-2"></i>Chưa có audit event phù hợp.</td></tr></c:if>
            </tbody></table></div>
            <div class="card-footer table-footer bg-white d-flex align-items-center gap-2 small text-muted"><span>Trang <c:out value="${auditPage}" /> / <c:out value="${auditPages}" /></span>
                <form method="get" class="ms-auto d-flex gap-2"><input type="hidden" name="q" value="<c:out value='${q}'/>"><input type="hidden" name="loginStatus" value="<c:out value='${loginStatus}'/>"><input type="hidden" name="auditStatus" value="<c:out value='${auditStatus}'/>"><input type="hidden" name="action" value="<c:out value='${action}'/>"><input type="hidden" name="from" value="<c:out value='${from}'/>"><input type="hidden" name="to" value="<c:out value='${to}'/>"><button class="btn btn-sm btn-outline-secondary" name="auditPage" value="${auditPage - 1}" ${auditPage <= 1 ? 'disabled' : ''}>Trước</button><button class="btn btn-sm btn-outline-secondary" name="auditPage" value="${auditPage + 1}" ${auditPage >= auditPages ? 'disabled' : ''}>Sau</button></form>
            </div>
        </section>

        <div class="row g-4">
            <div class="col-12 col-xl-6"><section class="card audit-section h-100"><div class="card-header bg-white d-flex justify-content-between"><div><strong><i class="bi bi-shield-x text-danger me-2"></i>Đăng nhập thất bại</strong><div class="small text-muted mt-1">Thất bại trong bộ lọc hiện tại</div></div><span class="badge rounded-pill text-bg-danger"><c:out value="${failedCount}" /></span></div><div class="table-responsive"><table class="table table-hover mb-0"><thead><tr><th>Email</th><th>IP</th><th>Lý do</th><th>Thời gian · GMT+7</th></tr></thead><tbody><c:forEach var="row" items="${failedLogins}"><tr><td><c:out value="${row.attempted_email}" /></td><td><c:out value="${row.ip_address}" /></td><td><c:out value="${row.failure_reason}" /></td><td class="audit-time"><fmt:formatDate value="${row.created_at}" pattern="dd/MM/yyyy HH:mm:ss" /></td></tr></c:forEach><c:if test="${empty failedLogins}"><tr><td colspan="4" class="audit-empty">Không có đăng nhập thất bại.</td></tr></c:if></tbody></table></div></section></div>
            <div class="col-12 col-xl-6"><section class="card audit-section h-100"><div class="card-header bg-white d-flex justify-content-between"><div><strong><i class="bi bi-slash-circle text-warning me-2"></i>Truy cập bị từ chối</strong><div class="small text-muted mt-1">Yêu cầu không được cấp quyền</div></div><span class="badge rounded-pill text-bg-warning"><c:out value="${deniedCount}" /></span></div><div class="table-responsive"><table class="table table-hover mb-0"><thead><tr><th>Người dùng</th><th>Role</th><th>Method</th><th>URL</th><th>IP</th><th>Thời gian · GMT+7</th></tr></thead><tbody><c:forEach var="row" items="${deniedHistory}"><tr><td><c:out value="${row.actor}" /></td><td><c:out value="${row.actor_role}" /></td><td><span class="badge text-bg-light border"><c:out value="${row.http_method}" /></span></td><td class="text-break"><c:out value="${row.resource_id}" /></td><td><c:out value="${row.ip_address}" /></td><td class="audit-time"><fmt:formatDate value="${row.created_at}" pattern="dd/MM/yyyy HH:mm:ss" /></td></tr></c:forEach><c:if test="${empty deniedHistory}"><tr><td colspan="6" class="audit-empty">Không có yêu cầu bị từ chối.</td></tr></c:if></tbody></table></div></section></div>
        </div>
    </main>
</div>
<jsp:include page="/views/common/footer.jsp" />
