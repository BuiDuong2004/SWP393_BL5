<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Đăng ký bệnh nhân mới" />
    <jsp:param name="bodyClass" value="family-portal" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="family-admission" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="dscc-admission-hero mb-4">
            <div class="row g-3 align-items-center">
                <div class="col-lg-8">
                    <span class="dscc-hero-badge mb-2">
                        <i class="bi bi-heart-pulse-fill"></i>Dưỡng lão &amp; Chăm sóc Sa sút trí tuệ DSCC
                    </span>
                    <h4 class="fw-bold text-primary mb-2">ĐĂNG KÝ BỆNH NHÂN MỚI</h4>
                    <div class="dscc-hero-stats">
                        <div class="dscc-hero-stat">
                            <span class="dscc-hero-stat-icon"><i class="bi bi-shield-plus"></i></span>
                            <div class="fw-semibold small text-dark">Chăm sóc 24/7</div>
                        </div>
                        <div class="dscc-hero-stat">
                            <span class="dscc-hero-stat-icon"><i class="bi bi-calendar-heart"></i></span>
                            <div class="fw-semibold small text-dark">Lưu trú linh hoạt</div>
                        </div>
                        <div class="dscc-hero-stat">
                            <span class="dscc-hero-stat-icon"><i class="bi bi-clipboard2-check"></i></span>
                            <div class="fw-semibold small text-dark">Duyệt nhanh chóng</div>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <img src="${pageContext.request.contextPath}/assets/img/senior-care-garden.jpg"
                         alt="Ông bà và gia đình vui vẻ bên nhau trên thảm cỏ xanh"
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
                        <form action="${pageContext.request.contextPath}/care/admission-request" method="post"
                              enctype="multipart/form-data" id="admissionRequestForm">
                            <input type="hidden" name="requestType" value="ADMISSION">

                            <div class="dscc-form-section mb-4">
                                <div class="d-flex align-items-center gap-2 fw-semibold text-primary mb-3">
                                    <span class="dscc-step-num">1</span>
                                    <span>Thông tin người bệnh &amp; thời gian lưu trú</span>
                                </div>
                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label for="patientNameInput" class="form-label fw-semibold">Họ và tên bệnh nhân <span class="text-danger">*</span></label>
                                        <input type="text" id="patientNameInput" name="patientName" class="form-control" maxlength="100" required
                                               value="<c:out value='${param.patientName}' />" placeholder="Ví dụ: Nguyễn Văn A">
                                    </div>
                                    <div class="col-md-3">
                                        <label for="patientDobDisplay" class="form-label fw-semibold">Ngày sinh <span class="text-danger">*</span></label>
                                        <div class="input-group has-validation">
                                            <input type="text" id="patientDobDisplay" class="form-control dscc-date-text"
                                                   maxlength="10" inputmode="numeric" autocomplete="off"
                                                   placeholder="dd/mm/yyyy" required
                                                   data-hidden-id="patientDobInput"
                                                   data-picker-id="patientDobPicker"
                                                   data-error-id="patientDobError"
                                                   data-min="1900-01-01" data-max="${todayDate}"
                                                   data-min-msg="Ngày sinh không được dưới năm 1900 (từ 01/01/1900 trở đi)."
                                                   data-max-msg="Ngày sinh không được lớn hơn ngày hiện tại."
                                                   data-required="true">
                                            <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1" title="Chọn từ lịch">
                                                <i class="bi bi-calendar3"></i>
                                            </button>
                                            <input type="date" id="patientDobPicker" class="visually-hidden"
                                                   min="1900-01-01" max="${todayDate}" tabindex="-1" aria-hidden="true">
                                            <div id="patientDobError" class="invalid-feedback">
                                                Ngày sinh phải từ 01/01/1900 đến hôm nay.
                                            </div>
                                        </div>
                                        <input type="hidden" id="patientDobInput" name="patientDob"
                                               value="<c:out value='${param.patientDob}' />">
                                    </div>
                                    <div class="col-md-3">
                                        <label for="patientGenderSelect" class="form-label fw-semibold">Giới tính <span class="text-danger">*</span></label>
                                        <select id="patientGenderSelect" name="patientGender" class="form-select" required>
                                            <option value="M" ${param.patientGender == 'M' ? 'selected' : ''}>Nam</option>
                                            <option value="F" ${param.patientGender == 'F' ? 'selected' : ''}>Nữ</option>
                                            <option value="O" ${param.patientGender == 'O' ? 'selected' : ''}>Khác</option>
                                        </select>
                                    </div>

                                    <div class="col-md-4">
                                        <label for="patientIdCardInput" class="form-label fw-semibold">Số CCCD (12 số) <span class="text-danger">*</span></label>
                                        <input type="text" id="patientIdCardInput" name="idCardNo" class="form-control"
                                               maxlength="12" pattern="\d{12}" inputmode="numeric" required
                                               value="<c:out value='${param.idCardNo}' />" placeholder="Ví dụ: 001050123456">
                                    </div>
                                    <div class="col-md-8">
                                        <label for="patientAddressInput" class="form-label fw-semibold">Địa chỉ <span class="text-danger">*</span></label>
                                        <input type="text" id="patientAddressInput" name="address" class="form-control"
                                               maxlength="255" required
                                               value="<c:out value='${param.address}' />" placeholder="Số nhà, đường, phường/xã, quận/huyện, tỉnh/thành phố">
                                    </div>

                                    <div class="col-md-4">
                                        <label for="desiredAdmitDateDisplay" class="form-label fw-semibold">Ngày dự kiến vào viện <span class="text-danger">*</span></label>
                                        <div class="input-group has-validation">
                                            <input type="text" id="desiredAdmitDateDisplay" class="form-control dscc-date-text"
                                                   maxlength="10" inputmode="numeric" autocomplete="off"
                                                   placeholder="dd/mm/yyyy" required
                                                   data-hidden-id="desiredAdmitDateInput"
                                                   data-picker-id="desiredAdmitDatePicker"
                                                   data-error-id="desiredAdmitDateError"
                                                   data-min="${todayDate}" data-max="2099-12-31"
                                                   data-min-msg="Ngày dự kiến vào viện không được ở quá khứ."
                                                   data-max-msg="Năm dự kiến vào viện tối đa là 2099."
                                                   data-required="true">
                                            <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1" title="Chọn từ lịch">
                                                <i class="bi bi-calendar3"></i>
                                            </button>
                                            <input type="date" id="desiredAdmitDatePicker" class="visually-hidden"
                                                   min="${todayDate}" max="2099-12-31" tabindex="-1" aria-hidden="true">
                                            <div id="desiredAdmitDateError" class="invalid-feedback">
                                                Ngày dự kiến vào viện phải từ hôm nay đến năm 2099.
                                            </div>
                                        </div>
                                        <input type="hidden" id="desiredAdmitDateInput" name="desiredAdmitDate"
                                               value="<c:out value='${param.desiredAdmitDate}' />">
                                    </div>

                                    <div class="col-md-4">
                                        <label for="stayTypeSelect" class="form-label fw-semibold">Hình thức lưu trú <span class="text-danger">*</span></label>
                                        <select id="stayTypeSelect" name="stayType" class="form-select dscc-stay-select"
                                                data-departure-input-id="expectedDepartureDisplay"
                                                data-departure-req-mark-id="departureReqMark" required>
                                            <option value="LONG_TERM" ${param.stayType != 'SHORT_TERM' ? 'selected' : ''}>Ở lâu dài (dài hạn)</option>
                                            <option value="SHORT_TERM" ${param.stayType == 'SHORT_TERM' ? 'selected' : ''}>Gửi ngắn ngày (theo đợt)</option>
                                        </select>
                                    </div>

                                    <div class="col-md-4">
                                        <label for="expectedDepartureDisplay" class="form-label fw-semibold">
                                            Ngày dự kiến đón về / rời viện <span id="departureReqMark" class="text-danger d-none">*</span>
                                        </label>
                                        <div class="input-group has-validation">
                                            <input type="text" id="expectedDepartureDisplay" class="form-control dscc-date-text"
                                                   maxlength="10" inputmode="numeric" autocomplete="off"
                                                   placeholder="dd/mm/yyyy"
                                                   data-hidden-id="expectedDepartureInput"
                                                   data-picker-id="expectedDeparturePicker"
                                                   data-error-id="expectedDepartureError"
                                                   data-min="${todayDate}" data-max="2099-12-31"
                                                   data-after-id="desiredAdmitDateInput"
                                                   data-after-msg="Ngày đón về / rời viện phải bằng hoặc sau ngày dự kiến vào viện."
                                                   data-min-msg="Ngày đón về không được ở quá khứ."
                                                   data-max-msg="Năm tối đa là 2099."
                                                   data-required="false">
                                            <button type="button" class="btn btn-outline-secondary dscc-date-btn" tabindex="-1" title="Chọn từ lịch">
                                                <i class="bi bi-calendar3"></i>
                                            </button>
                                            <input type="date" id="expectedDeparturePicker" class="visually-hidden"
                                                   min="${todayDate}" max="2099-12-31" tabindex="-1" aria-hidden="true">
                                            <div id="expectedDepartureError" class="invalid-feedback">
                                                Ngày đón về không hợp lệ.
                                            </div>
                                        </div>
                                        <input type="hidden" id="expectedDepartureInput" name="expectedDepartureDate"
                                               value="<c:out value='${param.expectedDepartureDate}' />">
                                        <div class="form-text">Tùy chọn nếu ở lâu dài; bắt buộc nhập nếu gửi ngắn ngày.</div>
                                    </div>

                                    <div class="col-md-6">
                                        <label for="preferredBedSelect" class="form-label fw-semibold">
                                            Chọn phòng / giường còn trống
                                        </label>
                                        <select id="preferredBedSelect" name="preferredBedId" class="form-select">
                                            <option value="">-- Để Quản lý sắp xếp phù hợp --</option>
                                            <c:forEach var="b" items="${availableBeds}">
                                                <option value="${b.id}" ${param.preferredBedId == b.id ? 'selected' : ''}>
                                                    <c:out value="${b.label}" />
                                                </option>
                                            </c:forEach>
                                        </select>
                                        <div class="form-text">
                                            <c:choose>
                                                <c:when test="${empty availableBeds}">Hiện các giường đều đã có người ở; Quản lý sẽ sắp xếp khi có chỗ trống.</c:when>
                                                <c:otherwise>Chọn phòng/giường đang trống nếu muốn đặt trước (Quản lý sẽ duyệt khi tiếp nhận).</c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>

                                    <div class="col-md-6">
                                        <label for="medicalFileInput" class="form-label fw-semibold">
                                            Upload hồ sơ bệnh án đính kèm (PDF, tối đa 10MB)
                                        </label>
                                        <input type="file" name="medicalFile" id="medicalFile"
                                               accept=".docx,application/vnd.openxmlformats-officedocument.wordprocessingml.document">
                                        <div id="medicalFileError" class="invalid-feedback">
                                            Chỉ chấp nhận file .pdf dung lượng nhỏ hơn 10MB.
                                        </div>
                                        <div class="form-text">Đính kèm kết quả khám/bệnh án cũ dạng PDF (&lt; 10MB) nếu có để Bác sĩ tham khảo.</div>
                                    </div>
                                </div>
                            </div>

                            <div class="dscc-form-section is-clean mb-4">
                                <div class="d-flex align-items-center gap-2 fw-semibold text-primary mb-3">
                                    <span class="dscc-step-num">2</span>
                                    <span>Tình trạng sức khỏe &amp; lý do đăng ký vào viện</span>
                                </div>
                                <div class="mb-3">
                                    <label for="titleInput" class="form-label fw-semibold">Tiêu đề hồ sơ <span class="text-danger">*</span></label>
                                    <input type="text" id="titleInput" name="title" class="form-control" required maxlength="200"
                                           value="<c:out value='${param.title}' />"
                                           placeholder="VD: Đăng ký tiếp nhận ông Nguyễn Văn A vào viện dưỡng lão">
                                </div>

                                <div>
                                    <label for="contentInput" class="form-label fw-semibold">Triệu chứng hiện tại &amp; tiền sử bệnh lý <span class="text-danger">*</span></label>
                                    <textarea id="contentInput" name="content" rows="4" class="form-control" required
                                              placeholder="Mô tả rõ tình trạng trí nhớ, hành vi, khả năng đi lại, bệnh nền đang mắc và thuốc đang dùng..."><c:out value="${param.content}" /></textarea>
                                </div>
                            </div>

                            <div class="d-flex justify-content-end pt-1">
                                <button type="submit" class="btn btn-bm-primary px-4">
                                    <i class="bi bi-send-check me-2"></i>Gửi hồ sơ đăng ký
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            <div class="col-xl-4 col-lg-5">
                <div class="card-medical shadow-sm overflow-hidden">
                    <img src="${pageContext.request.contextPath}/assets/img/senior-care-activity.jpg"
                         alt="Điều dưỡng ân cần cùng cụ bà đọc sách thư giãn"
                         class="dscc-life-photo">
                    <div class="p-4">
                        <span class="dscc-hero-badge mb-2">
                            <i class="bi bi-sun-fill"></i>Cuộc sống an vui mỗi ngày
                        </span>
                        <h6 class="fw-bold text-primary mb-3">Môi trường chăm sóc ấm áp &amp; chuyên biệt</h6>

                        <div class="d-flex gap-3 mb-3">
                            <span class="dscc-highlight-icon"><i class="bi bi-clipboard2-pulse"></i></span>
                            <div>
                                <div class="fw-semibold small">Đánh giá y khoa bài bản</div>
                                <div class="text-muted small">Bác sĩ chuyên khoa trực tiếp thăm khám, chấm điểm MMSE và gửi kết luận rõ ràng cho gia đình.</div>
                            </div>
                        </div>

                        <div class="d-flex gap-3 mb-3">
                            <span class="dscc-highlight-icon"><i class="bi bi-emoji-smile"></i></span>
                            <div>
                                <div class="fw-semibold small">Hoạt động kết nối tinh thần</div>
                                <div class="text-muted small">Dạo sân vườn, tập dưỡng sinh, trò chơi trị liệu trí nhớ giúp người cao tuổi luôn vui vẻ, minh mẫn.</div>
                            </div>
                        </div>

                        <div class="d-flex gap-3">
                            <span class="dscc-highlight-icon"><i class="bi bi-calendar2-check"></i></span>
                            <div>
                                <div class="fw-semibold small">Linh hoạt thời gian lưu trú</div>
                                <div class="text-muted small">Gia đình có thể lựa chọn ở dài hạn (lâu dài) hoặc gửi ngắn ngày có ngày đón về linh hoạt.</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>

