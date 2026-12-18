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

         <form method="get" action="${pageContext.request.contextPath}/care/task-result" class="row g-2 mb-3 align-items-end">
           <div class="col-md-5">
             <label class="form-label fw-semibold">Tìm kiếm</label>
             <input type="text" name="q" value="<c:out value='${param.q}'/>" class="form-control"
                    placeholder="Tên bệnh nhân, mã BN, tên nhiệm vụ...">
           </div>
           <div class="col-md-2">
             <label class="form-label fw-semibold">Từ ngày</label>
             <input type="date" name="from" value="${param.from}" class="form-control">
           </div>
           <div class="col-md-2">
             <label class="form-label fw-semibold">Đến ngày</label>
             <input type="date" name="to" value="${param.to}" class="form-control">
           </div>
           <div class="col-md-3 d-flex gap-2">
             <button class="btn btn-primary" type="submit">Tìm</button>
             <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/care/task-result">Xóa lọc</a>
           </div>
         </form>

         <div class="card mb-3"><div class="card-header">Nhiệm vụ chưa ghi nhận (${tasks.size()})</div>
           <table class="table table-sm table-hover align-middle mb-0">
             <thead class="table-light"><tr><th>Giờ dự kiến</th><th>Bệnh nhân</th><th>Nhiệm vụ</th><th></th></tr></thead>
             <tbody>
               <c:forEach var="t" items="${tasks}">
                 <c:url var="pickUrl" value="/care/task-result">
                   <c:param name="taskId" value="${t.id}"/>
                   <c:param name="q" value="${param.q}"/>
                   <c:param name="from" value="${param.from}"/>
                   <c:param name="to" value="${param.to}"/>
                 </c:url>
                 <tr class="${t.id == param.taskId ? 'table-active' : ''}">
                   <td><fmt:formatDate value="${t.scheduled_at}" pattern="dd/MM HH:mm"/></td>
                   <td><c:out value="${t.patient_name}"/> <small>(<c:out value="${t.patient_code}"/>)</small></td>
                   <td><c:out value="${t.title}"/></td>
                   <td><a class="btn btn-sm btn-primary" href="${pickUrl}">Chọn</a></td>
                 </tr>
               </c:forEach>
               <c:if test="${empty tasks}"><tr><td colspan="4" class="text-muted">Không có nhiệm vụ phù hợp.</td></tr></c:if>
             </tbody>
           </table>
         </div>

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