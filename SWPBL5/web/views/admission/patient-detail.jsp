<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Chi tiết hồ sơ bệnh nhân" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="${activeMenu}" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-0">
                    HỒ SƠ BỆNH NHÂN: <c:out value="${patient.fullName}" /> (<c:out value="${patient.patientCode}" />)
                </h4>
            </div>
            <a href="${pageContext.request.contextPath}${basePath}" class="btn btn-outline-secondary">
                <i class="bi bi-arrow-left me-1"></i>Quay lại danh sách
            </a>
        </div>

        <c:if test="${param.msg == 'saved'}">
            <div class="alert alert-success alert-dismissible fade show mb-4">
                Đã cập nhật hồ sơ bệnh nhân thành công!
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${param.msg == 'linked'}">
            <div class="alert alert-success alert-dismissible fade show mb-4">
                Đã liên kết tài khoản Family với bệnh nhân và gửi thông báo cho người thân!
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${param.msg == 'unlinked'}">
            <div class="alert alert-warning alert-dismissible fade show mb-4">
                Đã hủy liên kết tài khoản Family.
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <jsp:include page="/views/common/error-alerts.jsp">
            <jsp:param name="dbErrMsg" value="Hệ thống gặp lỗi khi cập nhật hồ sơ. Vui lòng thử lại sau." />
        </jsp:include>

        <div class="row g-4">
            <!-- Cột trái: Form cập nhật hồ sơ bệnh nhân -->
            <div class="col-lg-7">
                <div class="card-medical">
                    <div class="card-medical-header">
                        <span><i class="bi bi-person-vcard-fill me-2"></i>THÔNG TIN HÀNH CHÍNH BỆNH NHÂN</span>
                        <span class="badge rounded-pill ${patient.admissionStatus == 'ADMITTED' ? 'bg-success-subtle text-success border border-success-subtle' : (patient.admissionStatus == 'DECEASED' ? 'bg-dark text-white' : 'bg-secondary-subtle text-secondary-emphasis border border-secondary-subtle')}">
                            <c:choose>
                                <c:when test="${patient.admissionStatus == 'ADMITTED'}">Đang nội trú</c:when>
                                <c:when test="${patient.admissionStatus == 'DISCHARGED'}">Đã xuất viện</c:when>
                                <c:when test="${patient.admissionStatus == 'DECEASED'}">Đã mất</c:when>
                                <c:otherwise><c:out value="${patient.admissionStatus}" /></c:otherwise>
                            </c:choose>
                        </span>
                    </div>
                    <div class="p-4">
                        <c:set var="statusLocked" value="${patient.admissionStatus == 'DISCHARGED' or patient.admissionStatus == 'DECEASED'}" />
                        <form action="${pageContext.request.contextPath}${basePath}" method="post"
                              <c:if test="${not statusLocked}">onsubmit="var s=this.querySelector('[name=admissionStatus]'); if(s && (s.value==='DISCHARGED'||s.value==='DECEASED')){ return confirm('Chuyển sang trạng thái Đã xuất viện / Đã mất sẽ trả giường, kết thúc phân công hiện tại và không thể chuyển ngược lại nữa. Bạn chắc chắn muốn lưu?'); }"</c:if>>
                            <input type="hidden" name="csrfToken" value="${csrfToken}">
                            <input type="hidden" name="action" value="updateProfile">
                            <input type="hidden" name="patientId" value="${patient.id}">

                            <div class="row g-3">
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold">Họ và tên *</label>
                                    <input type="text" name="fullName" class="form-control" required maxlength="100" value="<c:out value='${patient.fullName}' />">
                                </div>
                                <div class="col-md-3">
                                    <label for="patientProfileDobDisplay" class="form-label small fw-semibold">Ngày sinh *</label>
                                    <div class="input-group has-validation">
                                        <input type="text" id="patientProfileDobDisplay" class="form-control dscc-date-text"
                                               maxlength="10" inputmode="numeric" autocomplete="off"
                                               placeholder="dd/mm/yyyy" required
                                               data-hidden-id="patientProfileDob"
                                               data-picker-id="patientProfileDobPicker"
                                               data-error-id="patientProfileDobError"
                                               data-min="1900-01-01" data-max="${maxBirthDate}"
                                               data-min-msg="Ngày sinh không được dưới năm 1900 (từ 01/01/1900 trở đi)."
                                               data-max-msg="Bệnh nhân phải từ 18 tuổi trở lên."
                                               data-required="true">
                                        <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1" title="Chọn từ lịch">
                                            <i class="bi bi-calendar3"></i>
                                        </button>
                                        <input type="date" id="patientProfileDobPicker" class="visually-hidden"
                                               min="1900-01-01" max="${maxBirthDate}" tabindex="-1" aria-hidden="true">
                                        <div id="patientProfileDobError" class="invalid-feedback">Ngày sinh phải từ 01/01/1900 (bệnh nhân từ 18 tuổi trở lên).</div>
                                    </div>
                                    <input type="hidden" id="patientProfileDob" name="dateOfBirth" value="${patient.dateOfBirth}">
                                </div>
                                <div class="col-md-3">
                                    <label class="form-label small fw-semibold">Giới tính</label>
                                    <select name="gender" class="form-select">
                                        <option value="M" ${patient.gender == 'M' ? 'selected' : ''}>Nam</option>
                                        <option value="F" ${patient.gender == 'F' ? 'selected' : ''}>Nữ</option>
                                        <option value="O" ${patient.gender == 'O' ? 'selected' : ''}>Khác</option>
                                    </select>
                                </div>

                                <div class="col-md-4">
                                    <label class="form-label small fw-semibold">CCCD (12 số) *</label>
                                    <input type="text" name="idCardNo" class="form-control" required minlength="12" maxlength="12" pattern="\d{12}" inputmode="numeric" title="Số CCCD phải gồm đúng 12 chữ số" value="<c:out value='${patient.idCardNo}' />" placeholder="12 chữ số">
                                </div>
                                <div class="col-md-8">
                                    <label class="form-label small fw-semibold">Địa chỉ *</label>
                                    <input type="text" name="address" class="form-control" required maxlength="255" value="<c:out value='${patient.address}' />" placeholder="Địa chỉ thường trú / liên hệ">
                                </div>

                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold">Trạng thái nội trú</label>
                                    <c:choose>
                                        <c:when test="${statusLocked}">
                                            <input type="hidden" name="admissionStatus" value="${patient.admissionStatus}">
                                            <select class="form-select bg-light" disabled>
                                                <option selected>
                                                    ${patient.admissionStatus == 'DISCHARGED' ? 'Đã xuất viện' : 'Đã mất'}
                                                </option>
                                            </select>
                                            <div class="form-text text-muted">
                                                <i class="bi bi-lock-fill me-1"></i>Trạng thái đã chốt (${patient.admissionStatus == 'DISCHARGED' ? 'Đã xuất viện' : 'Đã mất'}), không thể chuyển lại.
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <select name="admissionStatus" class="form-select">
                                                <option value="ADMITTED" ${patient.admissionStatus == 'ADMITTED' ? 'selected' : ''}>Đang nội trú</option>
                                                <option value="DISCHARGED" ${patient.admissionStatus == 'DISCHARGED' ? 'selected' : ''}>Đã xuất viện</option>
                                                <option value="DECEASED" ${patient.admissionStatus == 'DECEASED' ? 'selected' : ''}>Đã mất</option>
                                            </select>
                                            <div class="form-text text-muted">
                                                Lưu ý: Sau khi chuyển sang Đã xuất viện hoặc Đã mất sẽ tự trả giường và không thể đổi trạng thái lại.
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>

                            <div class="mt-4 text-end">
                                <button type="submit" class="btn btn-bm-primary px-4">
                                    <i class="bi bi-save me-1"></i>Lưu thay đổi hồ sơ
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Cột phải: Giường/Nhân sự + Liên kết Family -->
            <div class="col-lg-5">
                <div class="card-medical mb-4">
                    <div class="card-medical-header teal-accent">
                        <span><i class="bi bi-hospital me-2"></i>GIƯỜNG &amp; NHÂN SỰ PHỤ TRÁCH</span>
                    </div>
                    <div class="p-3 small">
                        <div class="mb-2">
                            <span class="text-muted">Phòng / Giường:</span>
                            <strong class="ms-1">
                                <c:choose>
                                    <c:when test="${not empty patient.roomName}">
                                        <c:out value="${patient.roomName}" /> &mdash; Giường <c:out value="${patient.bedNumber}" />
                                    </c:when>
                                    <c:otherwise>Chưa xếp giường</c:otherwise>
                                </c:choose>
                            </strong>
                        </div>
                        <div class="mb-2"><span class="text-muted">Bác sĩ:</span> <strong class="ms-1"><c:out value="${not empty patient.doctorName ? patient.doctorName : 'Chưa phân công'}" /></strong></div>
                        <div class="mb-2"><span class="text-muted">Y tá:</span> <strong class="ms-1"><c:out value="${not empty patient.nurseName ? patient.nurseName : 'Chưa phân công'}" /></strong></div>
                        <div><span class="text-muted">Nhân viên chăm sóc:</span> <strong class="ms-1"><c:out value="${not empty patient.caregiverName ? patient.caregiverName : 'Chưa phân công'}" /></strong></div>
                    </div>
                </div>

                <!-- Liên kết Family -->
                <div class="card-medical mb-4">
                    <div class="card-medical-header">
                        <span><i class="bi bi-people-fill me-2"></i>LIÊN KẾT TÀI KHOẢN FAMILY</span>
                    </div>
                    <div class="p-3">
                        <c:choose>
                            <c:when test="${empty familyLinks}">
                                <p class="text-muted small mb-3">Chưa có tài khoản Family nào được liên kết.</p>
                            </c:when>
                            <c:otherwise>
                                <div class="d-flex flex-column gap-2 mb-3">
                                    <c:forEach var="fl" items="${familyLinks}">
                                        <div class="border rounded p-2 d-flex justify-content-between align-items-center small">
                                            <div>
                                                <div class="fw-bold">
                                                    <c:out value="${fl.familyName}" />
                                                    <c:if test="${fl.primary}">
                                                        <span class="badge bg-success-subtle text-success ms-1">Liên hệ chính</span>
                                                    </c:if>
                                                </div>
                                                <div class="text-muted">
                                                    <c:out value="${fl.relationship}" /> &bull; <c:out value="${fl.familyEmail}" />
                                                    <c:if test="${not empty fl.familyPhone}"> &bull; <c:out value="${fl.familyPhone}" /></c:if>
                                                </div>
                                                <div class="text-muted">Thông báo:
                                                    <span class="badge bg-light text-dark">
                                                        <c:choose>
                                                            <c:when test="${fl.notifyLevel == 'ALL'}">Tất cả</c:when>
                                                            <c:when test="${fl.notifyLevel == 'INCIDENT_ONLY'}">Chỉ sự cố</c:when>
                                                            <c:when test="${fl.notifyLevel == 'NONE'}">Không nhận</c:when>
                                                            <c:otherwise><c:out value="${fl.notifyLevel}" /></c:otherwise>
                                                        </c:choose>
                                                    </span>
                                                </div>
                                            </div>
                                            <c:choose>
                                                <c:when test="${familyLinks.size() <= 1}">
                                                    <button type="button" class="btn btn-sm btn-outline-secondary" disabled
                                                            title="Mỗi bệnh nhân cần giữ ít nhất 1 tài khoản Family liên kết">
                                                        <i class="bi bi-lock"></i>
                                                    </button>
                                                </c:when>
                                                <c:otherwise>
                                                    <form action="${pageContext.request.contextPath}${basePath}" method="post" class="m-0">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                        <input type="hidden" name="action" value="unlinkFamily">
                                                        <input type="hidden" name="patientId" value="${patient.id}">
                                                        <input type="hidden" name="linkId" value="${fl.id}">
                                                        <button type="submit" class="btn btn-sm btn-outline-danger" title="Hủy liên kết"
                                                                onclick="return confirm('Hủy liên kết tài khoản Family này?')">
                                                            <i class="bi bi-trash"></i>
                                                        </button>
                                                    </form>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </c:forEach>
                                    <c:if test="${familyLinks.size() <= 1}">
                                        <div class="form-text text-muted mt-0">
                                            <i class="bi bi-info-circle me-1"></i>Mỗi bệnh nhân phải giữ ít nhất 1 tài khoản Family liên kết nên không thể gỡ tài khoản duy nhất.
                                        </div>
                                    </c:if>
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <form action="${pageContext.request.contextPath}${basePath}" method="post" class="border-top pt-3">
                            <input type="hidden" name="csrfToken" value="${csrfToken}">
                            <input type="hidden" name="action" value="linkFamily">
                            <input type="hidden" name="patientId" value="${patient.id}">
                            <div class="fw-semibold small text-primary mb-2">Thêm / Cập nhật liên kết Family</div>
                            <div class="mb-2">
                                <select name="familyUserId" class="form-select form-select-sm" required>
                                    <option value="">-- Chọn tài khoản gia đình --</option>
                                    <c:forEach var="fu" items="${familyUsers}">
                                        <option value="${fu.id}"><c:out value="${fu.label}" /> (<c:out value="${fu.code}" />)</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="row g-2 mb-2">
                                <div class="col-6">
                                    <input type="text" name="relationship" class="form-control form-control-sm" maxlength="50" placeholder="Quan hệ (VD: Con trai)" required>
                                </div>
                                <div class="col-6">
                                    <select name="notifyLevel" class="form-select form-select-sm">
                                        <option value="ALL">Tất cả thông báo</option>
                                        <option value="INCIDENT_ONLY">Chỉ báo sự cố</option>
                                        <option value="NONE">Không nhận</option>
                                    </select>
                                </div>
                            </div>
                            <div class="form-check mb-2 small">
                                <input class="form-check-input" type="checkbox" name="isPrimary" id="isPrimaryCheck" checked>
                                <label class="form-check-label" for="isPrimaryCheck">Đặt làm người liên hệ chính</label>
                            </div>
                            <button type="submit" class="btn btn-sm btn-bm-teal w-100">
                                <i class="bi bi-link-45deg me-1"></i>Liên kết Family
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>

<script src="${pageContext.request.contextPath}/assets/js/dscc-date.js"></script>
<jsp:include page="/views/common/footer.jsp" />
