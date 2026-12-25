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

        <c:if test="${param.r == 'note-saved'}"><div class="alert alert-success">Đã lưu ghi chú cho y tá, điều dưỡng.</div></c:if>
        <c:if test="${param.r == 'note-invalid'}"><div class="alert alert-danger">Ghi chú không hợp lệ (tối đa 500 ký tự).</div></c:if>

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
                <c:if test="${not empty patient}">
                    <div class="card-medical shadow-sm mb-3">
                        <div class="card-medical-header"><i class="bi bi-person-lines-fill me-2"></i>THÔNG TIN BỆNH NHÂN</div>
                        <table class="table table-sm align-middle mb-0">
                            <tr>
                                <th class="ps-3 text-muted" style="width:240px">Bệnh nhân</th>
                                <td>
                                    <c:out value="${patient.full_name}"/>
                                    <span class="badge bg-light text-secondary border"><c:out value="${patient.patient_code}"/></span>
                                </td>
                            </tr>
                            <tr>
                                <th class="ps-3 text-muted">Cảnh báo nguy hiểm</th>
                                <td>
                                    <span class="badge ${danger > 0 ? 'bg-danger' : 'bg-secondary-subtle text-secondary'}">
                                        ${danger} trong khoảng ngày đã chọn
                                    </span>
                                </td>
                            </tr>
                            <tr>
                                <th class="ps-3 text-muted">Ghi chú gửi y tá</th>
                                <td>
                                    <c:choose>
                                        <c:when test="${canNote}">
                                            <form method="post" action="${pageContext.request.contextPath}/doctor/care-history">
                                                <input type="hidden" name="patientId" value="${patient.id}"/>
                                                <input type="hidden" name="from" value="${from}"/>
                                                <input type="hidden" name="to" value="${to}"/>
                                                <textarea name="doctorNote" rows="2" maxlength="500" class="form-control mb-2"
                                                          placeholder="Dặn y tá, điều dưỡng về bệnh nhân này..."><c:out value="${patient.doctor_note}"/></textarea>
                                                <div class="d-flex align-items-center gap-3">
                                                    <button class="btn btn-sm btn-bm-primary" type="submit">Lưu ghi chú</button>
                                                    <c:if test="${not empty patient.doctor_note_at}">
                                                        <small class="text-muted">Cập nhật <fmt:formatDate value="${patient.doctor_note_at}" pattern="dd/MM/yyyy HH:mm"/></small>
                                                    </c:if>
                                                </div>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <c:choose>
                                                <c:when test="${not empty patient.doctor_note}"><c:out value="${patient.doctor_note}"/></c:when>
                                                <c:otherwise><span class="text-muted">Chưa có ghi chú.</span></c:otherwise>
                                            </c:choose>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </table>
                    </div>
                </c:if>

                <div class="mb-3">
                    <span class="badge bg-secondary">Tổng: ${total}</span>
                    <span class="badge bg-success">Hoàn thành: ${done}</span>
                    <span class="badge bg-danger-subtle text-danger">Bỏ lỡ / từ chối: ${problem}</span>
                    <span class="badge bg-danger">Nguy hiểm: ${danger}</span>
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
                                    <tr class="${t.is_danger == 1 ? 'table-danger' : ''}">
                                        <td><fmt:formatDate value="${t.scheduled_at}" pattern="dd/MM/yyyy HH:mm"/></td>
                                        <td><c:out value="${t.title}"/></td>
                                        <td>
                                            ${t.status}
                                            <c:if test="${t.is_danger == 1}"><span class="badge bg-danger ms-1">NGUY HIỂM</span></c:if>
                                        </td>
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