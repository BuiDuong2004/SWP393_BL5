<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Kế hoạch chăm sóc" /></jsp:include>
<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="doctor-careplan" /></jsp:include>
    <main class="flex-grow-1 p-4 dscc-main">
        <h4 class="fw-bold text-primary mb-4">KẾ HOẠCH CHĂM SÓC</h4>
        <c:if test="${not empty success}"><div class="alert alert-success"><c:out value="${success}"/></div></c:if>
        <c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>
        <div class="card-medical mb-4"><div class="p-3">
            <form method="get" action="${pageContext.request.contextPath}/doctor/care-plans" class="row g-3 align-items-end">
                <div class="col-md-5"><label class="form-label">Phòng bác sĩ phụ trách</label>
                    <select name="roomId" class="form-select" onchange="this.form.submit()"><option value="0">Tất cả phòng</option>
                        <c:forEach items="${rooms}" var="room"><option value="${room.id}" ${selectedRoomId == room.id ? 'selected' : ''}><c:out value="${room.roomCode}"/> - <c:out value="${room.roomName}"/></option></c:forEach>
                    </select>
                </div>
                <div class="col-md-7"><label class="form-label">Bệnh nhân được phân công phụ trách</label>
                    <select name="patientId" class="form-select" onchange="this.form.submit()"><option value="0">-- Chọn bệnh nhân --</option>
                        <c:forEach items="${patients}" var="p"><option value="${p.id}" ${selectedPatientId == p.id ? 'selected' : ''}><c:out value="${p.roomCode}"/> / Giường <c:out value="${p.bedNumber}"/> — <c:out value="${p.patientName}"/> (<c:out value="${p.patientCode}"/>)</option></c:forEach>
                    </select>
                </div>
            </form>
        </div></div>
        <c:if test="${selectedPatientId > 0}">
            <div class="card-medical mb-4"><div class="card-medical-header">HỒ SƠ BỆNH ÁN</div>
                <div class="table-responsive"><table class="table table-sm table-bordered mb-0">
                    <tr><th style="width:220px">Bệnh nhân</th><td><c:out value="${patientRecord.fullName}"/> (<c:out value="${patientRecord.patientCode}"/>)</td></tr>
                    <tr><th>Tiền sử bệnh</th><td style="white-space:pre-wrap"><c:out value="${patientRecord.medicalHistory}"/></td></tr>
                    <tr><th>Dị ứng</th><td style="white-space:pre-wrap"><c:out value="${patientRecord.allergies}"/></td></tr>
                    <tr><th>Nhận thức / MMSE</th><td><c:out value="${patientRecord.cognitiveLevel}"/> / <c:out value="${patientRecord.mmseScore}"/></td></tr>
                    <tr><th>Nguy cơ té ngã / đi lạc</th><td><c:out value="${patientRecord.fallRisk}"/> / <c:out value="${patientRecord.wanderingRisk}"/></td></tr>
                    <tr><th>Vận động / tự chăm sóc</th><td><c:out value="${patientRecord.mobilityLevel}"/> / <c:out value="${patientRecord.selfCareLevel}"/></td></tr>
                    <tr><th>Thói quen ăn uống / sở thích</th><td><c:out value="${patientRecord.dietHabits}"/> / <c:out value="${patientRecord.hobbies}"/></td></tr>
                </table></div>
                <div class="p-3 border-top"><h6 class="fw-bold">Chỉ số và ghi nhận sức khỏe gần đây</h6>
                    <c:choose><c:when test="${empty healthRecords}"><div class="text-muted">Chưa có ghi nhận sức khỏe.</div></c:when><c:otherwise>
                        <div class="table-responsive"><table class="table table-sm table-hover mb-0"><thead><tr><th>Loại</th><th>Thông tin</th><th>Thời gian</th><th>Trạng thái</th></tr></thead><tbody>
                            <c:forEach items="${healthRecords}" var="record"><tr><td><c:out value="${record.code}"/></td><td style="white-space:pre-wrap"><c:out value="${record.label}"/></td><td><c:out value="${record.secondary}"/></td><td><c:out value="${record.tertiary}"/></td></tr></c:forEach>
                        </tbody></table></div>
                    </c:otherwise></c:choose>
                </div>
            </div>
            <div class="card-medical mb-4"><div class="card-medical-header">TẠO KẾ HOẠCH CHĂM SÓC</div><div class="p-3">
                <form method="post" action="${pageContext.request.contextPath}/doctor/care-plans">
                    <input type="hidden" name="csrfToken" value="${csrfToken}"/><input type="hidden" name="patientId" value="${selectedPatientId}"/>
                    <label class="form-label" for="description">Mô tả kế hoạch</label>
                    <textarea class="form-control mb-3" id="description" name="description" rows="5" maxlength="4000" required placeholder="Nhập định hướng chăm sóc cho bệnh nhân..."></textarea>
                    <button class="btn btn-primary" type="submit">Lưu kế hoạch</button>
                </form>
            </div></div>
            <div class="card-medical"><div class="card-medical-header">LỊCH SỬ KẾ HOẠCH</div>
                <c:choose><c:when test="${empty plans}"><div class="p-3 text-muted">Bệnh nhân chưa có kế hoạch chăm sóc.</div></c:when><c:otherwise>
                    <div class="table-responsive"><table class="table table-hover align-middle mb-0"><thead><tr><th>Bác sĩ</th><th>Mô tả</th><th>Thời gian tạo</th></tr></thead><tbody>
                        <c:forEach items="${plans}" var="plan"><tr><td><c:out value="${plan.doctorName}"/></td><td style="white-space:pre-wrap"><c:out value="${plan.description}"/></td><td><fmt:formatDate value="${plan.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td></tr></c:forEach>
                    </tbody></table></div>
                </c:otherwise></c:choose>
            </div>
        </c:if>
    </main>
</div>
<jsp:include page="/views/common/footer.jsp" />
