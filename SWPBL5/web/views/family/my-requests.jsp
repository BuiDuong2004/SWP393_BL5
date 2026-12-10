<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Yêu cầu của tôi" />
    <jsp:param name="bodyClass" value="family-portal" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="family-requests" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="mb-4">
            <h4 class="fw-bold text-primary mb-1">YÊU CẦU CỦA TÔI</h4>
            <p class="text-muted mb-0">Xem lại chi tiết đơn, chỉnh sửa hoặc hủy yêu cầu khi chưa chốt, theo dõi kết quả khám và tư vấn nội trú từ trung tâm.</p>
        </div>

        <c:if test="${param.msg == 'submitted'}">
            <div class="alert alert-success alert-dismissible fade show d-flex align-items-center mb-4" role="alert">
                <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                <div>Đã gửi hồ sơ đăng ký thành công! Bạn có thể xem chi tiết, sửa hoặc hủy đơn ngay bên dưới.</div>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${param.msg == 'edited'}">
            <div class="alert alert-success alert-dismissible fade show d-flex align-items-center mb-4" role="alert">
                <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                <div>Đã cập nhật nội dung yêu cầu thành công!</div>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${param.msg == 'cancelled'}">
            <div class="alert alert-warning alert-dismissible fade show d-flex align-items-center mb-4" role="alert">
                <i class="bi bi-x-circle-fill me-2 fs-5"></i>
                <div>Bạn đã hủy yêu cầu thành công.</div>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${not empty param.err}">
            <div class="alert alert-danger mb-4"><c:out value="${param.err}" /></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-danger d-flex align-items-center mb-4" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                <div><c:out value="${error}" /></div>
            </div>
        </c:if>

        <div class="card-medical">
            <div class="card-medical-header teal-accent">
                <span><i class="bi bi-list-check me-2"></i>DANH SÁCH YÊU CẦU ĐÃ GỬI</span>
                <span class="badge bg-primary-subtle text-primary">${myRequests.size()} yêu cầu</span>
            </div>

            <div class="p-3 border-bottom bg-light">
                <form action="${pageContext.request.contextPath}/care/care-requests" method="get" class="row g-2 align-items-end">
                    <div class="col-sm-4">
                        <label class="form-label small fw-medium mb-1">Loại yêu cầu</label>
                        <select name="filterType" class="form-select form-select-sm">
                            <option value="">Tất cả loại</option>
                            <option value="ADMISSION" ${filterType == 'ADMISSION' ? 'selected' : ''}>Đăng ký bệnh nhân mới</option>
                            <option value="CARE_REQUEST" ${filterType == 'CARE_REQUEST' ? 'selected' : ''}>Yêu cầu chăm sóc</option>
                            <option value="QUESTION" ${filterType == 'QUESTION' ? 'selected' : ''}>Câu hỏi</option>
                            <option value="BEHAVIOR_CHANGE" ${filterType == 'BEHAVIOR_CHANGE' ? 'selected' : ''}>Thay đổi hành vi</option>
                        </select>
                    </div>
                    <div class="col-sm-4">
                        <label class="form-label small fw-medium mb-1">Trạng thái xử lý</label>
                        <select name="filterStatus" class="form-select form-select-sm">
                            <option value="">Tất cả trạng thái</option>
                            <option value="SUBMITTED" ${filterStatus == 'SUBMITTED' ? 'selected' : ''}>Mới gửi</option>
                            <option value="RECEIVED" ${filterStatus == 'RECEIVED' ? 'selected' : ''}>Đã duyệt lịch / Tiếp nhận</option>
                            <option value="ASSESSING" ${filterStatus == 'ASSESSING' ? 'selected' : ''}>Đang khám / Đánh giá</option>
                            <option value="IN_PROGRESS" ${filterStatus == 'IN_PROGRESS' ? 'selected' : ''}>Đang xử lý</option>
                            <option value="ACCEPTED" ${filterStatus == 'ACCEPTED' ? 'selected' : ''}>Đã nhập nội trú</option>
                            <option value="RESOLVED" ${filterStatus == 'RESOLVED' ? 'selected' : ''}>Hoàn tất tư vấn</option>
                            <option value="REJECTED" ${filterStatus == 'REJECTED' ? 'selected' : ''}>Từ chối</option>
                            <option value="CLOSED" ${filterStatus == 'CLOSED' ? 'selected' : ''}>Đã đóng / Đã hủy</option>
                        </select>
                    </div>
                    <div class="col-sm-4 d-flex gap-2">
                        <button type="submit" class="btn btn-sm btn-bm-teal flex-grow-1">Lọc danh sách</button>
                        <a href="${pageContext.request.contextPath}/care/care-requests" class="btn btn-sm btn-outline-secondary" title="Đặt lại">
                            <i class="bi bi-x-lg"></i>
                        </a>
                    </div>
                </form>
            </div>

            <div class="p-3">
                <c:choose>
                    <c:when test="${empty myRequests}">
                        <div class="text-center text-muted py-5">
                            <i class="bi bi-inbox fs-2 d-block mb-2"></i>
                            <div class="mb-3">Bạn chưa gửi yêu cầu nào phù hợp điều kiện lọc.</div>
                            <a href="${pageContext.request.contextPath}/care/admission-request" class="btn btn-sm btn-bm-primary">
                                <i class="bi bi-send-plus me-1"></i>Đăng ký bệnh nhân mới
                            </a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="d-flex flex-column gap-3">
                            <c:forEach var="req" items="${myRequests}">
                                <div class="border rounded p-3 bg-white">
                                    <div class="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-2">
                                        <div class="d-flex flex-wrap align-items-center gap-2">
                                            <jsp:include page="/views/common/request-badges.jsp">
                                                <jsp:param name="kind" value="type" />
                                                <jsp:param name="value" value="${req.requestType}" />
                                            </jsp:include>
                                            <jsp:include page="/views/common/request-badges.jsp">
                                                <jsp:param name="kind" value="status" />
                                                <jsp:param name="value" value="${req.status}" />
                                            </jsp:include>
                                            <c:if test="${req.cancelledByFamily}">
                                                <span class="badge bg-secondary-subtle text-secondary-emphasis">Gia đình đã hủy</span>
                                            </c:if>
                                        </div>
                                        <small class="text-muted">
                                            <i class="bi bi-clock me-1"></i>
                                            <fmt:formatDate value="${req.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                        </small>
                                    </div>

                                    <h6 class="fw-bold mb-1"><c:out value="${req.title}" /></h6>
                                    <c:if test="${req.requestType == 'ADMISSION'}">
                                        <div class="small text-primary mb-1 d-flex flex-wrap align-items-center gap-2">
                                            <span>
                                                <i class="bi bi-person me-1"></i>Bệnh nhân:
                                                <strong><c:out value="${req.patientName}" /></strong>
                                                (<fmt:formatDate value="${req.patientDob}" pattern="dd/MM/yyyy" />)
                                            </span>
                                            <c:if test="${req.desiredAdmitDate != null}">
                                                <span>&mdash; Ngày vào / khám: <strong><fmt:formatDate value="${req.desiredAdmitDate}" pattern="dd/MM/yyyy" /></strong></span>
                                            </c:if>
                                            <span class="badge ${req.stayType == 'SHORT_TERM' ? 'bg-warning-subtle text-warning-emphasis' : 'bg-info-subtle text-info-emphasis'}">
                                                ${req.stayType == 'SHORT_TERM' ? 'Ngắn ngày' : 'Ở lâu dài'}
                                            </span>
                                            <c:if test="${req.expectedDepartureDate != null}">
                                                <span>&mdash; Ngày đi: <strong><fmt:formatDate value="${req.expectedDepartureDate}" pattern="dd/MM/yyyy" /></strong></span>
                                            </c:if>
                                            <c:if test="${not empty req.patientCode}">
                                                <span>&mdash; Mã BN: <span class="badge bg-success-subtle text-success"><c:out value="${req.patientCode}" /></span></span>
                                            </c:if>
                                        </div>
                                    </c:if>
                                    <c:if test="${not empty req.linkedPatientName and req.requestType != 'ADMISSION'}">
                                        <div class="small text-primary mb-1">
                                            <i class="bi bi-person-heart me-1"></i>Bệnh nhân: <strong><c:out value="${req.linkedPatientName}" /></strong> (<c:out value="${req.patientCode}" />)
                                        </div>
                                    </c:if>

                                    <p class="mb-2 text-muted small"><c:out value="${req.contentBody}" /></p>

                                    <c:if test="${req.hasAttachment}">
                                        <div class="mb-2 small">
                                            <a href="${pageContext.request.contextPath}/care/medical-file?requestId=${req.id}"
                                               target="_blank" class="btn btn-sm btn-outline-danger">
                                                <i class="bi bi-file-earmark-pdf-fill me-1"></i>Xem bệnh án PDF (<c:out value="${req.attachmentName}" />)
                                            </a>
                                        </div>
                                    </c:if>

                                    <c:if test="${not empty req.doctorName or not empty req.assignedStaffName}">
                                        <div class="small text-muted mb-2">
                                            <c:if test="${not empty req.doctorName}">
                                                <span class="me-3"><i class="bi bi-heart-pulse me-1"></i>Bác sĩ: <strong><c:out value="${req.doctorName}" /></strong></span>
                                            </c:if>
                                            <c:if test="${not empty req.assignedStaffName}">
                                                <span><i class="bi bi-person-badge me-1"></i>Phụ trách: <strong><c:out value="${req.assignedStaffName}" /></strong></span>
                                            </c:if>
                                        </div>
                                    </c:if>

                                    <c:if test="${not empty req.assessmentNote and req.requestType == 'ADMISSION'}">
                                        <div class="alert alert-info py-2 px-3 mb-2 small">
                                            <div class="fw-bold mb-1">
                                                <i class="bi bi-clipboard2-pulse me-1"></i>Hồ sơ kết quả khám từ Bác sĩ:
                                                <c:if test="${req.admissionAdvice == 'INPATIENT'}">
                                                    <span class="badge bg-primary ms-1">Đề xuất nhập nội trú</span>
                                                </c:if>
                                                <c:if test="${req.admissionAdvice == 'OUTPATIENT'}">
                                                    <span class="badge bg-success ms-1">Có thể chăm sóc tại nhà</span>
                                                </c:if>
                                            </div>
                                            <div><c:out value="${req.clinicalNoteBody}" /></div>
                                        </div>
                                    </c:if>

                                    <c:if test="${not empty req.response}">
                                        <div class="alert ${req.status == 'REJECTED' or req.cancelledByFamily ? 'alert-secondary' : 'alert-success'} py-2 px-3 mb-2 small">
                                            <div class="fw-bold mb-1">
                                                <i class="bi bi-reply-fill me-1"></i>Tư vấn &amp; Phản hồi từ trung tâm:
                                            </div>
                                            <div><c:out value="${req.response}" /></div>
                                            <c:if test="${req.respondedAt != null}">
                                                <div class="text-muted mt-1 small">
                                                    Cập nhật: <fmt:formatDate value="${req.respondedAt}" pattern="dd/MM/yyyy HH:mm" />
                                                </div>
                                            </c:if>
                                        </div>
                                    </c:if>

                                    <div class="d-flex flex-wrap justify-content-end gap-2 pt-2 border-top">
                                        <c:if test="${req.status == 'ACCEPTED' and req.patientId != null}">
                                            <a href="${pageContext.request.contextPath}/care/family-portal?patientId=${req.patientId}"
                                               class="btn btn-sm btn-outline-success">
                                                <i class="bi bi-house-heart me-1"></i>Xem hồ sơ người thân
                                            </a>
                                        </c:if>
                                        <c:if test="${req.status == 'SUBMITTED'}">
                                            <button type="button" class="btn btn-sm btn-outline-secondary"
                                                    data-bs-toggle="modal" data-bs-target="#editModal-${req.id}">
                                                <i class="bi bi-pencil-square me-1"></i>Chỉnh sửa
                                            </button>
                                        </c:if>
                                        <c:if test="${req.status == 'SUBMITTED' or req.status == 'RECEIVED' or req.status == 'ASSESSING' or req.status == 'IN_PROGRESS'}">
                                            <form action="${pageContext.request.contextPath}/care/care-requests" method="post" class="m-0">
                                                <input type="hidden" name="action" value="cancel">
                                                <input type="hidden" name="requestId" value="${req.id}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger"
                                                        onclick="return confirm('Bạn chắc chắn muốn hủy yêu cầu này?')">
                                                    <i class="bi bi-x-circle me-1"></i>Hủy yêu cầu
                                                </button>
                                            </form>
                                        </c:if>
                                        <button type="button" class="btn btn-sm btn-outline-primary"
                                                data-bs-toggle="modal" data-bs-target="#detailModal-${req.id}">
                                            <i class="bi bi-eye me-1"></i>Xem chi tiết đơn
                                        </button>
                                    </div>
                                </div>

                                <!-- Modal Chỉnh sửa đơn (chỉ khi SUBMITTED) -->
                                <c:if test="${req.status == 'SUBMITTED'}">
                                    <div class="modal fade" id="editModal-${req.id}" tabindex="-1" aria-hidden="true">
                                        <div class="modal-dialog modal-lg">
                                            <div class="modal-content">
                                                <form action="${pageContext.request.contextPath}/care/care-requests" method="post"
                                                      enctype="multipart/form-data">
                                                    <input type="hidden" name="action" value="edit">
                                                    <input type="hidden" name="requestId" value="${req.id}">
                                                    <div class="modal-header">
                                                        <h5 class="modal-title fw-bold text-primary">Chỉnh sửa yêu cầu</h5>
                                                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                                                    </div>
                                                    <div class="modal-body">
                                                        <c:choose>
                                                            <c:when test="${req.requestType == 'ADMISSION'}">
                                                                <input type="hidden" name="requestType" value="ADMISSION">
                                                                <div class="row g-3 mb-3">
                                                                    <div class="col-md-6">
                                                                        <label class="form-label small fw-semibold">Họ và tên bệnh nhân *</label>
                                                                        <input type="text" name="patientName" class="form-control" required maxlength="100"
                                                                               value="<c:out value='${req.patientName}' />">
                                                                    </div>
                                                                    <div class="col-md-3">
                                                                        <label class="form-label small fw-semibold">Ngày sinh *</label>
                                                                        <div class="input-group has-validation">
                                                                            <input type="text" id="editDobDisplay-${req.id}" class="form-control dscc-date-text"
                                                                                   maxlength="10" inputmode="numeric" autocomplete="off"
                                                                                   placeholder="dd/mm/yyyy" required
                                                                                   data-hidden-id="editDobInput-${req.id}"
                                                                                   data-picker-id="editDobPicker-${req.id}"
                                                                                   data-error-id="editDobError-${req.id}"
                                                                                   data-min="1900-01-01" data-max="${todayDate}"
                                                                                   data-min-msg="Ngày sinh không được dưới năm 1900."
                                                                                   data-max-msg="Ngày sinh không được quá hôm nay."
                                                                                   data-required="true">
                                                                            <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1">
                                                                                <i class="bi bi-calendar3"></i>
                                                                            </button>
                                                                            <input type="date" id="editDobPicker-${req.id}" class="visually-hidden"
                                                                                   min="1900-01-01" max="${todayDate}" tabindex="-1" aria-hidden="true">
                                                                            <div id="editDobError-${req.id}" class="invalid-feedback">Ngày sinh không hợp lệ.</div>
                                                                        </div>
                                                                        <input type="hidden" id="editDobInput-${req.id}" name="patientDob" value="${req.patientDob}">
                                                                    </div>
                                                                    <div class="col-md-3">
                                                                        <label class="form-label small fw-semibold">Giới tính *</label>
                                                                        <select name="patientGender" class="form-select" required>
                                                                            <option value="M" ${req.patientGender == 'M' ? 'selected' : ''}>Nam</option>
                                                                            <option value="F" ${req.patientGender == 'F' ? 'selected' : ''}>Nữ</option>
                                                                            <option value="O" ${req.patientGender == 'O' ? 'selected' : ''}>Khác</option>
                                                                        </select>
                                                                    </div>
                                                                    <div class="col-md-4">
                                                                        <label class="form-label small fw-semibold">Ngày hẹn khám / vào *</label>
                                                                        <div class="input-group has-validation">
                                                                            <input type="text" id="editAdmitDisplay-${req.id}" class="form-control dscc-date-text"
                                                                                   maxlength="10" inputmode="numeric" autocomplete="off"
                                                                                   placeholder="dd/mm/yyyy" required
                                                                                   data-hidden-id="editAdmitInput-${req.id}"
                                                                                   data-picker-id="editAdmitPicker-${req.id}"
                                                                                   data-error-id="editAdmitError-${req.id}"
                                                                                   data-min="${todayDate}" data-max="2099-12-31"
                                                                                   data-min-msg="Ngày hẹn khám không được ở quá khứ."
                                                                                   data-max-msg="Năm tối đa 2099."
                                                                                   data-required="true">
                                                                            <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1">
                                                                                <i class="bi bi-calendar3"></i>
                                                                            </button>
                                                                            <input type="date" id="editAdmitPicker-${req.id}" class="visually-hidden"
                                                                                   min="${todayDate}" max="2099-12-31" tabindex="-1" aria-hidden="true">
                                                                            <div id="editAdmitError-${req.id}" class="invalid-feedback">Ngày hẹn khám không hợp lệ.</div>
                                                                        </div>
                                                                        <input type="hidden" id="editAdmitInput-${req.id}" name="desiredAdmitDate" value="${req.desiredAdmitDate}">
                                                                    </div>
                                                                    <div class="col-md-4">
                                                                        <label class="form-label small fw-semibold">Hình thức lưu trú *</label>
                                                                        <select name="stayType" class="form-select dscc-stay-select"
                                                                                data-departure-input-id="editDepartureDisplay-${req.id}"
                                                                                data-departure-req-mark-id="editDepartureReqMark-${req.id}">
                                                                            <option value="LONG_TERM" ${req.stayType != 'SHORT_TERM' ? 'selected' : ''}>Ở lâu dài (Chưa ấn định ngày đi)</option>
                                                                            <option value="SHORT_TERM" ${req.stayType == 'SHORT_TERM' ? 'selected' : ''}>Ở ngắn ngày (Có ngày đón về)</option>
                                                                        </select>
                                                                    </div>
                                                                    <div class="col-md-4">
                                                                        <label class="form-label small fw-semibold">
                                                                            Ngày dự kiến đi <span id="editDepartureReqMark-${req.id}" class="text-danger ${req.stayType == 'SHORT_TERM' ? '' : 'd-none'}">*</span>
                                                                        </label>
                                                                        <div class="input-group has-validation">
                                                                            <input type="text" id="editDepartureDisplay-${req.id}" class="form-control dscc-date-text"
                                                                                   maxlength="10" inputmode="numeric" autocomplete="off"
                                                                                   placeholder="dd/mm/yyyy" ${req.stayType == 'SHORT_TERM' ? 'required' : ''}
                                                                                   data-hidden-id="editDepartureInput-${req.id}"
                                                                                   data-picker-id="editDeparturePicker-${req.id}"
                                                                                   data-error-id="editDepartureError-${req.id}"
                                                                                   data-min="${todayDate}" data-max="2099-12-31"
                                                                                   data-min-msg="Ngày dự kiến đi không được ở quá khứ."
                                                                                   data-max-msg="Năm tối đa 2099."
                                                                                   data-after-id="editAdmitInput-${req.id}"
                                                                                   data-after-msg="Ngày dự kiến đi phải sau hoặc bằng ngày vào."
                                                                                   data-required="${req.stayType == 'SHORT_TERM' ? 'true' : 'false'}">
                                                                            <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1">
                                                                                <i class="bi bi-calendar3"></i>
                                                                            </button>
                                                                            <input type="date" id="editDeparturePicker-${req.id}" class="visually-hidden"
                                                                                   min="${todayDate}" max="2099-12-31" tabindex="-1" aria-hidden="true">
                                                                            <div id="editDepartureError-${req.id}" class="invalid-feedback">Ngày dự kiến đi không hợp lệ.</div>
                                                                        </div>
                                                                        <input type="hidden" id="editDepartureInput-${req.id}" name="expectedDepartureDate" value="${req.expectedDepartureDate}">
                                                                    </div>
                                                                    <div class="col-12">
                                                                        <label class="form-label small fw-semibold">Thay file bệnh án PDF (&lt; 10MB)</label>
                                                                        <input type="file" name="medicalFile" class="form-control dscc-pdf-input"
                                                                               accept=".pdf,application/pdf" data-error-id="editPdfErr-${req.id}">
                                                                        <div id="editPdfErr-${req.id}" class="invalid-feedback">Chỉ nhận PDF nhỏ hơn 10MB.</div>
                                                                    </div>
                                                                </div>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <div class="row g-3 mb-3">
                                                                    <div class="col-md-6">
                                                                        <label class="form-label small fw-semibold">Loại hỗ trợ *</label>
                                                                        <select name="requestType" class="form-select" required>
                                                                            <option value="CARE_REQUEST" ${req.requestType == 'CARE_REQUEST' ? 'selected' : ''}>Yêu cầu chăm sóc</option>
                                                                            <option value="QUESTION" ${req.requestType == 'QUESTION' ? 'selected' : ''}>Câu hỏi / Tư vấn</option>
                                                                            <option value="BEHAVIOR_CHANGE" ${req.requestType == 'BEHAVIOR_CHANGE' ? 'selected' : ''}>Báo thay đổi hành vi</option>
                                                                        </select>
                                                                    </div>
                                                                    <div class="col-md-6">
                                                                        <label class="form-label small fw-semibold">Người thân liên quan</label>
                                                                        <select name="patientId" class="form-select">
                                                                            <option value="">-- Yêu cầu chung --</option>
                                                                            <c:forEach var="lp" items="${linkedPatients}">
                                                                                <option value="${lp.id}" ${req.patientId == lp.id ? 'selected' : ''}>
                                                                                    <c:out value="${lp.patientCode}" /> - <c:out value="${lp.fullName}" />
                                                                                </option>
                                                                            </c:forEach>
                                                                        </select>
                                                                    </div>
                                                                </div>
                                                            </c:otherwise>
                                                        </c:choose>
                                                        <div class="mb-3">
                                                            <label class="form-label small fw-semibold">Tiêu đề *</label>
                                                            <input type="text" name="title" class="form-control" required maxlength="200"
                                                                   value="<c:out value='${req.title}' />">
                                                        </div>
                                                        <div>
                                                            <label class="form-label small fw-semibold">Nội dung chi tiết *</label>
                                                            <textarea name="content" rows="4" class="form-control" required><c:out value="${req.contentBody}" /></textarea>
                                                        </div>
                                                    </div>
                                                    <div class="modal-footer">
                                                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                                                        <button type="submit" class="btn btn-bm-primary">Lưu thay đổi</button>
                                                    </div>
                                                </form>
                                            </div>
                                        </div>
                                    </div>
                                </c:if>

                                <!-- Modal Chi tiết đơn đã gửi -->
                                <div class="modal fade" id="detailModal-${req.id}" tabindex="-1" aria-hidden="true">
                                    <div class="modal-dialog modal-lg">
                                        <div class="modal-content">
                                            <div class="modal-header">
                                                <div class="d-flex flex-wrap align-items-center gap-2">
                                                    <h5 class="modal-title fw-bold text-primary mb-0">Chi tiết yêu cầu</h5>
                                                    <jsp:include page="/views/common/request-badges.jsp">
                                                        <jsp:param name="kind" value="type" />
                                                        <jsp:param name="value" value="${req.requestType}" />
                                                    </jsp:include>
                                                    <jsp:include page="/views/common/request-badges.jsp">
                                                        <jsp:param name="kind" value="status" />
                                                        <jsp:param name="value" value="${req.status}" />
                                                    </jsp:include>
                                                </div>
                                                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                                            </div>
                                            <div class="modal-body">
                                                <div class="row g-3 mb-3">
                                                    <div class="col-md-6">
                                                        <div class="small text-muted">Tiêu đề đơn</div>
                                                        <div class="fw-bold"><c:out value="${req.title}" /></div>
                                                    </div>
                                                    <div class="col-md-6">
                                                        <div class="small text-muted">Thời gian gửi</div>
                                                        <div class="fw-medium">
                                                            <fmt:formatDate value="${req.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                                        </div>
                                                    </div>
                                                </div>

                                                <c:choose>
                                                    <c:when test="${req.requestType == 'ADMISSION'}">
                                                        <div class="border rounded p-3 bg-light mb-3">
                                                            <div class="fw-semibold text-primary small mb-2">
                                                                <i class="bi bi-person-vcard me-1"></i>Thông tin người bệnh &amp; lịch hẹn khám
                                                            </div>
                                                            <div class="row g-2 small">
                                                                <div class="col-sm-6">
                                                                    <span class="text-muted">Họ và tên:</span>
                                                                    <strong><c:out value="${req.patientName}" /></strong>
                                                                </div>
                                                                <div class="col-sm-3">
                                                                    <span class="text-muted">Ngày sinh:</span>
                                                                    <strong><fmt:formatDate value="${req.patientDob}" pattern="dd/MM/yyyy" /></strong>
                                                                </div>
                                                                <div class="col-sm-3">
                                                                    <span class="text-muted">Giới tính:</span>
                                                                    <strong>
                                                                        <c:choose>
                                                                            <c:when test="${req.patientGender == 'M'}">Nam</c:when>
                                                                            <c:when test="${req.patientGender == 'F'}">Nữ</c:when>
                                                                            <c:otherwise>Khác</c:otherwise>
                                                                        </c:choose>
                                                                    </strong>
                                                                </div>
                                                                <div class="col-sm-4">
                                                                    <span class="text-muted">Ngày hẹn khám / vào:</span>
                                                                    <strong>
                                                                        <c:choose>
                                                                            <c:when test="${req.desiredAdmitDate != null}">
                                                                                <fmt:formatDate value="${req.desiredAdmitDate}" pattern="dd/MM/yyyy" />
                                                                            </c:when>
                                                                            <c:otherwise>Chưa chọn</c:otherwise>
                                                                        </c:choose>
                                                                    </strong>
                                                                </div>
                                                                <div class="col-sm-4">
                                                                    <span class="text-muted">Hình thức lưu trú:</span>
                                                                    <strong>${req.stayType == 'SHORT_TERM' ? 'Ở ngắn ngày' : 'Ở lâu dài'}</strong>
                                                                </div>
                                                                <div class="col-sm-4">
                                                                    <span class="text-muted">Ngày dự kiến đi:</span>
                                                                    <strong>
                                                                        <c:choose>
                                                                            <c:when test="${req.expectedDepartureDate != null}">
                                                                                <fmt:formatDate value="${req.expectedDepartureDate}" pattern="dd/MM/yyyy" />
                                                                            </c:when>
                                                                            <c:otherwise>${req.stayType == 'SHORT_TERM' ? 'Chưa chọn' : 'Không ấn định (lâu dài)'}</c:otherwise>
                                                                        </c:choose>
                                                                    </strong>
                                                                </div>
                                                                <c:if test="${not empty req.patientCode}">
                                                                    <div class="col-sm-6">
                                                                        <span class="text-muted">Mã hồ sơ nội trú:</span>
                                                                        <span class="badge bg-success-subtle text-success"><c:out value="${req.patientCode}" /></span>
                                                                    </div>
                                                                </c:if>
                                                            </div>
                                                        </div>
                                                    </c:when>
                                                    <c:when test="${not empty req.linkedPatientName}">
                                                        <div class="border rounded p-3 bg-light mb-3 small">
                                                            <span class="text-muted">Người thân liên quan:</span>
                                                            <strong class="text-primary"><c:out value="${req.linkedPatientName}" /></strong>
                                                            (<c:out value="${req.patientCode}" />)
                                                        </div>
                                                    </c:when>
                                                </c:choose>

                                                <div class="mb-3">
                                                    <div class="small text-muted mb-1">Nội dung chi tiết &amp; tiền sử / lưu ý</div>
                                                    <div class="border rounded p-3 bg-white text-break"><c:out value="${req.contentBody}" /></div>
                                                </div>

                                                <c:if test="${req.hasAttachment}">
                                                    <div class="mb-3">
                                                        <a href="${pageContext.request.contextPath}/care/medical-file?requestId=${req.id}"
                                                           target="_blank" class="btn btn-sm btn-outline-danger">
                                                            <i class="bi bi-file-earmark-pdf-fill me-1"></i>Mở file bệnh án PDF (<c:out value="${req.attachmentName}" />)
                                                        </a>
                                                    </div>
                                                </c:if>

                                                <div class="border rounded p-3 bg-light">
                                                    <div class="fw-semibold text-primary small mb-2">
                                                        <i class="bi bi-diagram-3 me-1"></i>Tiến trình xử lý tại trung tâm
                                                    </div>
                                                    <div class="row g-2 small mb-2">
                                                        <div class="col-sm-4">
                                                            <span class="text-muted">Quản lý duyệt lịch:</span>
                                                            <strong><c:out value="${not empty req.managerName ? req.managerName : 'Chờ tiếp nhận'}" /></strong>
                                                        </div>
                                                        <div class="col-sm-4">
                                                            <span class="text-muted">Bác sĩ khám:</span>
                                                            <strong><c:out value="${not empty req.doctorName ? req.doctorName : 'Chưa phân công'}" /></strong>
                                                        </div>
                                                        <div class="col-sm-4">
                                                            <span class="text-muted">Nhân viên xử lý:</span>
                                                            <strong><c:out value="${not empty req.assignedStaffName ? req.assignedStaffName : 'Chưa phân công'}" /></strong>
                                                        </div>
                                                    </div>

                                                    <c:if test="${not empty req.assessmentNote}">
                                                        <div class="border-top pt-2 mt-2 small">
                                                            <div class="fw-semibold text-primary">
                                                                Kết quả khám của Bác sĩ gửi về:
                                                                <c:if test="${req.admissionAdvice == 'INPATIENT'}">
                                                                    <span class="badge bg-primary ms-1">Đề xuất nhập nội trú</span>
                                                                </c:if>
                                                                <c:if test="${req.admissionAdvice == 'OUTPATIENT'}">
                                                                    <span class="badge bg-success ms-1">Có thể chăm sóc tại nhà</span>
                                                                </c:if>
                                                            </div>
                                                            <c:if test="${req.hasClinicalScores}">
                                                                <div class="text-muted my-1">
                                                                    Nhận thức: <strong>${req.cognitiveLevel}</strong> |
                                                                    MMSE: <strong>${req.mmseScore != null ? req.mmseScore : '--'}/30</strong> |
                                                                    Đi lại: <strong>${req.mobilityLevel}</strong> |
                                                                    Tự chăm sóc: <strong>${req.selfCareLevel}</strong>
                                                                </div>
                                                            </c:if>
                                                            <div class="text-break"><c:out value="${req.clinicalNoteBody}" /></div>
                                                            <c:if test="${req.assessedAt != null}">
                                                                <div class="text-muted">
                                                                    Lúc <fmt:formatDate value="${req.assessedAt}" pattern="dd/MM/yyyy HH:mm" />
                                                                </div>
                                                            </c:if>
                                                        </div>
                                                    </c:if>

                                                    <div class="border-top pt-2 mt-2 small">
                                                        <div class="fw-semibold text-success">Tư vấn &amp; Kết quả từ trung tâm:</div>
                                                        <c:choose>
                                                            <c:when test="${not empty req.response}">
                                                                <div class="text-break"><c:out value="${req.response}" /></div>
                                                                <c:if test="${req.respondedAt != null}">
                                                                    <div class="text-muted">
                                                                        Cập nhật: <fmt:formatDate value="${req.respondedAt}" pattern="dd/MM/yyyy HH:mm" />
                                                                    </div>
                                                                </c:if>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <div class="text-muted">Đơn của bạn đang chờ trung tâm duyệt lịch khám / phản hồi.</div>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </div>
                                                </div>
                                            </div>
                                            <div class="modal-footer">
                                                <c:if test="${req.status == 'ACCEPTED' and req.patientId != null}">
                                                    <a href="${pageContext.request.contextPath}/care/family-portal?patientId=${req.patientId}"
                                                       class="btn btn-bm-teal">
                                                        <i class="bi bi-house-heart me-1"></i>Mở Cổng Family
                                                    </a>
                                                </c:if>
                                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </main>
</div>

<script src="${pageContext.request.contextPath}/assets/js/dscc-date.js"></script>
<jsp:include page="/views/common/footer.jsp" />
