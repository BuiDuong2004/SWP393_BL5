<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Yêu cầu gia đình" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="care-family-requests" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-0">YÊU CẦU GIA ĐÌNH ĐƯỢC GIAO</h4>
            </div>
        </div>

        <c:if test="${param.msg == 'saved'}">
            <div class="alert alert-success alert-dismissible fade show mb-4">
                <i class="bi bi-check-circle-fill me-2"></i>Đã gửi phản hồi xử lý yêu cầu thành công!
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <jsp:include page="/views/common/error-alerts.jsp">
            <jsp:param name="dbErrMsg" value="Hệ thống gặp lỗi khi lưu phản hồi xử lý. Vui lòng thử lại sau." />
        </jsp:include>

        <div class="card-medical">
            <div class="card-medical-header">
                <span><i class="bi bi-chat-left-heart-fill me-2"></i>DANH SÁCH YÊU CẦU CẦN XỬ LÝ</span>
                <form action="${pageContext.request.contextPath}/care/family-requests" method="get" class="d-flex gap-2">
                    <select name="filterType" class="form-select form-select-sm" onchange="this.form.submit()">
                        <option value="">Tất cả loại</option>
                        <option value="CARE_REQUEST" ${filterType == 'CARE_REQUEST' ? 'selected' : ''}>Yêu cầu chăm sóc</option>
                        <option value="QUESTION" ${filterType == 'QUESTION' ? 'selected' : ''}>Câu hỏi</option>
                        <option value="BEHAVIOR_CHANGE" ${filterType == 'BEHAVIOR_CHANGE' ? 'selected' : ''}>Thay đổi hành vi</option>
                    </select>
                </form>
            </div>

            <div class="p-3">
                <div class="table-responsive">
                    <table class="table table-medical table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Loại &amp; Trạng thái</th>
                                <th>Bệnh nhân &amp; Người nhà</th>
                                <th>Nội dung yêu cầu</th>
                                <th>Xử lý &amp; Phản hồi</th>
                                <th class="text-end">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty staffRequests}">
                                    <tr>
                                        <td colspan="5" class="text-center text-muted py-4">Hiện chưa có yêu cầu gia đình nào được giao cho bạn.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="req" items="${staffRequests}">
                                        <tr>
                                            <td>
                                                <div class="mb-1">
                                                    <jsp:include page="/views/common/request-badges.jsp">
                                                        <jsp:param name="kind" value="type" />
                                                        <jsp:param name="value" value="${req.requestType}" />
                                                    </jsp:include>
                                                </div>
                                                <jsp:include page="/views/common/request-badges.jsp">
                                                    <jsp:param name="kind" value="status" />
                                                    <jsp:param name="value" value="${req.status}" />
                                                </jsp:include>
                                                <div class="small text-muted mt-1">
                                                    <fmt:formatDate value="${req.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                                </div>
                                            </td>
                                            <td>
                                                <c:if test="${not empty req.linkedPatientName}">
                                                    <div class="fw-bold text-primary"><c:out value="${req.linkedPatientName}" /></div>
                                                    <div class="small text-muted"><c:out value="${req.patientCode}" /></div>
                                                </c:if>
                                                <div class="small text-muted">Người gửi: <c:out value="${req.familyName}" /></div>
                                                <c:if test="${not empty req.familyPhone}">
                                                    <div class="small text-muted">SĐT: <c:out value="${req.familyPhone}" /></div>
                                                </c:if>
                                            </td>
                                            <td>
                                                <div class="fw-bold"><c:out value="${req.title}" /></div>
                                                <div class="small text-muted"><c:out value="${req.contentBody}" /></div>
                                            </td>
                                            <td class="small">
                                                <c:if test="${not empty req.clinicalNoteBody}">
                                                    <div class="text-primary mb-1">BS tư vấn: <c:out value="${req.clinicalNoteBody}" /></div>
                                                </c:if>
                                                <c:if test="${not empty req.staffReplyNote}">
                                                    <div class="fw-medium text-success">NV phản hồi: <c:out value="${req.staffReplyNote}" /></div>
                                                </c:if>
                                                <c:if test="${not empty req.staffReplyNote and req.status == 'IN_PROGRESS'}">
                                                    <div class="text-warning-emphasis mt-1">Đã gửi phản hồi (chờ Bác sĩ tư vấn)</div>
                                                </c:if>
                                                <c:if test="${not empty req.response and empty req.clinicalNoteBody and empty req.staffReplyNote}">
                                                    <div class="mt-1">Phản hồi: <c:out value="${req.response}" /></div>
                                                </c:if>
                                            </td>
                                            <td class="text-end">
                                                <c:if test="${req.status != 'ACCEPTED' and req.status != 'RESOLVED' and req.status != 'REJECTED' and req.status != 'CLOSED' and empty req.staffReplyNote}">
                                                    <button type="button" class="btn btn-sm btn-bm-primary"
                                                            data-bs-toggle="modal" data-bs-target="#replyModal-${req.id}">
                                                        <i class="bi bi-reply-fill me-1"></i>Phản hồi
                                                    </button>
                                                </c:if>
                                            </td>
                                        </tr>

                                        <div class="modal fade" id="replyModal-${req.id}" tabindex="-1" aria-hidden="true">
                                            <div class="modal-dialog modal-lg">
                                                <div class="modal-content">
                                                    <form action="${pageContext.request.contextPath}/care/family-requests" method="post">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                        <input type="hidden" name="requestId" value="${req.id}">
                                                        <div class="modal-header">
                                                            <h5 class="modal-title fw-bold text-primary">Phản hồi yêu cầu gia đình</h5>
                                                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                                                        </div>
                                                        <div class="modal-body">
                                                            <div class="mb-3 p-3 rounded bg-light small">
                                                                <div class="fw-bold"><c:out value="${req.title}" /></div>
                                                                <div><c:out value="${req.contentBody}" /></div>
                                                            </div>
                                                            <c:if test="${not empty req.clinicalNoteBody}">
                                                                <div class="alert alert-info small py-2 mb-3">
                                                                    <strong>Ý kiến của Bác sĩ:</strong> <c:out value="${req.clinicalNoteBody}" />
                                                                </div>
                                                            </c:if>
                                                            <div>
                                                                <label class="form-label fw-semibold small">Nội dung phản hồi / kết quả thực hiện *</label>
                                                                <textarea name="staffNote" rows="4" class="form-control" maxlength="250" required
                                                                          placeholder="Nhập thông tin giải đáp cho gia đình hoặc kết quả chăm sóc đã thực hiện..."></textarea>
                                                            </div>
                                                        </div>
                                                        <div class="modal-footer">
                                                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                                                            <button type="submit" class="btn btn-bm-primary">Gửi phản hồi</button>
                                                        </div>
                                                    </form>
                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/views/common/footer.jsp" />
