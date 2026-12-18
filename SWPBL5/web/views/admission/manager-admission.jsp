<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Đánh giá & Quyết định tiếp nhận" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="manager-admission" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-0">ĐÁNH GIÁ &amp; QUYẾT ĐỊNH TIẾP NHẬN</h4>
            </div>
            <div class="d-flex gap-2">
                <a href="${pageContext.request.contextPath}/manager/care-requests" class="btn btn-outline-primary">
                    <i class="bi bi-inbox me-1"></i>Hàng đợi yêu cầu
                </a>
                <a href="${pageContext.request.contextPath}/manager/patients" class="btn btn-bm-teal">
                    <i class="bi bi-person-lines-fill me-1"></i>Hồ sơ bệnh nhân
                </a>
            </div>
        </div>

        <c:if test="${param.msg == 'approved'}">
            <div class="alert alert-success alert-dismissible fade show mb-4">
                <i class="bi bi-check-circle-fill me-2"></i>
                Đã tiếp nhận người cao tuổi, tạo hồ sơ &amp; xếp giường thành công!
                <a href="${pageContext.request.contextPath}/manager/patients?id=${param.patientId}" class="alert-link ms-2">Xem hồ sơ vừa tạo &rarr;</a>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${param.msg == 'rejected'}">
            <div class="alert alert-warning alert-dismissible fade show mb-4">
                <i class="bi bi-x-circle-fill me-2"></i>Đã từ chối yêu cầu tiếp nhận và gửi thông báo tới gia đình.
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${not empty param.err}">
            <div class="alert alert-danger mb-4"><c:out value="${param.err}" /></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-danger mb-4"><c:out value="${error}" /></div>
        </c:if>

        <!-- Sức chứa thực tế từ v_admission_capacity -->
        <c:if test="${capacity != null}">
            <div class="row g-3 mb-3">
                <div class="col-sm-6 col-xl-3">
                    <div class="stat-card">
                        <div>
                            <div class="text-muted small fw-semibold">Giường trống</div>
                            <div class="fs-4 fw-bold text-primary">${capacity.freeBeds} / ${capacity.totalBeds}</div>
                        </div>
                        <span class="stat-card-icon bg-primary-subtle text-primary"><i class="bi bi-hospital-fill"></i></span>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="stat-card">
                        <div>
                            <div class="text-muted small fw-semibold">Đang lưu trú tại viện</div>
                            <div class="fs-4 fw-bold text-info">${capacity.activePatients}</div>
                        </div>
                        <span class="stat-card-icon bg-info-subtle text-info-emphasis"><i class="bi bi-person-check-fill"></i></span>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="stat-card">
                        <div>
                            <div class="text-muted small fw-semibold">Suất chăm sóc còn trống</div>
                            <div class="fs-4 fw-bold text-success">${capacity.freeCaregiverSlots}</div>
                        </div>
                        <span class="stat-card-icon bg-success-subtle text-success"><i class="bi bi-people-fill"></i></span>
                    </div>
                </div>
                <div class="col-sm-6 col-xl-3">
                    <div class="stat-card">
                        <div>
                            <div class="text-muted small fw-semibold">Có thể tiếp nhận thêm</div>
                            <div class="fs-4 fw-bold ${capacity.canAdmitMore > 0 ? 'text-success' : 'text-danger'}">
                                ${capacity.canAdmitMore} bệnh nhân
                            </div>
                        </div>
                        <span class="stat-card-icon ${capacity.canAdmitMore > 0 ? 'bg-success-subtle text-success' : 'bg-danger-subtle text-danger'}">
                            <i class="bi bi-shield-check"></i>
                        </span>
                    </div>
                </div>
            </div>

            <c:if test="${capacity.canAdmitMore <= 0}">
                <div class="alert alert-warning d-flex align-items-center mb-4 small">
                    <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                    <div>
                        <strong>Cảnh báo sức chứa:</strong> Trung tâm hiện chưa thể tiếp nhận thêm bệnh nhân mới
                        (Giường trống: <strong>${capacity.freeBeds}</strong>, Suất chăm sóc còn: <strong>${capacity.freeCaregiverSlots}</strong>).
                        Vui lòng kiểm tra phòng/giường hoặc phân bổ thêm nhân sự trước khi duyệt tiếp nhận.
                    </div>
                </div>
            </c:if>
        </c:if>

        <div class="card-medical">
            <div class="card-medical-header">
                <span><i class="bi bi-clipboard2-check-fill me-2"></i>DANH SÁCH YÊU CẦU XIN TIẾP NHẬN</span>
                <form action="${pageContext.request.contextPath}/manager/admission" method="get" class="d-flex gap-2">
                    <select name="filterStatus" class="form-select form-select-sm" onchange="this.form.submit()">
                        <option value="">Tất cả trạng thái</option>
                        <option value="SUBMITTED" ${filterStatus == 'SUBMITTED' ? 'selected' : ''}>Mới gửi</option>
                        <option value="RECEIVED" ${filterStatus == 'RECEIVED' ? 'selected' : ''}>Đã tiếp nhận</option>
                        <option value="ASSESSING" ${filterStatus == 'ASSESSING' ? 'selected' : ''}>Đang đánh giá</option>
                        <option value="ACCEPTED" ${filterStatus == 'ACCEPTED' ? 'selected' : ''}>Đã chấp nhận</option>
                        <option value="REJECTED" ${filterStatus == 'REJECTED' ? 'selected' : ''}>Đã từ chối</option>
                    </select>
                </form>
            </div>

            <div class="p-3">
                <div class="table-responsive">
                    <table class="table table-medical table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Trạng thái</th>
                                <th>Người bệnh</th>
                                <th>Nội dung &amp; Tiền sử</th>
                                <th>Kết quả / Phản hồi</th>
                                <th class="text-end">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty admissionRequests}">
                                    <tr>
                                        <td colspan="5" class="text-center text-muted py-4">Chưa có yêu cầu xin tiếp nhận nào.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="req" items="${admissionRequests}">
                                        <tr>
                                            <td>
                                                <jsp:include page="/views/common/request-badges.jsp">
                                                    <jsp:param name="kind" value="status" />
                                                    <jsp:param name="value" value="${req.status}" />
                                                </jsp:include>
                                                <div class="small text-muted mt-1"><fmt:formatDate value="${req.createdAt}" pattern="dd/MM/yyyy HH:mm" /></div>
                                            </td>
                                            <td class="text-nowrap">
                                                <div class="fw-bold text-primary"><c:out value="${req.patientName}" /></div>
                                                <div class="small text-muted">
                                                    Sinh: <fmt:formatDate value="${req.patientDob}" pattern="dd/MM/yyyy" />
                                                </div>
                                                <div class="small text-muted">
                                                    Giới tính:
                                                    <c:choose>
                                                        <c:when test="${req.patientGender == 'M'}">Nam</c:when>
                                                        <c:when test="${req.patientGender == 'F'}">Nữ</c:when>
                                                        <c:otherwise>Khác</c:otherwise>
                                                    </c:choose>
                                                </div>
                                                <c:if test="${not empty req.familyPhone}">
                                                    <div class="small text-muted">SĐT người nhà: <strong class="text-dark"><c:out value="${req.familyPhone}" /></strong></div>
                                                </c:if>
                                            </td>
                                            <td>
                                                <div class="fw-semibold text-dark"><c:out value="${req.title}" /></div>
                                                <div class="small text-muted"><c:out value="${req.contentBody}" /></div>
                                                <c:if test="${not empty req.reservedBedId}">
                                                    <div class="small text-success mt-1"><i class="bi bi-bookmark-check me-1"></i>Đã giữ: <strong><c:out value="${req.reservedBedLabel}" /></strong></div>
                                                </c:if>
                                                <c:if test="${req.hasAttachment}">
                                                    <div class="mt-1">
                                                        <a href="${pageContext.request.contextPath}/care/medical-file?requestId=${req.id}"
                                                           class="btn btn-sm btn-outline-primary py-0 px-2">
                                                            <i class="bi bi-file-earmark-word-fill me-1"></i>Bệnh án (.docx)
                                                        </a>
                                                    </div>
                                                </c:if>
                                                <c:if test="${not empty req.assessmentNote}">
                                                    <div class="border-top pt-1 mt-1 small">
                                                        <span class="fw-semibold text-success">BS <c:out value="${req.doctorName}" />:</span>
                                                        <c:if test="${req.hasClinicalScores}">
                                                            <span class="badge bg-primary-subtle text-primary">${req.cognitiveLevel}</span>
                                                            <c:if test="${req.mmseScore != null}">
                                                                <span class="badge bg-info-subtle text-info-emphasis">MMSE: ${req.mmseScore}/30</span>
                                                            </c:if>
                                                        </c:if>
                                                        <span><c:out value="${req.clinicalNoteBody}" /></span>
                                                    </div>
                                                </c:if>
                                            </td>
                                            <td class="small">
                                                <c:if test="${not empty req.patientCode}">
                                                    <div>Mã BN: <a href="${pageContext.request.contextPath}/manager/patients?id=${req.patientId}" class="fw-bold">${req.patientCode}</a></div>
                                                </c:if>
                                                <c:if test="${not empty req.response}">
                                                    <div class="text-muted"><c:out value="${req.response}" /></div>
                                                </c:if>
                                            </td>
                                            <td class="text-end text-nowrap">
                                                <c:choose>
                                                    <c:when test="${req.status == 'ACCEPTED' and req.patientId != null}">
                                                        <a href="${pageContext.request.contextPath}/manager/patients?id=${req.patientId}" class="btn btn-sm btn-outline-success">
                                                            <i class="bi bi-person-vcard me-1"></i>Xem hồ sơ
                                                        </a>
                                                    </c:when>
                                                    <c:when test="${req.status != 'REJECTED' and req.status != 'RESOLVED' and req.status != 'CLOSED'}">
                                                        <button type="button" class="btn btn-sm btn-bm-primary"
                                                                data-bs-toggle="modal" data-bs-target="#approveModal-${req.id}">
                                                            <i class="bi bi-check2-circle me-1"></i>Duyệt tiếp nhận
                                                        </button>
                                                        <button type="button" class="btn btn-sm btn-outline-danger"
                                                                data-bs-toggle="modal" data-bs-target="#rejectModal-${req.id}">
                                                            Từ chối
                                                        </button>
                                                    </c:when>
                                                </c:choose>
                                            </td>
                                        </tr>

                                        <!-- Modal Chấp nhận tiếp nhận & Tạo hồ sơ + Phân giường -->
                                        <div class="modal fade" id="approveModal-${req.id}" tabindex="-1" aria-hidden="true">
                                            <div class="modal-dialog modal-lg">
                                                <div class="modal-content">
                                                    <form action="${pageContext.request.contextPath}/manager/admission" method="post">
                                                        <input type="hidden" name="requestId" value="${req.id}">
                                                        <input type="hidden" name="action" value="approve">
                                                        <div class="modal-header">
                                                            <h5 class="modal-title fw-bold text-primary">Phê duyệt tiếp nhận: <c:out value="${req.patientName}" /></h5>
                                                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                                                        </div>
                                                        <div class="modal-body">
                                                            <c:if test="${capacity == null or capacity.freeCaregiverSlots <= 0 or (empty req.reservedBedId and capacity.canAdmitMore <= 0)}">
                                                                <div class="alert alert-danger small mb-3">
                                                                    <i class="bi bi-exclamation-octagon-fill me-1"></i>
                                                                    Sức chứa thực tế hiện tại không đủ (<code>can_admit_more = 0</code>).
                                                                    Cần có giường trống (<code>bed AVAILABLE</code>) và nhân sự <code>CAREGIVER</code> còn tải trước khi phê duyệt.
                                                                </div>
                                                            </c:if>
                                                            <c:if test="${req.hasClinicalScores or not empty req.clinicalNoteBody}">
                                                                <div class="border rounded p-3 mb-3 bg-light small">
                                                                    <div class="fw-semibold text-primary mb-2">
                                                                        <i class="bi bi-clipboard2-pulse me-1"></i>Đánh giá chuyên môn của Bác sĩ
                                                                    </div>
                                                                    <c:if test="${req.hasClinicalScores}">
                                                                        <div class="row g-2 mb-2">
                                                                            <div class="col-md-4"><span class="text-muted">Nhận thức:</span> <strong>${req.cognitiveLevel}</strong></div>
                                                                            <div class="col-md-4"><span class="text-muted">MMSE:</span> <strong>${req.mmseScore != null ? req.mmseScore : '--'}/30</strong></div>
                                                                            <div class="col-md-4"><span class="text-muted">Đi lại:</span> <strong>${req.mobilityLevel}</strong></div>
                                                                            <div class="col-md-4"><span class="text-muted">Tự chăm sóc:</span> <strong>${req.selfCareLevel}</strong></div>
                                                                            <div class="col-md-4"><span class="text-muted">Nguy cơ đi lạc:</span> <strong>${req.wanderingRisk}</strong></div>
                                                                            <div class="col-md-4"><span class="text-muted">Nguy cơ té ngã:</span> <strong>${req.fallRisk}</strong></div>
                                                                        </div>
                                                                    </c:if>
                                                                    <c:if test="${not empty req.clinicalNoteBody}">
                                                                        <div class="text-success">
                                                                            <strong>Kết luận BS:</strong> <c:out value="${req.clinicalNoteBody}" />
                                                                        </div>
                                                                    </c:if>
                                                                </div>
                                                            </c:if>

                                                            <input type="hidden" name="capacityNote"
                                                                   value="Giường trống: ${capacity != null ? capacity.freeBeds : 0}, Suất chăm sóc còn: ${capacity != null ? capacity.freeCaregiverSlots : 0}">
                                                            <div class="border rounded p-2 mb-3 bg-light small">
                                                                <div class="row g-1">
                                                                    <div class="col-sm-6"><span class="text-muted">Người gửi:</span> <strong><c:out value="${req.familyName}" /></strong></div>
                                                                    <c:if test="${not empty req.familyPhone}">
                                                                        <div class="col-sm-6"><span class="text-muted">SĐT người nhà:</span> <strong><c:out value="${req.familyPhone}" /></strong></div>
                                                                    </c:if>
                                                                    <c:if test="${not empty req.idCardNo}">
                                                                        <div class="col-sm-6"><span class="text-muted">CCCD:</span> <strong><c:out value="${req.idCardNo}" /></strong></div>
                                                                    </c:if>
                                                                    <c:if test="${req.desiredAdmitDate != null}">
                                                                        <div class="col-sm-6"><span class="text-muted">Dự kiến vào:</span> <strong><fmt:formatDate value="${req.desiredAdmitDate}" pattern="dd/MM/yyyy" /></strong></div>
                                                                    </c:if>
                                                                    <div class="col-sm-6">
                                                                        <span class="text-muted">Lưu trú:</span> <strong>${req.stayType == 'SHORT_TERM' ? 'Ngắn ngày' : 'Ở lâu dài'}</strong>
                                                                        <c:if test="${req.expectedDepartureDate != null}">
                                                                            (Đi: <fmt:formatDate value="${req.expectedDepartureDate}" pattern="dd/MM/yyyy" />)
                                                                        </c:if>
                                                                    </div>
                                                                    <c:if test="${not empty req.address}">
                                                                        <div class="col-12"><span class="text-muted">Địa chỉ:</span> <c:out value="${req.address}" /></div>
                                                                    </c:if>
                                                                </div>
                                                            </div>
                                                            <c:if test="${not empty req.roomPreference}">
                                                                <div class="alert alert-info small mb-3 py-2">
                                                                    <i class="bi bi-door-open me-1"></i>
                                                                    Nhu cầu phòng gia đình chọn: <strong><c:out value="${req.roomPreference}" /></strong>
                                                                </div>
                                                            </c:if>
                                                            <div class="row g-3">
                                                                <c:set var="hasMatchingBed" value="false" />
                                                                <c:if test="${not empty req.roomPreference}">
                                                                    <c:forEach var="b" items="${availableBeds}">
                                                                        <c:if test="${req.matchesRoomPreference(b.capacity)}">
                                                                            <c:set var="hasMatchingBed" value="true" />
                                                                        </c:if>
                                                                    </c:forEach>
                                                                </c:if>
                                                                <div class="col-md-6">
                                                                    <c:choose>
                                                                        <c:when test="${not empty req.reservedBedId}">
                                                                            <label class="form-label small fw-semibold">Phòng / giường đã tự giữ khi đăng ký</label>
                                                                            <div class="form-control bg-success-subtle text-success"><c:out value="${req.reservedBedLabel}" /></div>
                                                                            <input type="hidden" name="bedId" value="${req.reservedBedId}">
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                    <label class="form-label small fw-semibold">Phân phòng / giường tiếp nhận *</label>
                                                                    <select name="bedId" class="form-select">
                                                                        <option value="">-- Tự động chọn giường phù hợp --</option>
                                                                        <c:choose>
                                                                            <c:when test="${hasMatchingBed}">
                                                                                <optgroup label="Phù hợp nhu cầu gia đình">
                                                                                    <c:forEach var="b" items="${availableBeds}">
                                                                                        <c:if test="${req.matchesRoomPreference(b.capacity)}">
                                                                                            <option value="${b.id}" ${req.preferredBedId == b.id ? 'selected' : ''}>
                                                                                                <c:out value="${b.label}" />
                                                                                            </option>
                                                                                        </c:if>
                                                                                    </c:forEach>
                                                                                </optgroup>
                                                                                <optgroup label="Phòng / giường trống khác">
                                                                                    <c:forEach var="b" items="${availableBeds}">
                                                                                        <c:if test="${not req.matchesRoomPreference(b.capacity)}">
                                                                                            <option value="${b.id}" ${req.preferredBedId == b.id ? 'selected' : ''}>
                                                                                                <c:out value="${b.label}" />
                                                                                            </option>
                                                                                        </c:if>
                                                                                    </c:forEach>
                                                                                </optgroup>
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <c:forEach var="b" items="${availableBeds}">
                                                                                    <option value="${b.id}" ${req.preferredBedId == b.id ? 'selected' : ''}>
                                                                                        <c:out value="${b.label}" />
                                                                                    </option>
                                                                                </c:forEach>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </select>
                                                                    <c:if test="${not empty req.roomPreference and not hasMatchingBed}">
                                                                        <div class="form-text text-warning-emphasis">
                                                                            Hiện chưa có giường trống khớp "<c:out value="${req.roomPreference}" />", Manager có thể chọn phòng trống phù hợp khác.
                                                                        </div>
                                                                    </c:if>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </div>
                                                                <div class="col-md-6">
                                                                    <label class="form-label small fw-semibold">Quan hệ với Family *</label>
                                                                    <input type="text" name="relationship" class="form-control" maxlength="50" value="Người thân" required>
                                                                </div>
                                                                <div class="col-md-6">
                                                                    <label class="form-label small fw-semibold">Bác sĩ phụ trách</label>
                                                                    <select name="doctorStaffId" class="form-select">
                                                                        <option value="">-- Chọn sau --</option>
                                                                        <c:forEach var="d" items="${doctors}">
                                                                            <option value="${d.id}" ${req.doctorId == d.id ? 'selected' : ''}><c:out value="${d.label}" /></option>
                                                                        </c:forEach>
                                                                    </select>
                                                                </div>
                                                                <div class="col-md-6">
                                                                    <label class="form-label small fw-semibold">Nhân viên chăm sóc phụ trách</label>
                                                                    <select name="caregiverStaffId" class="form-select">
                                                                        <option value="">-- Chọn sau --</option>
                                                                        <c:forEach var="cg" items="${caregivers}">
                                                                            <option value="${cg.id}"><c:out value="${cg.label}" /></option>
                                                                        </c:forEach>
                                                                    </select>
                                                                </div>
                                                            </div>
                                                            <input type="hidden" name="responseMessage"
                                                                   value="Hồ sơ tiếp nhận đã được chấp thuận. Gia đình có thể theo dõi tình trạng người thân tại Cổng Family.">
                                                        </div>
                                                        <div class="modal-footer">
                                                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy</button>
                                                            <button type="submit" class="btn btn-bm-primary"
                                                                    ${capacity == null or capacity.freeCaregiverSlots <= 0 or (empty req.reservedBedId and capacity.canAdmitMore <= 0) ? 'disabled' : ''}>
                                                                Xác nhận tiếp nhận &amp; Tạo hồ sơ
                                                            </button>
                                                        </div>
                                                    </form>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Modal Từ chối -->
                                        <div class="modal fade" id="rejectModal-${req.id}" tabindex="-1" aria-hidden="true">
                                            <div class="modal-dialog">
                                                <div class="modal-content">
                                                    <form action="${pageContext.request.contextPath}/manager/admission" method="post">
                                                        <input type="hidden" name="requestId" value="${req.id}">
                                                        <input type="hidden" name="action" value="reject">
                                                        <div class="modal-header">
                                                            <h5 class="modal-title fw-bold text-danger">Từ chối yêu cầu #${req.id}</h5>
                                                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                                                        </div>
                                                        <div class="modal-body">
                                                            <div>
                                                                <label class="form-label small fw-semibold">Lý do từ chối gửi Family *</label>
                                                                <textarea name="responseMessage" rows="3" class="form-control" required
                                                                          placeholder="Nêu rõ lý do từ chối để gia đình nắm được (VD: Hiện trung tâm đã hết giường / Không phù hợp chuyên môn...)"></textarea>
                                                            </div>
                                                        </div>
                                                        <div class="modal-footer">
                                                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                                                            <button type="submit" class="btn btn-danger">Xác nhận từ chối</button>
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
