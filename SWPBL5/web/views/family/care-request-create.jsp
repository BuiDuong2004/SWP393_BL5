<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Gửi yêu cầu hỗ trợ" />
    <jsp:param name="bodyClass" value="family-portal" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="family-care-request" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="dscc-admission-hero mb-4">
            <div class="row g-3 align-items-center">
                <div class="col-lg-8">
                    <span class="dscc-hero-badge mb-2">
                        <i class="bi bi-chat-heart-fill"></i>Kết nối Gia đình &amp; Đội ngũ Chăm sóc
                    </span>
                    <h4 class="fw-bold text-primary mb-2">GỬI YÊU CẦU HỖ TRỢ</h4>
                    <div class="dscc-hero-stats">
                        <div class="dscc-hero-stat">
                            <span class="dscc-hero-stat-icon"><i class="bi bi-heart-pulse"></i></span>
                            <div class="fw-semibold small text-dark">Chăm sóc riêng</div>
                        </div>
                        <div class="dscc-hero-stat">
                            <span class="dscc-hero-stat-icon"><i class="bi bi-chat-dots"></i></span>
                            <div class="fw-semibold small text-dark">Hỏi đáp Bác sĩ</div>
                        </div>
                        <div class="dscc-hero-stat">
                            <span class="dscc-hero-stat-icon"><i class="bi bi-bell-fill"></i></span>
                            <div class="fw-semibold small text-dark">Theo dõi sát sao</div>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <img src="${pageContext.request.contextPath}/assets/img/senior-care-lounge.jpg"
                         alt="Điều dưỡng tươi cười đo huyết áp và chăm sóc cụ bà"
                         class="dscc-hero-photo">
                </div>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-danger d-flex align-items-center mb-4" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                <div><c:out value="${error}" /></div>
            </div>
        </c:if>

        <div class="row g-4 align-items-start">
            <div class="col-xl-8 col-lg-7">
                <div class="card-medical shadow-sm">
                    <div class="p-4">
                        <form action="${pageContext.request.contextPath}/care/care-request" method="post" id="careRequestForm">
                            <div class="dscc-form-section mb-4">
                                <div class="d-flex align-items-center gap-2 fw-semibold text-primary mb-3">
                                    <span class="dscc-step-num">1</span>
                                    <span>Phân loại hỗ trợ &amp; chọn người thân</span>
                                </div>
                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label for="requestTypeSelect" class="form-label fw-semibold">Loại hỗ trợ <span class="text-danger">*</span></label>
                                        <select id="requestTypeSelect" name="requestType" class="form-select" required>
                                            <option value="CARE_REQUEST" ${defaultRequestType == 'CARE_REQUEST' ? 'selected' : ''}>Yêu cầu chăm sóc</option>
                                            <option value="QUESTION" ${defaultRequestType == 'QUESTION' ? 'selected' : ''}>Câu hỏi / Tư vấn</option>
                                            <option value="BEHAVIOR_CHANGE" ${defaultRequestType == 'BEHAVIOR_CHANGE' ? 'selected' : ''}>Báo thay đổi hành vi</option>
                                        </select>
                                    </div>
                                    <div class="col-md-6">
                                        <label for="linkedPatientSelect" class="form-label fw-semibold">
                                            Người thân đang ở viện <span id="patientReqMark" class="text-danger">*</span>
                                        </label>
                                        <select id="linkedPatientSelect" name="patientId" class="form-select" required>
                                            <option id="patientEmptyOption" value="">-- Chọn người thân --</option>
                                            <c:forEach var="lp" items="${linkedPatients}">
                                                <option value="${lp.id}" ${param.patientId == lp.id ? 'selected' : ''}>
                                                    <c:out value="${lp.patientCode}" /> - <c:out value="${lp.fullName}" /> (<c:out value="${lp.relationship}" />)
                                                </option>
                                            </c:forEach>
                                        </select>
                                        <c:if test="${empty linkedPatients}">
                                            <div class="form-text">Hiện chưa có người thân đang nội trú; bạn vẫn có thể chọn Câu hỏi / Tư vấn chung.</div>
                                        </c:if>
                                    </div>
                                </div>
                            </div>

                            <div class="dscc-form-section is-clean mb-4">
                                <div class="d-flex align-items-center gap-2 fw-semibold text-primary mb-3">
                                    <span class="dscc-step-num">2</span>
                                    <span>Nội dung chi tiết gửi đội ngũ phụ trách</span>
                                </div>
                                <div class="mb-3">
                                    <label for="titleInput" class="form-label fw-semibold">Tiêu đề <span class="text-danger">*</span></label>
                                    <input type="text" id="titleInput" name="title" class="form-control" required maxlength="200"
                                           value="<c:out value='${param.title}' />"
                                           placeholder="Tóm tắt ngắn gọn yêu cầu hoặc câu hỏi của bạn">
                                </div>

                                <div>
                                    <label for="contentInput" class="form-label fw-semibold">Nội dung yêu cầu / mô tả chi tiết <span class="text-danger">*</span></label>
                                    <textarea id="contentInput" name="content" rows="6" class="form-control" required
                                              placeholder="Mô tả cụ thể yêu cầu chăm sóc, câu hỏi gửi bác sĩ hoặc biểu hiện hành vi cần lưu ý..."><c:out value="${param.content}" /></textarea>
                                </div>
                            </div>

                            <div class="d-flex justify-content-end pt-1">
                                <button type="submit" class="btn btn-bm-primary px-4">
                                    <i class="bi bi-send-check me-2"></i>Gửi yêu cầu hỗ trợ
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            <div class="col-xl-4 col-lg-5">
                <div class="card-medical shadow-sm overflow-hidden">
                    <img src="${pageContext.request.contextPath}/assets/img/senior-family-visit.jpg"
                         alt="Người thân đồng hành cùng cụ bà rạng rỡ tại trung tâm"
                         class="dscc-life-photo">
                    <div class="p-4">
                        <span class="dscc-hero-badge mb-2">
                            <i class="bi bi-people-fill"></i>Luôn lắng nghe &amp; đồng hành
                        </span>
                        <h6 class="fw-bold text-primary mb-3">Gắn kết chặt chẽ với gia đình</h6>

                        <div class="d-flex gap-3 mb-3">
                            <span class="dscc-highlight-icon"><i class="bi bi-heart-pulse"></i></span>
                            <div>
                                <div class="fw-semibold small">Yêu cầu chăm sóc riêng</div>
                                <div class="text-muted small">Nhắn gửi nhu cầu ăn uống, nghỉ ngơi hoặc thói quen sinh hoạt riêng để điều dưỡng chăm sóc đúng ý cụ.</div>
                            </div>
                        </div>

                        <div class="d-flex gap-3 mb-3">
                            <span class="dscc-highlight-icon"><i class="bi bi-chat-dots"></i></span>
                            <div>
                                <div class="fw-semibold small">Tư vấn cùng Bác sĩ &amp; Quản lý</div>
                                <div class="text-muted small">Đặt câu hỏi về sức khỏe, thuốc men hoặc lịch sinh hoạt và nhận phản hồi trực tiếp trên cổng thông tin.</div>
                            </div>
                        </div>

                        <div class="d-flex gap-3">
                            <span class="dscc-highlight-icon"><i class="bi bi-shield-check"></i></span>
                            <div>
                                <div class="fw-semibold small">Theo dõi biến đổi sớm</div>
                                <div class="text-muted small">Cập nhật kịp thời các thay đổi về giấc ngủ, tâm lý hoặc trí nhớ để đội ngũ lưu tâm sát sao hơn.</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/views/common/footer.jsp" />
<script>
(function () {
    var typeEl = document.getElementById('requestTypeSelect');
    var patientEl = document.getElementById('linkedPatientSelect');
    var markEl = document.getElementById('patientReqMark');
    var emptyOpt = document.getElementById('patientEmptyOption');
    if (!typeEl || !patientEl) return;
    function syncPatientRule() {
        var isQuestion = typeEl.value === 'QUESTION';
        patientEl.required = !isQuestion;
        if (markEl) markEl.classList.toggle('d-none', isQuestion);
        if (emptyOpt) {
            emptyOpt.textContent = isQuestion ? '-- Yêu cầu chung --' : '-- Chọn người thân --';
        }
    }
    typeEl.addEventListener('change', syncPatientRule);
    syncPatientRule();
})();
</script>
