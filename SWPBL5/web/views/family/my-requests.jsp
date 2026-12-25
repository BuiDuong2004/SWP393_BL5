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
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-3">
            <div class="d-flex align-items-center gap-2">
                <h4 class="fw-bold text-primary mb-0">YÊU CẦU CỦA TÔI</h4>
                <span class="badge bg-primary-subtle text-primary rounded-pill px-2 py-1">${myRequests.size()} yêu cầu</span>
            </div>

            <form action="${pageContext.request.contextPath}/care/care-requests" method="get"
                  class="dscc-compact-filter d-flex flex-wrap align-items-center gap-2">
                <c:if test="${not empty filterStatus}">
                    <input type="hidden" name="filterStatus" value="<c:out value='${filterStatus}' />">
                </c:if>
                <select name="filterType" class="form-select form-select-sm dscc-filter-select" aria-label="Lọc theo loại yêu cầu">
                    <option value="">Tất cả loại</option>
                    <option value="ADMISSION" ${filterType == 'ADMISSION' ? 'selected' : ''}>Đăng ký bệnh nhân mới</option>
                    <option value="CARE_REQUEST" ${filterType == 'CARE_REQUEST' ? 'selected' : ''}>Yêu cầu chăm sóc</option>
                    <option value="QUESTION" ${filterType == 'QUESTION' ? 'selected' : ''}>Câu hỏi</option>
                    <option value="BEHAVIOR_CHANGE" ${filterType == 'BEHAVIOR_CHANGE' ? 'selected' : ''}>Thay đổi hành vi</option>
                </select>
                <div class="input-group input-group-sm has-validation dscc-date-filter">
                    <input type="text" id="filterFromDisplay" class="form-control dscc-date-text"
                           maxlength="10" inputmode="numeric" autocomplete="off"
                           placeholder="Từ dd/mm/yyyy" aria-label="Từ ngày"
                           data-hidden-id="filterFromInput"
                           data-picker-id="filterFromPicker"
                           data-error-id="filterFromError"
                           data-min="2020-01-01" data-max="${todayDate}"
                           data-min-msg="Từ ngày không hợp lệ."
                           data-max-msg="Từ ngày không được vượt quá hôm nay."
                           data-required="false">
                    <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1" title="Chọn từ ngày">
                        <i class="bi bi-calendar3"></i>
                    </button>
                    <input type="date" id="filterFromPicker" class="visually-hidden"
                           min="2020-01-01" max="${todayDate}" tabindex="-1" aria-hidden="true">
                    <div id="filterFromError" class="invalid-feedback">Từ ngày không hợp lệ.</div>
                </div>
                <input type="hidden" id="filterFromInput" name="fromDate" value="<c:out value='${fromDate}' />">

                <div class="input-group input-group-sm has-validation dscc-date-filter">
                    <input type="text" id="filterToDisplay" class="form-control dscc-date-text"
                           maxlength="10" inputmode="numeric" autocomplete="off"
                           placeholder="Đến dd/mm/yyyy" aria-label="Đến ngày"
                           data-hidden-id="filterToInput"
                           data-picker-id="filterToPicker"
                           data-error-id="filterToError"
                           data-min="2020-01-01" data-max="${todayDate}"
                           data-after-id="filterFromInput"
                           data-after-msg="Đến ngày phải bằng hoặc sau Từ ngày."
                           data-min-msg="Đến ngày không hợp lệ."
                           data-max-msg="Đến ngày không được vượt quá hôm nay."
                           data-required="false">
                    <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1" title="Chọn đến ngày">
                        <i class="bi bi-calendar3"></i>
                    </button>
                    <input type="date" id="filterToPicker" class="visually-hidden"
                           min="2020-01-01" max="${todayDate}" tabindex="-1" aria-hidden="true">
                    <div id="filterToError" class="invalid-feedback">Đến ngày không hợp lệ.</div>
                </div>
                <input type="hidden" id="filterToInput" name="toDate" value="<c:out value='${toDate}' />">

                <button type="submit" class="btn btn-sm btn-bm-primary px-3">
                    <i class="bi bi-search me-1"></i>Tìm kiếm
                </button>
                <c:if test="${not empty filterType or not empty filterStatus or not empty fromDate or not empty toDate}">
                    <a href="${pageContext.request.contextPath}/care/care-requests" class="btn btn-sm btn-outline-secondary" title="Đặt lại tìm kiếm">
                        <i class="bi bi-arrow-counterclockwise"></i>
                    </a>
                </c:if>
            </form>
        </div>

        <c:url var="allChipUrl" value="/care/care-requests">
            <c:if test="${not empty filterType}"><c:param name="filterType" value="${filterType}" /></c:if>
            <c:if test="${not empty fromDate}"><c:param name="fromDate" value="${fromDate}" /></c:if>
            <c:if test="${not empty toDate}"><c:param name="toDate" value="${toDate}" /></c:if>
        </c:url>
        <c:url var="subChipUrl" value="/care/care-requests">
            <c:param name="filterStatus" value="SUBMITTED" />
            <c:if test="${not empty filterType}"><c:param name="filterType" value="${filterType}" /></c:if>
            <c:if test="${not empty fromDate}"><c:param name="fromDate" value="${fromDate}" /></c:if>
            <c:if test="${not empty toDate}"><c:param name="toDate" value="${toDate}" /></c:if>
        </c:url>
        <c:url var="actChipUrl" value="/care/care-requests">
            <c:param name="filterStatus" value="ACTIVE" />
            <c:if test="${not empty filterType}"><c:param name="filterType" value="${filterType}" /></c:if>
            <c:if test="${not empty fromDate}"><c:param name="fromDate" value="${fromDate}" /></c:if>
            <c:if test="${not empty toDate}"><c:param name="toDate" value="${toDate}" /></c:if>
        </c:url>
        <c:url var="doneChipUrl" value="/care/care-requests">
            <c:param name="filterStatus" value="DONE" />
            <c:if test="${not empty filterType}"><c:param name="filterType" value="${filterType}" /></c:if>
            <c:if test="${not empty fromDate}"><c:param name="fromDate" value="${fromDate}" /></c:if>
            <c:if test="${not empty toDate}"><c:param name="toDate" value="${toDate}" /></c:if>
        </c:url>
        <c:url var="endChipUrl" value="/care/care-requests">
            <c:param name="filterStatus" value="ENDED" />
            <c:if test="${not empty filterType}"><c:param name="filterType" value="${filterType}" /></c:if>
            <c:if test="${not empty fromDate}"><c:param name="fromDate" value="${fromDate}" /></c:if>
            <c:if test="${not empty toDate}"><c:param name="toDate" value="${toDate}" /></c:if>
        </c:url>
        <div class="d-flex flex-wrap gap-2 mb-4">
            <a href="${allChipUrl}"
               class="dscc-chip-link ${empty filterStatus ? 'active' : ''}">
                <i class="bi bi-grid-fill"></i>Tất cả
            </a>
            <a href="${subChipUrl}"
               class="dscc-chip-link ${filterStatus == 'SUBMITTED' ? 'active' : ''}">
                <i class="bi bi-hourglass-split"></i>Chờ tiếp nhận
            </a>
            <a href="${actChipUrl}"
               class="dscc-chip-link ${filterStatus == 'ACTIVE' ? 'active' : ''}">
                <i class="bi bi-clipboard2-pulse"></i>Đang xử lý
            </a>
            <a href="${doneChipUrl}"
               class="dscc-chip-link ${filterStatus == 'DONE' ? 'active' : ''}">
                <i class="bi bi-check-circle"></i>Hoàn tất
            </a>
            <a href="${endChipUrl}"
               class="dscc-chip-link ${filterStatus == 'ENDED' ? 'active' : ''}">
                <i class="bi bi-x-circle"></i>Đã đóng
            </a>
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
        <jsp:include page="/views/common/error-alerts.jsp">
            <jsp:param name="dbErrMsg" value="Hệ thống gặp lỗi khi xử lý yêu cầu. Vui lòng thử lại sau." />
        </jsp:include>

        <c:choose>
            <c:when test="${empty myRequests}">
                <div class="card-medical text-center text-muted py-5 px-3">
                    <i class="bi bi-inbox fs-1 text-primary opacity-50 d-block mb-2"></i>
                    <div class="fw-semibold mb-1">Chưa có yêu cầu nào phù hợp</div>
                    <div class="small mb-3">Bạn có thể thay đổi bộ lọc ở góc trên hoặc gửi hồ sơ mới.</div>
                    <div>
                        <a href="${pageContext.request.contextPath}/care/admission-request" class="btn btn-sm btn-bm-primary px-3">
                            <i class="bi bi-send-plus me-1"></i>Đăng ký bệnh nhân mới
                        </a>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="row row-cols-1 row-cols-xl-2 g-3">
                    <c:forEach var="req" items="${myRequests}">
                        <c:set var="cardAccentClass"
                               value="${req.status == 'ACCEPTED' or req.status == 'RESOLVED' ? 'is-accepted' : (req.status == 'ASSESSING' or req.status == 'IN_PROGRESS' ? 'is-assessing' : (req.status == 'REJECTED' or req.status == 'CLOSED' or req.cancelledByFamily ? 'is-muted' : ''))}" />
                        <div class="col">
                            <div class="dscc-req-card h-100 d-flex flex-column ${cardAccentClass}">
                                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
                                    <div class="d-flex flex-wrap align-items-center gap-1">
                                        <jsp:include page="/views/common/request-badges.jsp">
                                            <jsp:param name="kind" value="type" />
                                            <jsp:param name="value" value="${req.requestType}" />
                                        </jsp:include>
                                        <jsp:include page="/views/common/request-badges.jsp">
                                            <jsp:param name="kind" value="status" />
                                            <jsp:param name="value" value="${req.status}" />
                                        </jsp:include>
                                        <c:if test="${req.requestType == 'ADMISSION'}">
                                            <span class="badge ${req.stayType == 'SHORT_TERM' ? 'bg-warning-subtle text-warning-emphasis' : 'bg-info-subtle text-info-emphasis'}">
                                                ${req.stayType == 'SHORT_TERM' ? 'Ngắn ngày' : 'Ở lâu dài'}
                                            </span>
                                        </c:if>
                                        <c:if test="${req.cancelledByFamily}">
                                            <span class="badge bg-secondary-subtle text-secondary-emphasis">Gia đình đã hủy</span>
                                        </c:if>
                                    </div>
                                    <small class="text-muted">
                                        <i class="bi bi-clock me-1"></i>
                                        <fmt:formatDate value="${req.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                    </small>
                                </div>

                                <h6 class="fw-bold text-dark mb-2"><c:out value="${req.title}" /></h6>

                                <c:if test="${req.requestType == 'ADMISSION' or not empty req.linkedPatientName or not empty req.doctorName or not empty req.assignedStaffName}">
                                    <div class="dscc-req-meta d-flex flex-wrap align-items-center column-gap-3 row-gap-1 mb-2 text-secondary">
                                        <c:if test="${req.requestType == 'ADMISSION'}">
                                            <span>
                                                <i class="bi bi-person text-primary me-1"></i>
                                                <strong class="text-dark"><c:out value="${req.patientName}" /></strong>
                                                (<fmt:formatDate value="${req.patientDob}" pattern="dd/MM/yyyy" />)
                                            </span>
                                            <c:if test="${req.desiredAdmitDate != null}">
                                                <span>
                                                    <i class="bi bi-calendar-event text-primary me-1"></i>Vào:
                                                    <strong class="text-dark"><fmt:formatDate value="${req.desiredAdmitDate}" pattern="dd/MM/yyyy" /></strong>
                                                </span>
                                            </c:if>
                                            <c:if test="${req.expectedDepartureDate != null}">
                                                <span>
                                                    <i class="bi bi-calendar-check text-primary me-1"></i>Đi:
                                                    <strong class="text-dark"><fmt:formatDate value="${req.expectedDepartureDate}" pattern="dd/MM/yyyy" /></strong>
                                                </span>
                                            </c:if>
                                            <c:if test="${not empty req.roomPreference}">
                                                <span>
                                                    <i class="bi bi-door-open text-primary me-1"></i>
                                                    <strong class="text-dark"><c:out value="${req.roomPreference}" /></strong>
                                                </span>
                                            </c:if>
                                            <c:if test="${not empty req.assignedBedLabel}">
                                                <span><i class="bi bi-door-open text-primary me-1"></i>Phòng / giường hiện tại: <strong class="text-dark"><c:out value="${req.assignedBedLabel}" /></strong></span>
                                            </c:if>
                                            <c:if test="${empty req.roomPreference and not empty req.preferredBedLabel}">
                                                <span>
                                                    <i class="bi bi-door-open text-primary me-1"></i>
                                                    <strong class="text-dark"><c:out value="${req.preferredBedLabel}" /></strong>
                                                </span>
                                            </c:if>
                                        </c:if>
                                        <c:if test="${not empty req.linkedPatientName and req.requestType != 'ADMISSION'}">
                                            <span>
                                                <i class="bi bi-person-heart text-primary me-1"></i>
                                                <strong class="text-dark"><c:out value="${req.linkedPatientName}" /></strong>
                                            </span>
                                        </c:if>
                                        <c:if test="${not empty req.doctorName}">
                                            <span><i class="bi bi-heart-pulse text-primary me-1"></i>BS: <strong class="text-dark"><c:out value="${req.doctorName}" /></strong></span>
                                        </c:if>
                                        <c:if test="${not empty req.assignedStaffName}">
                                            <span><i class="bi bi-person-badge text-primary me-1"></i>Phụ trách: <strong class="text-dark"><c:out value="${req.assignedStaffName}" /></strong></span>
                                        </c:if>
                                    </div>
                                </c:if>

                                <p class="mb-2 text-muted dscc-req-body"><c:out value="${req.contentBody}" /></p>

                                <c:if test="${req.hasAttachment}">
                                    <div class="mb-2">
                                        <a href="${pageContext.request.contextPath}/care/medical-file?requestId=${req.id}"
                                           class="btn btn-sm btn-outline-primary rounded-pill px-3 dscc-pdf-pill"
                                           title="<c:out value='${req.attachmentName}' />">
                                            <i class="bi bi-file-earmark-word-fill me-1"></i>Bệnh án (.docx)
                                        </a>
                                    </div>
                                </c:if>

                                <c:if test="${not empty req.assessmentNote and req.requestType == 'ADMISSION'}">
                                    <div class="dscc-callout dscc-callout-info mb-2">
                                        <div class="fw-bold mb-1">
                                            <i class="bi bi-clipboard2-pulse me-1"></i>Kết quả khám từ Bác sĩ:
                                            <c:if test="${req.admissionAdvice == 'INPATIENT'}">
                                                <span class="badge bg-primary ms-1">Đủ điều kiện tiếp nhận</span>
                                            </c:if>
                                            <c:if test="${req.admissionAdvice == 'OUTPATIENT'}">
                                                <span class="badge bg-warning text-dark ms-1">Cần theo dõi thêm</span>
                                            </c:if>
                                        </div>
                                        <div><c:out value="${req.clinicalNoteBody}" /></div>
                                    </div>
                                </c:if>

                                <c:if test="${not empty req.response}">
                                    <div class="dscc-callout ${req.status == 'REJECTED' or req.cancelledByFamily ? 'dscc-callout-muted' : 'dscc-callout-success'} mb-2">
                                        <div class="fw-bold mb-1">
                                            <i class="bi bi-reply-fill me-1"></i>Phản hồi từ trung tâm:
                                        </div>
                                        <div><c:out value="${req.response}" /></div>
                                        <c:if test="${req.respondedAt != null}">
                                            <div class="text-muted mt-1 small">
                                                Cập nhật: <fmt:formatDate value="${req.respondedAt}" pattern="dd/MM/yyyy HH:mm" />
                                            </div>
                                        </c:if>
                                    </div>
                                </c:if>

                                <div class="d-flex flex-wrap justify-content-end gap-2 pt-2 mt-auto border-top">
                                    <c:if test="${req.status == 'ACCEPTED' and req.patientId != null}">
                                        <a href="${pageContext.request.contextPath}/care/family-portal?patientId=${req.patientId}"
                                           class="btn btn-sm btn-outline-success">
                                            <i class="bi bi-house-heart me-1"></i>Hồ sơ người thân
                                        </a>
                                    </c:if>
                                    <c:if test="${req.status == 'SUBMITTED'}">
                                        <button type="button" class="btn btn-sm btn-outline-secondary"
                                                data-bs-toggle="modal" data-bs-target="#editModal-${req.id}">
                                            <i class="bi bi-pencil-square me-1"></i>Sửa
                                        </button>
                                    </c:if>
                                    <c:if test="${req.status == 'SUBMITTED' or req.status == 'RECEIVED' or req.status == 'ASSESSING' or req.status == 'IN_PROGRESS'}">
                                        <form action="${pageContext.request.contextPath}/care/care-requests" method="post" class="m-0">
                                            <input type="hidden" name="csrfToken" value="${csrfToken}">
                                            <input type="hidden" name="action" value="cancel">
                                            <input type="hidden" name="requestId" value="${req.id}">
                                            <button type="submit" class="btn btn-sm btn-outline-danger"
                                                    onclick="return confirm('Bạn chắc chắn muốn hủy yêu cầu này?')">
                                                <i class="bi bi-x-circle me-1"></i>Hủy
                                            </button>
                                        </form>
                                    </c:if>
                                    <button type="button" class="btn btn-sm btn-outline-primary"
                                            data-bs-toggle="modal" data-bs-target="#detailModal-${req.id}">
                                        <i class="bi bi-eye me-1"></i>Chi tiết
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
                                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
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
                                                                                   data-min="1900-01-01" data-max="${maxBirthDate}"
                                                                                   data-min-msg="Ngày sinh không được dưới năm 1900."
                                                                                   data-max-msg="Bệnh nhân phải từ 18 tuổi trở lên."
                                                                                   data-required="true">
                                                                            <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1">
                                                                                <i class="bi bi-calendar3"></i>
                                                                            </button>
                                                                            <input type="date" id="editDobPicker-${req.id}" class="visually-hidden"
                                                                                   min="1900-01-01" max="${maxBirthDate}" tabindex="-1" aria-hidden="true">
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
                                                                        <label class="form-label small fw-semibold">Số CCCD (12 số) *</label>
                                                                        <input type="text" name="idCardNo" class="form-control" required minlength="12" maxlength="12" pattern="\d{12}" inputmode="numeric" title="Số CCCD phải gồm đúng 12 chữ số" value="<c:out value='${req.idCardNo}' />" placeholder="12 chữ số">
                                                                    </div>
                                                                    <div class="col-md-8">
                                                                        <label class="form-label small fw-semibold">Địa chỉ *</label>
                                                                        <input type="text" name="address" class="form-control" required maxlength="255" value="<c:out value='${req.address}' />" placeholder="Địa chỉ thường trú / liên hệ">
                                                                    </div>
                                                                    <div class="col-md-4">
                                                                        <label class="form-label small fw-semibold">Ngày dự kiến vào viện *</label>
                                                                        <div class="input-group has-validation">
                                                                            <input type="text" id="editAdmitDisplay-${req.id}" class="form-control dscc-date-text"
                                                                                   maxlength="10" inputmode="numeric" autocomplete="off"
                                                                                   placeholder="dd/mm/yyyy" required
                                                                                   data-hidden-id="editAdmitInput-${req.id}"
                                                                                   data-picker-id="editAdmitPicker-${req.id}"
                                                                                   data-error-id="editAdmitError-${req.id}"
                                                                                   data-min="${todayDate}" data-max="2099-12-31"
                                                                                   data-min-msg="Ngày dự kiến vào viện không được ở quá khứ."
                                                                                   data-max-msg="Năm tối đa 2099."
                                                                                   data-required="true">
                                                                            <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1">
                                                                                <i class="bi bi-calendar3"></i>
                                                                            </button>
                                                                            <input type="date" id="editAdmitPicker-${req.id}" class="visually-hidden"
                                                                                   min="${todayDate}" max="2099-12-31" tabindex="-1" aria-hidden="true">
                                                                            <div id="editAdmitError-${req.id}" class="invalid-feedback">Ngày dự kiến vào viện không hợp lệ.</div>
                                                                        </div>
                                                                        <input type="hidden" id="editAdmitInput-${req.id}" name="desiredAdmitDate" value="${req.desiredAdmitDate}">
                                                                    </div>
                                                                    <div class="col-md-4">
                                                                        <label class="form-label small fw-semibold">Hình thức lưu trú *</label>
                                                                        <select name="stayType" class="form-select dscc-stay-select"
                                                                                data-departure-input-id="editDepartureDisplay-${req.id}"
                                                                                data-departure-req-mark-id="editDepartureReqMark-${req.id}">
                                                                            <option value="LONG_TERM" ${req.stayType != 'SHORT_TERM' ? 'selected' : ''}>Ở lâu dài</option>
                                                                            <option value="SHORT_TERM" ${req.stayType == 'SHORT_TERM' ? 'selected' : ''}>Ở ngắn ngày</option>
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
                                                                    <div class="col-md-6">
                                                                        <label class="form-label small fw-semibold">Nhu cầu phòng</label>
                                                                        <select name="roomPreference" class="form-select">
                                                                            <option value="">-- Vui lòng chọn --</option>
                                                                            <c:forEach var="opt" items="${roomPreferenceOptions}">
                                                                                <option value="${opt.code}" ${req.roomPreference == opt.label ? 'selected' : ''}>
                                                                                    <c:out value="${opt.label}" />
                                                                                </option>
                                                                            </c:forEach>
                                                                        </select>
                                                                    </div>
                                                                    <div class="col-md-6">
                                                                        <div class="d-flex justify-content-between align-items-center flex-wrap gap-1 mb-2">
                                                                            <label class="form-label small fw-semibold mb-0">Thay file bệnh án (.docx)</label>
                                                                            <a href="${pageContext.request.contextPath}/assets/templates/Mau_03_Ho_So_Kham_Benh.docx"
                                                                               download="Mau_Benh_An.docx"
                                                                               class="small fw-semibold text-primary text-decoration-none">
                                                                                <i class="bi bi-download me-1"></i>Mẫu bệnh án
                                                                            </a>
                                                                        </div>
                                                                        <input type="file" name="medicalFile" class="form-control dscc-docx-autofill"
                                                                               data-check-url="${pageContext.request.contextPath}/care/check-exam-file"
                                                                               accept=".docx,application/vnd.openxmlformats-officedocument.wordprocessingml.document">
                                                                        <div class="form-text text-success d-none dscc-docx-ok">
                                                                            <i class="bi bi-check-circle-fill me-1"></i>Đã đọc bệnh án (.docx) và cập nhật thông tin vào form.
                                                                        </div>
                                                                        <div class="invalid-feedback dscc-docx-error">
                                                                            Chỉ chấp nhận file Word (.docx) đúng biểu mẫu, dung lượng nhỏ hơn 10MB.
                                                                        </div>
                                                                    </div>
                                                                </div>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <div class="row g-3 mb-3">
                                                                    <div class="col-md-6">
                                                                        <label class="form-label small fw-semibold">Loại hỗ trợ *</label>
                                                                        <select name="requestType" class="form-select dscc-care-type-select"
                                                                                data-patient-select-id="editPatientSelect-${req.id}" required>
                                                                            <option value="CARE_REQUEST" ${req.requestType == 'CARE_REQUEST' ? 'selected' : ''}>Yêu cầu chăm sóc</option>
                                                                            <option value="QUESTION" ${req.requestType == 'QUESTION' ? 'selected' : ''}>Câu hỏi / Tư vấn</option>
                                                                            <option value="BEHAVIOR_CHANGE" ${req.requestType == 'BEHAVIOR_CHANGE' ? 'selected' : ''}>Báo thay đổi hành vi</option>
                                                                        </select>
                                                                    </div>
                                                                    <div class="col-md-6">
                                                                        <label class="form-label small fw-semibold">Người thân đang ở viện</label>
                                                                        <select id="editPatientSelect-${req.id}" name="patientId" class="form-select">
                                                                            <option value="">-- Chọn người thân / Yêu cầu chung --</option>
                                                                            <c:forEach var="lp" items="${linkedPatients}">
                                                                                <option value="${lp.id}" ${req.patientId == lp.id ? 'selected' : ''}>
                                                                                    <c:out value="${lp.fullName}" />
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
                                                                <i class="bi bi-person-vcard me-1"></i>Thông tin người bệnh &amp; thời gian lưu trú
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
                                                                    <span class="text-muted">Ngày dự kiến vào:</span>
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
                                                                <c:if test="${not empty req.roomPreference or not empty req.preferredBedLabel}">
                                                                    <div class="col-sm-6">
                                                                        <span class="text-muted">Nhu cầu phòng:</span>
                                                                        <strong class="text-primary">
                                                                            <c:out value="${not empty req.roomPreference ? req.roomPreference : req.preferredBedLabel}" />
                                                                        </strong>
                                                                    </div>
                                                                </c:if>
                                                                <c:if test="${not empty req.idCardNo}">
                                                                    <div class="col-sm-4">
                                                                        <span class="text-muted">Số CCCD:</span>
                                                                        <strong><c:out value="${req.idCardNo}" /></strong>
                                                                    </div>
                                                                </c:if>
                                                                <c:if test="${not empty req.address}">
                                                                    <div class="col-sm-8">
                                                                        <span class="text-muted">Địa chỉ:</span>
                                                                        <strong><c:out value="${req.address}" /></strong>
                                                                    </div>
                                                                </c:if>
                                                            </div>
                                                        </div>
                                                    </c:when>
                                                    <c:when test="${not empty req.linkedPatientName}">
                                                        <div class="border rounded p-3 bg-light mb-3 small">
                                                            <span class="text-muted">Người thân liên quan:</span>
                                                            <strong class="text-primary"><c:out value="${req.linkedPatientName}" /></strong>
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
                                                           class="btn btn-sm btn-outline-primary">
                                                            <i class="bi bi-file-earmark-word-fill me-1"></i>Tải bệnh án (.docx) (<c:out value="${req.attachmentName}" />)
                                                        </a>
                                                    </div>
                                                </c:if>

                                                <div class="border rounded p-3 bg-light">
                                                    <div class="fw-semibold text-primary small mb-2">
                                                        <i class="bi bi-diagram-3 me-1"></i>Tiến trình xử lý tại trung tâm
                                                    </div>
                                                    <div class="row g-2 small mb-2">
                                                        <div class="col-sm-4">
                                                            <span class="text-muted">Quản lý tiếp nhận:</span>
                                                            <strong><c:out value="${not empty req.managerName ? req.managerName : 'Chờ tiếp nhận'}" /></strong>
                                                        </div>
                                                        <div class="col-sm-4">
                                                            <span class="text-muted">Bác sĩ đánh giá:</span>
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
                                                                    <span class="badge bg-primary ms-1">Đủ điều kiện tiếp nhận</span>
                                                                </c:if>
                                                                <c:if test="${req.admissionAdvice == 'OUTPATIENT'}">
                                                                    <span class="badge bg-warning text-dark ms-1">Cần theo dõi thêm</span>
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
                                                                <div class="text-muted">Đơn của bạn đang chờ Quản lý xem xét duyệt tiếp nhận / phản hồi.</div>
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
                        </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
    </main>
</div>

<script src="${pageContext.request.contextPath}/assets/js/dscc-date.js"></script>
<jsp:include page="/views/common/footer.jsp" />
