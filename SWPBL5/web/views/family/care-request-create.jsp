<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Gửi Care Request" />
    <jsp:param name="bodyClass" value="family-portal" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="family-care-request" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="mb-4">
            <h4 class="fw-bold text-primary mb-1">GỬI CARE REQUEST</h4>
            <p class="text-muted mb-0">Gửi yêu cầu chăm sóc, câu hỏi tư vấn hoặc báo thay đổi hành vi cho người thân đang ở trung tâm.</p>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-danger d-flex align-items-center mb-4" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                <div><c:out value="${error}" /></div>
            </div>
        </c:if>

        <div class="row justify-content-center">
            <div class="col-lg-9 col-xl-8">
                <div class="card-medical">
                    <div class="card-medical-header">
                        <span><i class="bi bi-chat-square-heart-fill me-2"></i>THÔNG TIN CARE REQUEST</span>
                    </div>
                    <div class="p-4">
                        <form action="${pageContext.request.contextPath}/care/care-request" method="post" id="careRequestForm">
                            <div class="row g-3 mb-3">
                                <div class="col-md-6">
                                    <label for="requestTypeSelect" class="form-label fw-semibold">Loại hỗ trợ <span class="text-danger">*</span></label>
                                    <select id="requestTypeSelect" name="requestType" class="form-select" required>
                                        <option value="CARE_REQUEST" ${defaultRequestType == 'CARE_REQUEST' ? 'selected' : ''}>Yêu cầu chăm sóc (Care Request)</option>
                                        <option value="QUESTION" ${defaultRequestType == 'QUESTION' ? 'selected' : ''}>Câu hỏi / Tư vấn (Question)</option>
                                        <option value="BEHAVIOR_CHANGE" ${defaultRequestType == 'BEHAVIOR_CHANGE' ? 'selected' : ''}>Báo thay đổi hành vi (Behavior Change)</option>
                                    </select>
                                </div>
                                <div class="col-md-6">
                                    <label for="linkedPatientSelect" class="form-label fw-semibold">Người thân đang ở trung tâm</label>
                                    <select id="linkedPatientSelect" name="patientId" class="form-select">
                                        <option value="">-- Yêu cầu chung / Chưa gắn hồ sơ --</option>
                                        <c:forEach var="lp" items="${linkedPatients}">
                                            <option value="${lp.id}" ${param.patientId == lp.id ? 'selected' : ''}>
                                                <c:out value="${lp.patientCode}" /> - <c:out value="${lp.fullName}" /> (<c:out value="${lp.relationship}" />)
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="titleInput" class="form-label fw-semibold">Tiêu đề <span class="text-danger">*</span></label>
                                <input type="text" id="titleInput" name="title" class="form-control" required maxlength="200"
                                       value="<c:out value='${param.title}' />"
                                       placeholder="Tóm tắt ngắn gọn yêu cầu hoặc câu hỏi của bạn">
                            </div>

                            <div class="mb-4">
                                <label for="contentInput" class="form-label fw-semibold">Nội dung yêu cầu / mô tả chi tiết <span class="text-danger">*</span></label>
                                <textarea id="contentInput" name="content" rows="5" class="form-control" required
                                          placeholder="Mô tả cụ thể yêu cầu chăm sóc, câu hỏi gửi bác sĩ hoặc biểu hiện hành vi cần lưu ý..."><c:out value="${param.content}" /></textarea>
                            </div>

                            <div class="d-flex justify-content-end">
                                <button type="submit" class="btn btn-bm-primary px-4">
                                    <i class="bi bi-send-check me-1"></i>Gửi Care Request
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/views/common/footer.jsp" />
