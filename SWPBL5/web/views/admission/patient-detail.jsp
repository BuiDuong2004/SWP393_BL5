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
                <h4 class="fw-bold text-primary mb-1">
                    HỒ SƠ BỆNH NHÂN: <c:out value="${patient.fullName}" /> (<c:out value="${patient.patientCode}" />)
                </h4>
                <p class="text-muted mb-0">Cập nhật thông tin hành chính, mức độ sa sút trí tuệ, trạng thái nội trú và liên kết tài khoản Family.</p>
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
        <c:if test="${not empty param.err}">
            <div class="alert alert-danger mb-4"><c:out value="${param.err}" /></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-danger mb-4"><c:out value="${error}" /></div>
        </c:if>

        <div class="row g-4">
            <!-- Cột trái: Form cập nhật hồ sơ bệnh nhân -->
            <div class="col-lg-7">
                <div class="card-medical">
                    <div class="card-medical-header">
                        <span><i class="bi bi-file-medical-fill me-2"></i>THÔNG TIN HỒ SƠ &amp; LÂM SÀNG</span>
                        <span class="badge ${patient.admissionStatus == 'ADMITTED' ? 'bg-success-subtle text-success' : 'bg-secondary-subtle text-secondary-emphasis'}">
                            <c:out value="${patient.admissionStatus}" />
                        </span>
                    </div>
                    <div class="p-4">
                        <form action="${pageContext.request.contextPath}${basePath}" method="post">
                            <input type="hidden" name="action" value="updateProfile">
                            <input type="hidden" name="patientId" value="${patient.id}">

                            <div class="row g-3">
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold">Họ và tên *</label>
                                    <input type="text" name="fullName" class="form-control" required value="<c:out value='${patient.fullName}' />">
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
                                               data-min="1900-01-01" data-max="${todayDate}"
                                               data-min-msg="Ngày sinh không được dưới năm 1900 (từ 01/01/1900 trở đi)."
                                               data-max-msg="Ngày sinh không được lớn hơn ngày hiện tại."
                                               data-required="true">
                                        <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1" title="Chọn từ lịch">
                                            <i class="bi bi-calendar3"></i>
                                        </button>
                                        <input type="date" id="patientProfileDobPicker" class="visually-hidden"
                                               min="1900-01-01" max="${todayDate}" tabindex="-1" aria-hidden="true">
                                        <div id="patientProfileDobError" class="invalid-feedback">Ngày sinh phải từ 01/01/1900 đến hôm nay.</div>
                                    </div>
                                    <input type="hidden" id="patientProfileDob" name="dateOfBirth" value="${patient.dateOfBirth}">
                                </div>
                                <div class="col-md-3">
                                    <label class="form-label small fw-semibold">Giới tính</label>
                                    <select name="gender" class="form-select">
                                        <option value="M" ${patient.gender == 'M' ? 'selected' : ''}>Nam (M)</option>
                                        <option value="F" ${patient.gender == 'F' ? 'selected' : ''}>Nữ (F)</option>
                                        <option value="O" ${patient.gender == 'O' ? 'selected' : ''}>Khác (O)</option>
                                    </select>
                                </div>

                                <div class="col-md-4">
                                    <label class="form-label small fw-semibold">CCCD / CMND</label>
                                    <input type="text" name="idCardNo" class="form-control" value="<c:out value='${patient.idCardNo}' />">
                                </div>
                                <div class="col-md-8">
                                    <label class="form-label small fw-semibold">Địa chỉ</label>
                                    <input type="text" name="address" class="form-control" value="<c:out value='${patient.address}' />">
                                </div>

                                <div class="col-md-4">
                                    <label class="form-label small fw-semibold">Trạng thái nội trú</label>
                                    <select name="admissionStatus" class="form-select">
                                        <option value="ADMITTED" ${patient.admissionStatus == 'ADMITTED' ? 'selected' : ''}>ADMITTED (Nội trú)</option>
                                        <option value="DISCHARGED" ${patient.admissionStatus == 'DISCHARGED' ? 'selected' : ''}>DISCHARGED (Xuất viện)</option>
                                        <option value="DECEASED" ${patient.admissionStatus == 'DECEASED' ? 'selected' : ''}>DECEASED (Đã mất)</option>
                                    </select>
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label small fw-semibold">Mức độ nhận thức</label>
                                    <select name="cognitiveLevel" class="form-select">
                                        <option value="MILD" ${patient.cognitiveLevel == 'MILD' ? 'selected' : ''}>MILD (Nhẹ)</option>
                                        <option value="MODERATE" ${patient.cognitiveLevel == 'MODERATE' ? 'selected' : ''}>MODERATE (Trung bình)</option>
                                        <option value="SEVERE" ${patient.cognitiveLevel == 'SEVERE' ? 'selected' : ''}>SEVERE (Nặng)</option>
                                    </select>
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label small fw-semibold">Điểm MMSE (0-30)</label>
                                    <input type="number" name="mmseScore" min="0" max="30" class="form-control" value="${patient.mmseScore}">
                                </div>

                                <div class="col-md-3">
                                    <label class="form-label small fw-semibold">Di chuyển</label>
                                    <select name="mobilityLevel" class="form-select">
                                        <option value="INDEPENDENT" ${patient.mobilityLevel == 'INDEPENDENT' ? 'selected' : ''}>INDEPENDENT</option>
                                        <option value="ASSISTED" ${patient.mobilityLevel == 'ASSISTED' ? 'selected' : ''}>ASSISTED</option>
                                        <option value="WHEELCHAIR" ${patient.mobilityLevel == 'WHEELCHAIR' ? 'selected' : ''}>WHEELCHAIR</option>
                                        <option value="BEDRIDDEN" ${patient.mobilityLevel == 'BEDRIDDEN' ? 'selected' : ''}>BEDRIDDEN</option>
                                    </select>
                                </div>
                                <div class="col-md-3">
                                    <label class="form-label small fw-semibold">Tự chăm sóc</label>
                                    <select name="selfCareLevel" class="form-select">
                                        <option value="INDEPENDENT" ${patient.selfCareLevel == 'INDEPENDENT' ? 'selected' : ''}>INDEPENDENT</option>
                                        <option value="PARTIAL" ${patient.selfCareLevel == 'PARTIAL' ? 'selected' : ''}>PARTIAL</option>
                                        <option value="FULL_ASSISTANCE" ${patient.selfCareLevel == 'FULL_ASSISTANCE' ? 'selected' : ''}>FULL_ASSISTANCE</option>
                                    </select>
                                </div>
                                <div class="col-md-3">
                                    <label class="form-label small fw-semibold">Nguy cơ đi lạc</label>
                                    <select name="wanderingRisk" class="form-select">
                                        <option value="LOW" ${patient.wanderingRisk == 'LOW' ? 'selected' : ''}>LOW</option>
                                        <option value="MEDIUM" ${patient.wanderingRisk == 'MEDIUM' ? 'selected' : ''}>MEDIUM</option>
                                        <option value="HIGH" ${patient.wanderingRisk == 'HIGH' ? 'selected' : ''}>HIGH</option>
                                    </select>
                                </div>
                                <div class="col-md-3">
                                    <label class="form-label small fw-semibold">Nguy cơ té ngã</label>
                                    <select name="fallRisk" class="form-select">
                                        <option value="LOW" ${patient.fallRisk == 'LOW' ? 'selected' : ''}>LOW</option>
                                        <option value="MEDIUM" ${patient.fallRisk == 'MEDIUM' ? 'selected' : ''}>MEDIUM</option>
                                        <option value="HIGH" ${patient.fallRisk == 'HIGH' ? 'selected' : ''}>HIGH</option>
                                    </select>
                                </div>

                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold">Tiền sử bệnh lý</label>
                                    <textarea name="medicalHistory" rows="2" class="form-control"><c:out value="${patient.medicalHistory}" /></textarea>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold">Dị ứng</label>
                                    <textarea name="allergies" rows="2" class="form-control"><c:out value="${patient.allergies}" /></textarea>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold">Thói quen ăn uống</label>
                                    <textarea name="dietHabits" rows="2" class="form-control"><c:out value="${patient.dietHabits}" /></textarea>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label small fw-semibold">Sở thích / Thói quen sinh hoạt</label>
                                    <textarea name="hobbies" rows="2" class="form-control"><c:out value="${patient.hobbies}" /></textarea>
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
                        <div class="mb-2"><span class="text-muted">Điều dưỡng:</span> <strong class="ms-1"><c:out value="${not empty patient.nurseName ? patient.nurseName : 'Chưa phân công'}" /></strong></div>
                        <div><span class="text-muted">Caregiver:</span> <strong class="ms-1"><c:out value="${not empty patient.caregiverName ? patient.caregiverName : 'Chưa phân công'}" /></strong></div>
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
                                                <div class="text-muted"><c:out value="${fl.relationship}" /> &bull; <c:out value="${fl.familyEmail}" /></div>
                                                <div class="text-muted">Thông báo: <span class="badge bg-light text-dark">${fl.notifyLevel}</span></div>
                                            </div>
                                            <form action="${pageContext.request.contextPath}${basePath}" method="post" class="m-0">
                                                <input type="hidden" name="action" value="unlinkFamily">
                                                <input type="hidden" name="patientId" value="${patient.id}">
                                                <input type="hidden" name="linkId" value="${fl.id}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger" title="Hủy liên kết"
                                                        onclick="return confirm('Hủy liên kết tài khoản Family này?')">
                                                    <i class="bi bi-trash"></i>
                                                </button>
                                            </form>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <form action="${pageContext.request.contextPath}${basePath}" method="post" class="border-top pt-3">
                            <input type="hidden" name="action" value="linkFamily">
                            <input type="hidden" name="patientId" value="${patient.id}">
                            <div class="fw-semibold small text-primary mb-2">Thêm / Cập nhật liên kết Family</div>
                            <div class="mb-2">
                                <select name="familyUserId" class="form-select form-select-sm" required>
                                    <option value="">-- Chọn tài khoản Family (ACTIVE) --</option>
                                    <c:forEach var="fu" items="${familyUsers}">
                                        <option value="${fu.id}"><c:out value="${fu.label}" /> (<c:out value="${fu.code}" />)</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="row g-2 mb-2">
                                <div class="col-6">
                                    <input type="text" name="relationship" class="form-control form-control-sm" placeholder="Quan hệ (VD: Con trai)" required>
                                </div>
                                <div class="col-6">
                                    <select name="notifyLevel" class="form-select form-select-sm">
                                        <option value="ALL">ALL (Tất cả)</option>
                                        <option value="INCIDENT_ONLY">INCIDENT_ONLY</option>
                                        <option value="NONE">NONE</option>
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
