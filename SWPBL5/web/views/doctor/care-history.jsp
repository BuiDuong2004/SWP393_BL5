<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Lịch sử chăm sóc" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="doctor-care-history" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <h4 class="fw-bold text-primary mb-3">LỊCH SỬ CHĂM SÓC THEO BỆNH NHÂN</h4>

        <div class="card-medical shadow-sm mb-4">
            <form method="get" class="p-3 row g-2 align-items-end">
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Bệnh nhân</label>
                    <select name="patientId" class="form-select" required>
                        <option value="">-- Chọn bệnh nhân --</option>
                        <c:forEach var="p" items="${patients}">
                            <option value="${p.id}" ${p.id == param.patientId ? 'selected' : ''}>
                                <c:out value="${p.full_name}"/> (<c:out value="${p.patient_code}"/>)</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label fw-semibold">Từ ngày</label>
                    <input type="date" name="from" value="${from}" class="form-control">
                </div>
                <div class="col-md-2">
                    <label class="form-label fw-semibold">Đến ngày</label>
                    <input type="date" name="to" value="${to}" class="form-control">
                </div>
                <div class="col-md-2">
                    <label class="form-label fw-semibold">Trạng thái</label>
                    <select name="status" class="form-select">
                        <option value="">Tất cả</option>
                        <option value="DONE" ${status == 'DONE' ? 'selected' : ''}>Hoàn thành</option>
                        <option value="PENDING" ${status == 'PENDING' ? 'selected' : ''}>Chờ làm</option>
                        <option value="MISSED" ${status == 'MISSED' ? 'selected' : ''}>Bỏ lỡ</option>
                        <option value="REFUSED" ${status == 'REFUSED' ? 'selected' : ''}>Bệnh nhân từ chối</option>
                    </select>
                </div>
                <div class="col-md-2"><button class="btn btn-primary w-100" type="submit">Xem lịch sử</button></div>
            </form>
        </div>

        <c:choose>
            <c:when test="${empty param.patientId}">
                <div class="text-muted">Chọn một bệnh nhân để xem lịch sử chăm sóc.</div>
            </c:when>
            <c:otherwise>
                <div class="mb-3">
                    <span class="badge bg-secondary">Tổng: ${total}</span>
                    <span class="badge bg-success">Hoàn thành: ${done}</span>
                    <span class="badge bg-danger">Bỏ lỡ / từ chối: ${problem}</span>
                </div>
                <div class="card-medical shadow-sm">
                    <div class="table-responsive">
                        <table class="table table-sm table-bordered align-middle mb-0">
                            <thead class="table-light">
                                <tr><th>Giờ dự kiến</th><th>Nhiệm vụ</th><th>Trạng thái</th><th>Người phụ trách</th>
                                    <th>Người thực hiện</th><th>Hoàn thành lúc</th><th>Tình trạng bệnh nhân</th><th>Ghi chú</th></tr>
                            </thead>
                            <tbody>
                                <c:forEach var="t" items="${tasks}">
                                    <tr>
                                        <td><fmt:formatDate value="${t.scheduled_at}" pattern="dd/MM/yyyy HH:mm"/></td>
                                        <td><c:out value="${t.title}"/></td>
                                        <td>${t.status}</td>
                                        <td><c:out value="${t.staff_name}"/></td>
                                        <td><c:out value="${t.performer_name}"/></td>
                                        <td><fmt:formatDate value="${t.completed_at}" pattern="dd/MM HH:mm"/></td>
                                        <td><c:out value="${t.patient_condition}"/></td>
                                        <td><c:out value="${t.result_note}"/></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty tasks}"><tr><td colspan="8" class="text-muted">Không có nhiệm vụ trong khoảng thời gian này.</td></tr></c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </main>
</div>

<jsp:include page="/views/common/footer.jsp" />