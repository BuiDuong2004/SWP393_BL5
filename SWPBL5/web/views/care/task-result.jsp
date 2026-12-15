<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Ghi nhận kết quả thực hiện" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="care-task-result" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-0">GHI NHẬN KẾT QUẢ THỰC HIỆN</h4>
            </div>
        </div>

        <c:if test="${not empty error}"><div class="alert alert-danger mb-4"><i class="bi bi-x-circle-fill me-2"></i><c:out value="${error}"/></div></c:if>
        <c:if test="${param.r == 'saved'}"><div class="alert alert-success mb-4"><i class="bi bi-check-circle-fill me-2"></i>Đã lưu kết quả.</div></c:if>
        <c:if test="${param.r == 'locked'}"><div class="alert alert-warning mb-4"><i class="bi bi-exclamation-triangle-fill me-2"></i>Nhiệm vụ đã được ghi nhận hoặc không thuộc về bạn.</div></c:if>
        <c:if test="${param.r == 'invalid'}"><div class="alert alert-danger mb-4"><i class="bi bi-x-circle-fill me-2"></i>Vui lòng chọn kết quả. Nếu từ chối hoặc bỏ lỡ thì phải ghi lý do.</div></c:if>

        <form method="get" action="${pageContext.request.contextPath}/care/task-result" class="row g-2 mb-4">
            <div class="col-md-6">
                <select name="taskId" class="form-select" onchange="this.form.submit()">
                    <option value="">-- Chọn nhiệm vụ cần ghi nhận --</option>
                    <c:forEach var="t" items="${tasks}">
                        <option value="${t.id}" ${t.id == param.taskId ? 'selected' : ''}>
                            <fmt:formatDate value="${t.scheduled_at}" pattern="dd/MM HH:mm"/> - <c:out value="${t.patient_name}"/> - <c:out value="${t.title}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
        </form>

        <c:if test="${not empty task}">
            <div class="card-medical mb-4">
                <div class="card-medical-header">
                    <span><i class="bi bi-clipboard2-check-fill me-2"></i>THÔNG TIN NHIỆM VỤ</span>
                </div>
                <div class="table-responsive">
                    <table class="table table-sm table-hover align-middle mb-0">
                        <tr><th class="ps-3" style="width:240px">Bệnh nhân</th><td><c:out value="${task.patient_name}"/> (<c:out value="${task.patient_code}"/>)</td></tr>
                        <tr><th class="ps-3">Nhiệm vụ</th><td><c:out value="${task.title}"/></td></tr>
                        <tr><th class="ps-3">Giờ dự kiến</th><td><fmt:formatDate value="${task.scheduled_at}" pattern="HH:mm dd/MM/yyyy"/></td></tr>
                    </table>
                </div>
            </div>

            <div class="card-medical mb-3">
                <div class="card-medical-header">
                    <span><i class="bi bi-pencil-square me-2"></i>KẾT QUẢ THỰC HIỆN</span>
                </div>
                <form method="post" action="${pageContext.request.contextPath}/care/task-result" class="p-4">
                    <input type="hidden" name="taskId" value="${task.id}">
                    <div class="mb-3">
                        <label class="form-label fw-medium">Kết quả</label>
                        <select name="status" class="form-select" required>
                            <option value="">-- Chọn --</option>
                            <option value="DONE">Hoàn thành</option>
                            <option value="REFUSED">Bệnh nhân từ chối</option>
                            <option value="MISSED">Bỏ lỡ</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-medium">Tình trạng bệnh nhân</label>
                        <input type="text" name="patient_condition" maxlength="255" class="form-control">
                    </div>
                    <div class="mb-4">
                        <label class="form-label fw-medium">Ghi chú (bắt buộc nếu từ chối hoặc bỏ lỡ)</label>
                        <textarea name="result_note" rows="3" class="form-control"></textarea>
                    </div>
                    <button class="btn btn-bm-primary" type="submit"><i class="bi bi-save me-1"></i>Lưu kết quả</button>
                </form>
            </div>
        </c:if>
    </main>
</div>
<jsp:include page="/views/common/footer.jsp"/>