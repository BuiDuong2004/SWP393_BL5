<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Đánh giá tiếp nhận &amp; Tư vấn gia đình" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="doctor-requests" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-1">ĐÁNH GIÁ TIẾP NHẬN &amp; TƯ VẤN GIA ĐÌNH</h4>
                <p class="text-muted mb-0">Bác sĩ ghi đánh giá chuyên môn cho hồ sơ xin tiếp nhận và phản hồi câu hỏi / thay đổi hành vi.</p>
            </div>
            <a href="${pageContext.request.contextPath}/doctor/patients" class="btn btn-bm-teal">
                <i class="bi bi-file-medical-fill me-1"></i>Hồ sơ bệnh nhân
            </a>
        </div>

        <c:if test="${param.msg == 'saved'}">
            <div class="alert alert-success alert-dismissible fade show mb-4">
                <i class="bi bi-check-circle-fill me-2"></i>Đã lưu đánh giá chuyên môn / phản hồi tư vấn thành công!
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${not empty param.err}">
            <div class="alert alert-danger mb-4"><c:out value="${param.err}" /></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-danger mb-4"><c:out value="${error}" /></div>
        </c:if>

        <div class="card-medical">
            <div class="card-medical-header">
                <span><i class="bi bi-clipboard2-pulse-fill me-2"></i>YÊU CẦU CẦN BÁC SĨ ĐÁNH GIÁ / TƯ VẤN</span>
                <form action="${pageContext.request.contextPath}/doctor/care-requests" method="get" class="d-flex gap-2">
                    <select name="filterType" class="form-select form-select-sm" onchange="this.form.submit()">
                        <option value="">Tất cả loại</option>
                        <option value="ADMISSION" ${filterType == 'ADMISSION' ? 'selected' : ''}>Xin tiếp nhận</option>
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
                                <th>Loại / Trạng thái</th>
                                <th>Bệnh nhân &amp; Family</th>
                                <th>Nội dung yêu cầu</th>
                                <th>Đánh giá của Bác sĩ</th>
                                <th class="text-end">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty doctorRequests}">
                                    <tr>
                                        <td colspan="5" class="text-center text-muted py-4">Hiện chưa có yêu cầu nào được chuyển cho Bác sĩ.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="req" items="${doctorRequests}">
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
                                                <c:if test="${req.requestType == 'ADMISSION'}">
                                                    <div class="fw-bold text-primary"><c:out value="${req.patientName}" /></div>
                                                    <div class="small">
                                                        Sinh: <fmt:formatDate value="${req.patientDob}" pattern="dd/MM/yyyy" />
                                                        <span class="badge ${req.stayType == 'SHORT_TERM' ? 'bg-warning-subtle text-warning-emphasis' : 'bg-info-subtle text-info-emphasis'} ms-1">
                                                            ${req.stayType == 'SHORT_TERM' ? 'Ngắn ngày' : 'Ở lâu dài'}
                                                        </span>
                                                    </div>
                                                    <c:if test="${req.desiredAdmitDate != null or req.expectedDepartureDate != null}">
                                                        <div class="small text-muted">
                                                            <c:if test="${req.desiredAdmitDate != null}">
                                                                Vào: <fmt:formatDate value="${req.desiredAdmitDate}" pattern="dd/MM/yyyy" />
                                                            </c:if>
                                                            <c:if test="${req.expectedDepartureDate != null}">
                                                                | Đi: <fmt:formatDate value="${req.expectedDepartureDate}" pattern="dd/MM/yyyy" />
                                                            </c:if>
                                                        </div>
                                                    </c:if>
                                                </c:if>
                                                <c:if test="${not empty req.linkedPatientName and req.requestType != 'ADMISSION'}">
                                                    <div class="fw-bold text-primary"><c:out value="${req.linkedPatientName}" /></div>
                                                    <div class="small text-muted"><c:out value="${req.patientCode}" /></div>
                                                </c:if>
                                                <div class="small text-muted">Family: <c:out value="${req.familyName}" /></div>
                                            </td>
                                            <td>
                                                <div class="fw-bold"><c:out value="${req.title}" /></div>
                                                <div class="small text-muted"><c:out value="${req.contentBody}" /></div>
                                                <c:if test="${req.hasAttachment}">
                                                    <div class="mt-1">
                                                        <a href="${pageContext.request.contextPath}/care/medical-file?requestId=${req.id}"
                                                           target="_blank" class="btn btn-sm btn-outline-danger py-0 px-2">
                                                            <i class="bi bi-file-earmark-pdf-fill me-1"></i>Xem bệnh án PDF
                                                        </a>
                                                    </div>
                                                </c:if>
                                            </td>
                                            <td class="small">
                                                <c:if test="${req.hasClinicalScores}">
                                                    <div class="d-flex flex-wrap gap-1 mb-1">
                                                        <span class="badge bg-primary-subtle text-primary">${req.cognitiveLevel}</span>
                                                        <c:if test="${req.mmseScore != null}">
                                                            <span class="badge bg-info-subtle text-info-emphasis">MMSE: ${req.mmseScore}/30</span>
                                                        </c:if>
                                                        <span class="badge bg-warning-subtle text-warning-emphasis">Đi lạc: ${req.wanderingRisk}</span>
                                                        <span class="badge bg-warning-subtle text-warning-emphasis">Té ngã: ${req.fallRisk}</span>
                                                    </div>
                                                </c:if>
                                                <c:if test="${not empty req.clinicalNoteBody}">
                                                    <div class="fw-medium text-success"><c:out value="${req.clinicalNoteBody}" /></div>
                                                </c:if>
                                                <c:if test="${req.assessedAt != null}">
                                                    <div class="text-muted"><fmt:formatDate value="${req.assessedAt}" pattern="dd/MM/yyyy HH:mm" /></div>
                                                </c:if>
                                                <c:if test="${not empty req.response}">
                                                    <div class="mt-1">Phản hồi: <c:out value="${req.response}" /></div>
                                                </c:if>
                                            </td>
                                            <td class="text-end">
                                                <c:if test="${req.status != 'ACCEPTED' and req.status != 'REJECTED' and req.status != 'CLOSED'}">
                                                    <button type="button" class="btn btn-sm btn-bm-primary"
                                                            data-bs-toggle="modal" data-bs-target="#assessModal-${req.id}">
                                                        <i class="bi bi-pencil-square me-1"></i>Ghi đánh giá
                                                    </button>
                                                </c:if>
                                            </td>
                                        </tr>

                                        <div class="modal fade" id="assessModal-${req.id}" tabindex="-1" aria-hidden="true">
                                            <div class="modal-dialog modal-lg">
                                                <div class="modal-content">
                                                    <form action="${pageContext.request.contextPath}/doctor/care-requests" method="post">
                                                        <input type="hidden" name="requestId" value="${req.id}">
                                                        <div class="modal-header">
                                                            <h5 class="modal-title fw-bold text-primary">Đánh giá chuyên môn #${req.id}</h5>
                                                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                                                        </div>
                                                        <div class="modal-body">
                                                            <div class="mb-3 p-3 rounded bg-light small">
                                                                <div class="fw-bold"><c:out value="${req.title}" /></div>
                                                                <div><c:out value="${req.contentBody}" /></div>
                                                                <c:if test="${req.hasAttachment}">
                                                                    <div class="mt-2">
                                                                        <a href="${pageContext.request.contextPath}/care/medical-file?requestId=${req.id}"
                                                                           target="_blank" class="btn btn-sm btn-outline-danger">
                                                                            <i class="bi bi-file-earmark-pdf-fill me-1"></i>Mở bệnh án PDF (<c:out value="${req.attachmentName}" />)
                                                                        </a>
                                                                    </div>
                                                                </c:if>
                                                            </div>
                                                            <c:if test="${req.requestType == 'ADMISSION'}">
                                                                <div class="border rounded p-3 mb-3 bg-light">
                                                                    <div class="fw-semibold text-primary small mb-2">
                                                                        <i class="bi bi-clipboard2-pulse me-1"></i>Thăm khám &amp; Đánh giá chỉ số lâm sàng
                                                                    </div>
                                                                    <div class="row g-3">
                                                                        <div class="col-md-6">
                                                                            <label class="form-label small fw-semibold">Mức độ sa sút trí tuệ *</label>
                                                                            <select name="cognitiveLevel" class="form-select" required>
                                                                                <option value="MILD" ${req.cognitiveLevel == 'MILD' ? 'selected' : ''}>MILD (Nhẹ)</option>
                                                                                <option value="MODERATE" ${req.cognitiveLevel == 'MODERATE' ? 'selected' : ''}>MODERATE (Trung bình)</option>
                                                                                <option value="SEVERE" ${req.cognitiveLevel == 'SEVERE' ? 'selected' : ''}>SEVERE (Nặng)</option>
                                                                            </select>
                                                                        </div>
                                                                        <div class="col-md-6">
                                                                            <label class="form-label small fw-semibold">Điểm MMSE (0-30)</label>
                                                                            <input type="number" name="mmseScore" min="0" max="30" class="form-control"
                                                                                   value="${req.mmseScore}" placeholder="VD: 18">
                                                                        </div>
                                                                        <div class="col-md-3">
                                                                            <label class="form-label small fw-semibold">Khả năng đi lại</label>
                                                                            <select name="mobilityLevel" class="form-select">
                                                                                <option value="INDEPENDENT" ${req.mobilityLevel == 'INDEPENDENT' ? 'selected' : ''}>INDEPENDENT</option>
                                                                                <option value="ASSISTED" ${req.mobilityLevel == 'ASSISTED' ? 'selected' : ''}>ASSISTED</option>
                                                                                <option value="WHEELCHAIR" ${req.mobilityLevel == 'WHEELCHAIR' ? 'selected' : ''}>WHEELCHAIR</option>
                                                                                <option value="BEDRIDDEN" ${req.mobilityLevel == 'BEDRIDDEN' ? 'selected' : ''}>BEDRIDDEN</option>
                                                                            </select>
                                                                        </div>
                                                                        <div class="col-md-3">
                                                                            <label class="form-label small fw-semibold">Tự chăm sóc</label>
                                                                            <select name="selfCareLevel" class="form-select">
                                                                                <option value="INDEPENDENT" ${req.selfCareLevel == 'INDEPENDENT' ? 'selected' : ''}>INDEPENDENT</option>
                                                                                <option value="PARTIAL" ${req.selfCareLevel == 'PARTIAL' ? 'selected' : ''}>PARTIAL</option>
                                                                                <option value="FULL_ASSISTANCE" ${req.selfCareLevel == 'FULL_ASSISTANCE' ? 'selected' : ''}>FULL_ASSISTANCE</option>
                                                                            </select>
                                                                        </div>
                                                                        <div class="col-md-3">
                                                                            <label class="form-label small fw-semibold">Nguy cơ đi lạc</label>
                                                                            <select name="wanderingRisk" class="form-select">
                                                                                <option value="LOW" ${req.wanderingRisk == 'LOW' ? 'selected' : ''}>LOW</option>
                                                                                <option value="MEDIUM" ${req.wanderingRisk == 'MEDIUM' ? 'selected' : ''}>MEDIUM</option>
                                                                                <option value="HIGH" ${req.wanderingRisk == 'HIGH' ? 'selected' : ''}>HIGH</option>
                                                                            </select>
                                                                        </div>
                                                                        <div class="col-md-3">
                                                                            <label class="form-label small fw-semibold">Nguy cơ té ngã</label>
                                                                            <select name="fallRisk" class="form-select">
                                                                                <option value="LOW" ${req.fallRisk == 'LOW' ? 'selected' : ''}>LOW</option>
                                                                                <option value="MEDIUM" ${req.fallRisk == 'MEDIUM' ? 'selected' : ''}>MEDIUM</option>
                                                                                <option value="HIGH" ${req.fallRisk == 'HIGH' ? 'selected' : ''}>HIGH</option>
                                                                            </select>
                                                                        </div>
                                                                        <div class="col-12">
                                                                            <label class="form-label small fw-semibold">Đề xuất sau khám gửi về Quản lý &amp; Gia đình *</label>
                                                                            <select name="admissionAdvice" class="form-select" required>
                                                                                <option value="INPATIENT" ${req.admissionAdvice != 'OUTPATIENT' ? 'selected' : ''}>Đề xuất nhập nội trú tại trung tâm (INPATIENT)</option>
                                                                                <option value="OUTPATIENT" ${req.admissionAdvice == 'OUTPATIENT' ? 'selected' : ''}>Không cần nội trú — Tư vấn chăm sóc tại nhà (OUTPATIENT)</option>
                                                                            </select>
                                                                        </div>
                                                                    </div>
                                                                </div>
                                                            </c:if>
                                                            <div class="mb-3">
                                                                <label class="form-label fw-semibold small">Kết quả khám / kết luận chuyên môn gửi về *</label>
                                                                <textarea name="assessmentNote" rows="4" class="form-control" required
                                                                          placeholder="VD: Kết quả khám MMSE, tình trạng sa sút trí tuệ, chỉ định chăm sóc nội trú hay theo dõi tại nhà..."><c:out value="${req.clinicalNoteBody}" /></textarea>
                                                            </div>
                                                            <c:if test="${req.requestType != 'ADMISSION'}">
                                                                <div class="row g-3">
                                                                    <div class="col-md-5">
                                                                        <label class="form-label fw-semibold small">Trạng thái sau tư vấn</label>
                                                                        <select name="nextStatus" class="form-select">
                                                                            <option value="RESOLVED" selected>RESOLVED (Đã tư vấn xong)</option>
                                                                            <option value="IN_PROGRESS">IN_PROGRESS (Tiếp tục theo dõi)</option>
                                                                        </select>
                                                                    </div>
                                                                    <div class="col-md-7">
                                                                        <label class="form-label fw-semibold small">Nội dung phản hồi gửi Family</label>
                                                                        <input type="text" name="responseNote" class="form-control"
                                                                               value="<c:out value='${req.response}' />" placeholder="Lời khuyên / hướng xử lý cho gia đình">
                                                                    </div>
                                                                </div>
                                                            </c:if>
                                                        </div>
                                                        <div class="modal-footer">
                                                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                                                            <button type="submit" class="btn btn-bm-primary">
                                                                ${req.requestType == 'ADMISSION' ? 'Gửi hồ sơ kết quả khám' : 'Lưu tư vấn'}
                                                            </button>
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