<script src="${pageContext.request.contextPath}/assets/js/dscc-date.js"></script>
<jsp:include page="/views/common/footer.jsp" />
<script>
(function () {
  var input = document.getElementById('medicalFile');
  var err = document.getElementById('medicalFileError');
  if (!input || !err) return;
  var checking = false;
  function fail(msg) {
    err.textContent = msg; err.style.display = 'block'; err.style.color = '#dc3545';
    input.value = '';
  }
  input.addEventListener('change', function () {
    err.textContent = '';
    if (!input.files.length) return;
    var fd = new FormData();
    fd.append('medicalFile', input.files[0]);
    checking = true;
    fetch('${pageContext.request.contextPath}/care/check-exam-file',
          {method: 'POST', body: fd, credentials: 'same-origin'})
      .then(function (r) {
        if (!r.ok) throw new Error('http ' + r.status);
        return r.json();
      })
      .then(function (j) { if (!j.ok) fail(j.message); })
      .catch(function () { fail('Không kiểm tra được file lúc này, vui lòng thử lại.'); })
      .finally(function () { checking = false; });
  });
  input.form.addEventListener('submit', function (e) {
    if (checking) { e.preventDefault(); err.textContent = 'Đang kiểm tra file, vui lòng đợi...'; }
  });
})();
</script>