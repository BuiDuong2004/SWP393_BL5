<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Nhiệm vụ của tôi" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="care-my-tasks" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-0">NHIỆM VỤ CỦA TÔI</h4>
            </div>
            <form method="get" class="d-flex align-items-center gap-2">
                <label class="form-label small fw-medium mb-0 text-nowrap">Ngày:</label>
                <input type="date" name="date" value="${date}" class="form-control form-control-sm dscc-date-filter" onchange="this.form.submit()">
            </form>
        </div>

        <c:if test="${not empty error}"><div class="alert alert-danger mb-4"><i class="bi bi-x-circle-fill me-2"></i><c:out value="${error}"/></div></c:if>

        <div class="row g-3 mb-4">
            <div class="col-6 col-md-4 col-xl">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Tổng</div>
                        <div class="fs-4 fw-bold text-primary">${total != null ? total : 0}</div>
                    </div>
                    <span class="stat-card-icon bg-secondary-subtle text-secondary-emphasis"><i class="bi bi-list-check"></i></span>
                </div>
            </div>
            <div class="col-6 col-md-4 col-xl">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Chờ làm</div>
                        <div class="fs-4 fw-bold text-warning-emphasis">${pending != null ? pending : 0}</div>
                    </div>
                    <span class="stat-card-icon bg-warning-subtle text-warning-emphasis"><i class="bi bi-hourglass-split"></i></span>
                </div>
            </div>
            <div class="col-6 col-md-4 col-xl">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Đang làm</div>
                        <div class="fs-4 fw-bold text-info-emphasis">${inProgress != null ? inProgress : 0}</div>
                    </div>
                    <span class="stat-card-icon bg-info-subtle text-info-emphasis"><i class="bi bi-play-circle-fill"></i></span>
                </div>
            </div>
            <div class="col-6 col-md-6 col-xl">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Hoàn thành</div>
                        <div class="fs-4 fw-bold text-success">${done != null ? done : 0}</div>
                    </div>
                    <span class="stat-card-icon bg-success-subtle text-success"><i class="bi bi-check2-circle"></i></span>
                </div>
            </div>
            <div class="col-12 col-md-6 col-xl">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Bỏ lỡ / từ chối</div>
                        <div class="fs-4 fw-bold text-danger">${problem != null ? problem : 0}</div>
                    </div>
                    <span class="stat-card-icon bg-danger-subtle text-danger"><i class="bi bi-exclamation-circle-fill"></i></span>
                </div>
            </div>
        </div>

        <div class="card-medical mb-3">
            <div class="card-medical-header">
                <span><i class="bi bi-clipboard2-pulse-fill me-2"></i>DANH SÁCH NHIỆM VỤ</span>
                <span class="badge bg-primary-subtle text-primary">${total != null ? total : 0} nhiệm vụ</span>
            </div>
            <div class="p-3">
                <div class="table-responsive">
                    <table class="table table-medical table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Giờ</th>
                                <th>Bệnh nhân</th>
                                <th>Nhiệm vụ</th>
                                <th>Trạng thái</th>
                                <th>Hoàn thành lúc</th>
                                <th>Ghi chú</th>
                                <th class="text-end">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <<c:forEach var="t" items="${tasks}">
                                                             <tr class="${t.is_danger == 1 ? 'table-danger' : ''}">
                                                                 <td class="fw-semibold text-primary"><fmt:formatDate value="${t.scheduled_at}" pattern="HH:mm"/></td>
                                                                 <td>
                                                                     <c:out value="${t.patient_name}"/> <small class="text-muted">(<c:out value="${t.patient_code}"/>)</small>
                                                                     <c:if test="${not empty t.doctor_note}">
                                                                         <div class="alert alert-warning py-1 px-2 small mt-1 mb-0">
                                                                             <i class="bi bi-chat-left-text-fill me-1"></i><strong>Bác sĩ dặn:</strong>
                                                                             <c:out value="${t.doctor_note}"/>
                                                                             <span class="text-muted">(<fmt:formatDate value="${t.doctor_note_at}" pattern="dd/MM HH:mm"/>)</span>
                                                                         </div>
                                                                     </c:if>
                                                                 </td>
                                                                 <td><c:out value="${t.title}"/></td>
                                                                 <td>
                                                                     <c:choose>
                                                                         <c:when test="${t.is_danger == 1}"><span class="badge bg-danger">NGUY HIỂM</span></c:when>
                                                                         <c:when test="${t.status == 'PENDING'}"><span class="badge bg-warning-subtle text-warning-emphasis">PENDING</span></c:when>
                                                                         <c:when test="${t.status == 'IN_PROGRESS'}"><span class="badge bg-info-subtle text-info-emphasis">IN_PROGRESS</span></c:when>
                                                                         <c:when test="${t.status == 'DONE'}"><span class="badge bg-success-subtle text-success">DONE</span></c:when>
                                                                         <c:when test="${t.status == 'REFUSED' || t.status == 'MISSED'}"><span class="badge bg-danger-subtle text-danger">${t.status}</span></c:when>
                                                                         <c:otherwise><span class="badge bg-secondary-subtle text-secondary-emphasis">${t.status}</span></c:otherwise>
                                                                     </c:choose>
                                                                 </td>
                                                                 <td><fmt:formatDate value="${t.completed_at}" pattern="HH:mm"/></td>
                                                                 <td><c:out value="${t.result_note}"/></td>
                                                                 <td class="text-end">
                                                                     <c:choose>
                                                                         <c:when test="${t.status == 'PENDING' || t.status == 'IN_PROGRESS'}">
                                                                             <a class="btn btn-sm btn-bm-primary"
                                                                                href="${pageContext.request.contextPath}/care/task-result?taskId=${t.id}">Ghi nhận</a>
                                                                         </c:when>
                                                                         <c:when test="${t.status == 'MISSED'}">
                                                                             <a class="btn btn-sm btn-warning"
                                                                                href="${pageContext.request.contextPath}/care/task-result?taskId=${t.id}">
                                                                                 <i class="bi bi-arrow-repeat me-1"></i>Làm lại
                                                                             </a>
                                                                         </c:when>
                                                                                                                     <c:when test="${t.status == 'DONE' && t.is_danger == 1}">
                                                                                                                         <a class="btn btn-sm btn-danger"
                                                                                                                            href="${pageContext.request.contextPath}/care/task-result?taskId=${t.id}">
                                                                                                                             <i class="bi bi-arrow-repeat me-1"></i>Cập nhật tình trạng
                                                                                                                         </a>
                                                                                                                     </c:when>
                                                                     </c:choose>
                                                                 </td>
                                                             </tr>
                                                         </c:forEach>
                            <c:if test="${empty tasks}">
                                <tr>
                                    <td colspan="7" class="text-center text-muted py-4">Không có nhiệm vụ trong ngày này.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>
<jsp:include page="/views/common/footer.jsp"/>