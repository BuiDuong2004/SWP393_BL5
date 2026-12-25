<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Hàng đợi yêu cầu gia đình" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="manager-requests" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-0">HÀNG ĐỢI YÊU CẦU GIA ĐÌNH</h4>
            </div>
        </div>

        <c:if test="${param.msg == 'updated'}">
            <div class="alert alert-success alert-dismissible fade show mb-4">
                <i class="bi bi-check-circle-fill me-2"></i>Đã tiếp nhận / phân công xử lý yêu cầu thành công!
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${param.msg == 'rejected'}">
            <div class="alert alert-warning alert-dismissible fade show mb-4">
                <i class="bi bi-x-circle-fill me-2"></i>Đã từ chối yêu cầu và gửi thông báo tới gia đình.
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <jsp:include page="/views/common/error-alerts.jsp">
            <jsp:param name="dbErrMsg" value="Hệ thống gặp lỗi khi cập nhật yêu cầu. Vui lòng thử lại sau." />
        </jsp:include>

        <!-- Thống kê số lượng yêu cầu gia đình -->
        <div class="row g-3 mb-4">
            <div class="col-md-4">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Mới gửi</div>
                        <div class="fs-4 fw-bold text-primary">${submittedCount != null ? submittedCount : 0} yêu cầu</div>
                    </div>
                    <span class="stat-card-icon bg-primary-subtle text-primary"><i class="bi bi-inbox-fill"></i></span>
                </div>
            </div>
            <div class="col-md-4">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Đang xử lý</div>
                        <div class="fs-4 fw-bold text-warning-emphasis">${inProgressCount != null ? inProgressCount : 0} yêu cầu</div>
                    </div>
                    <span class="stat-card-icon bg-warning-subtle text-warning-emphasis"><i class="bi bi-hourglass-split"></i></span>
                </div>
            </div>
            <div class="col-md-4">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Đã phản hồi</div>
                        <div class="fs-4 fw-bold text-success">${resolvedCount != null ? resolvedCount : 0} yêu cầu</div>
                    </div>
                    <span class="stat-card-icon bg-success-subtle text-success"><i class="bi bi-check2-circle"></i></span>
                </div>
            </div>
        </div>

        <div class="card-medical">
            <div class="card-medical-header">
                <span><i class="bi bi-inbox-fill me-2"></i>DANH SÁCH YÊU CẦU CHỜ XỬ LÝ</span>
                <span class="badge bg-primary-subtle text-primary">${requests.size()} yêu cầu</span>
            </div>

            <div class="p-3 border-bottom bg-light">
                <form action="${pageContext.request.contextPath}/manager/care-requests" method="get" class="row g-2 align-items-end">
                    <div class="col-md-4">
                        <label class="form-label small fw-medium mb-1">Tìm kiếm</label>
                        <input type="text" name="keyword" class="form-control form-control-sm"
                               value="<c:out value='${keyword}' />" placeholder="Tiêu đề, tên bệnh nhân, tên gia đình...">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-medium mb-1">Loại yêu cầu</label>
                        <select name="filterType" class="form-select form-select-sm">
                            <option value="">Tất cả loại</option>
                            <option value="CARE_REQUEST" ${filterType == 'CARE_REQUEST' ? 'selected' : ''}>Yêu cầu chăm sóc</option>
                            <option value="QUESTION" ${filterType == 'QUESTION' ? 'selected' : ''}>Câu hỏi</option>
                            <option value="BEHAVIOR_CHANGE" ${filterType == 'BEHAVIOR_CHANGE' ? 'selected' : ''}>Thay đổi hành vi</option>
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-medium mb-1">Trạng thái</label>
                        <select name="filterStatus" class="form-select form-select-sm">
                            <option value="">Tất cả trạng thái</option>
                            <option value="SUBMITTED" ${filterStatus == 'SUBMITTED' ? 'selected' : ''}>Mới gửi</option>
                            <option value="ACTIVE" ${filterStatus == 'ACTIVE' ? 'selected' : ''}>Đang xử lý</option>
                            <option value="RESOLVED" ${filterStatus == 'RESOLVED' ? 'selected' : ''}>Đã phản hồi</option>
                            <option value="ENDED" ${filterStatus == 'ENDED' ? 'selected' : ''}>Từ chối / Đã đóng</option>
                        </select>
                    </div>
                    <div class="col-md-2 d-flex gap-1">
                        <button type="submit" class="btn btn-sm btn-bm-primary flex-grow-1">Lọc</button>
                        <a href="${pageContext.request.contextPath}/manager/care-requests" class="btn btn-sm btn-outline-secondary" title="Xóa lọc">
                            <i class="bi bi-x-lg"></i>
                        </a>
                    </div>
                </form>
            </div>

            <div class="p-3">
                <div class="table-responsive">
                    <table class="table table-medical table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Loại / Trạng thái</th>
                                <th>Người gửi (Family)</th>
                                <th>Nội dung &amp; Bệnh nhân</th>
                                <th>Điều phối hiện tại</th>
                                <th class="text-end">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty requests}">
                                    <tr>
                                        <td colspan="5" class="text-center text-muted py-4">Không có yêu cầu nào phù hợp bộ lọc.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="req" items="${requests}">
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
                                                <div class="fw-semibold"><c:out value="${req.familyName}" /></div>
                                                <small class="text-muted d-block"><c:out value="${req.familyEmail}" /></small>
                                                <small class="text-muted"><c:out value="${req.familyPhone}" /></small>
                                            </td>
                                            <td>
                                                <div class="fw-bold"><c:out value="${req.title}" /></div>
                                                <c:if test="${not empty req.linkedPatientName}">
                                                    <div class="small text-primary">
                                                        BN: <strong><c:out value="${req.linkedPatientName}" /></strong> (<c:out value="${req.patientCode}" />)
                                                    </div>
                                                </c:if>
                                                <div class="small text-muted"><c:out value="${req.contentBody}" /></div>
                                                <c:if test="${req.hasAttachment}">
                                                    <div class="mt-1">
                                                        <a href="${pageContext.request.contextPath}/care/medical-file?requestId=${req.id}"
                                                           class="btn btn-sm btn-outline-primary py-0 px-2">
                                                            <i class="bi bi-file-earmark-word-fill me-1"></i>Bệnh án (.docx)
                                                        </a>
                                                    </div>
                                                </c:if>
                                            </td>
                                            <td class="small">
                                                <c:if test="${not empty req.doctorName}">
                                                    <div><i class="bi bi-heart-pulse text-primary me-1"></i>BS: <strong><c:out value="${req.doctorName}" /></strong></div>
                                                </c:if>
                                                <c:if test="${not empty req.assignedStaffName}">
                                                    <div><i class="bi bi-person-badge text-teal me-1"></i>NV: <strong><c:out value="${req.assignedStaffName}" /></strong></div>
                                                </c:if>
                                                <c:if test="${not empty req.assessmentNote}">
                                                    <div class="text-success mt-1"><i class="bi bi-clipboard-check me-1"></i>BS đã tư vấn</div>
                                                </c:if>
                                                <c:if test="${not empty req.staffReplyNote}">
                                                    <div class="text-teal mt-1"><i class="bi bi-check2-circle me-1"></i>NV đã phản hồi</div>
                                                </c:if>
                                            </td>
                                            <td class="text-end text-nowrap">
                                                <c:if test="${req.status != 'ACCEPTED' and req.status != 'RESOLVED' and req.status != 'REJECTED' and req.status != 'CLOSED'}">
                                                    <div class="d-inline-flex gap-1">
                                                        <button type="button" class="btn btn-sm btn-bm-teal"
                                                                data-bs-toggle="modal" data-bs-target="#assignModal-${req.id}">
                                                            <i class="bi bi-sliders2-vertical me-1"></i>Xử lý yêu cầu
                                                        </button>
                                                        <button type="button" class="btn btn-sm btn-outline-danger"
                                                                data-bs-toggle="modal" data-bs-target="#rejectModal-${req.id}">
                                                            Từ chối
                                                        </button>
                                                    </div>
                                                </c:if>
                                            </td>
                                        </tr>

                                        <!-- Modal Phân loại / Chuyển xử lý -->
                                        <div class="modal fade" id="assignModal-${req.id}" tabindex="-1" aria-hidden="true">
                                            <div class="modal-dialog modal-lg">
                                                <div class="modal-content">
                                                    <form action="${pageContext.request.contextPath}/manager/care-requests" method="post">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                        <div class="modal-header">
                                                            <h5 class="modal-title fw-bold text-primary">Xử lý yêu cầu</h5>
                                                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                                                        </div>
                                                        <div class="modal-body">
                                                            <input type="hidden" name="requestId" value="${req.id}">
                                                            <input type="hidden" name="nextStatus" value="AUTO">
                                                            <div class="mb-3 p-3 rounded bg-light small">
                                                                <div class="fw-bold mb-1"><c:out value="${req.title}" /></div>
                                                                <div><c:out value="${req.contentBody}" /></div>
                                                            </div>
                                                            <c:if test="${not empty req.patientDoctorName or not empty req.patientNurseName or not empty req.patientCaregiverName}">
                                                                <div class="alert alert-info small py-2 mb-3">
                                                                    <i class="bi bi-person-check-fill me-1"></i>
                                                                    <strong>Đang phụ trách bệnh nhân:</strong>
                                                                    <c:if test="${not empty req.patientDoctorName}">
                                                                        <c:out value="${req.patientDoctorName}" />
                                                                    </c:if>
                                                                    <c:if test="${not empty req.patientNurseName}">
                                                                        <c:if test="${not empty req.patientDoctorName}"> &bull; </c:if>
                                                                        <c:out value="${req.patientNurseName}" />
                                                                    </c:if>
                                                                    <c:if test="${not empty req.patientCaregiverName}">
                                                                        <c:if test="${not empty req.patientDoctorName or not empty req.patientNurseName}"> &bull; </c:if>
                                                                        <c:out value="${req.patientCaregiverName}" />
                                                                    </c:if>
                                                                </div>
                                                            </c:if>

                                                            <c:set var="hasAssignedDocOpt" value="false" />
                                                            <c:if test="${req.patientDoctorId != null}">
                                                                <c:forEach var="doc" items="${doctors}">
                                                                    <c:if test="${req.patientDoctorId == doc.id}">
                                                                        <c:set var="hasAssignedDocOpt" value="true" />
                                                                    </c:if>
                                                                </c:forEach>
                                                            </c:if>
                                                            <c:set var="hasAssignedStaffOpt" value="false" />
                                                            <c:if test="${req.patientNurseId != null or req.patientCaregiverId != null}">
                                                                <c:forEach var="st" items="${clinicalStaff}">
                                                                    <c:if test="${st.id == req.patientNurseId or st.id == req.patientCaregiverId}">
                                                                        <c:set var="hasAssignedStaffOpt" value="true" />
                                                                    </c:if>
                                                                </c:forEach>
                                                            </c:if>

                                                            <div class="row g-3">
                                                                <div class="col-md-6">
                                                                    <label class="form-label fw-semibold small">Chuyển Bác sĩ tư vấn</label>
                                                                    <select name="doctorId" class="form-select">
                                                                        <option value="">-- Không chỉ định --</option>
                                                                        <c:choose>
                                                                            <c:when test="${hasAssignedDocOpt}">
                                                                                <optgroup label="Đang phụ trách bệnh nhân">
                                                                                    <c:forEach var="doc" items="${doctors}">
                                                                                        <c:if test="${req.patientDoctorId == doc.id}">
                                                                                            <option value="${doc.id}" ${req.doctorId == doc.id ? 'selected' : ''}>
                                                                                                <c:out value="${doc.label}" />
                                                                                            </option>
                                                                                        </c:if>
                                                                                    </c:forEach>
                                                                                </optgroup>
                                                                                <optgroup label="Bác sĩ khác">
                                                                                    <c:forEach var="doc" items="${doctors}">
                                                                                        <c:if test="${req.patientDoctorId != doc.id}">
                                                                                            <option value="${doc.id}" ${req.doctorId == doc.id ? 'selected' : ''}>
                                                                                                <c:out value="${doc.label}" />
                                                                                            </option>
                                                                                        </c:if>
                                                                                    </c:forEach>
                                                                                </optgroup>
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <c:forEach var="doc" items="${doctors}">
                                                                                    <option value="${doc.id}" ${req.doctorId == doc.id ? 'selected' : ''}>
                                                                                        <c:out value="${doc.label}" />
                                                                                    </option>
                                                                                </c:forEach>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </select>
                                                                </div>
                                                                <div class="col-md-6">
                                                                    <label class="form-label fw-semibold small">Chuyển Y tá / Nhân viên chăm sóc</label>
                                                                    <select name="assignedStaffId" class="form-select">
                                                                        <option value="">-- Không chỉ định --</option>
                                                                        <c:choose>
                                                                            <c:when test="${hasAssignedStaffOpt}">
                                                                                <optgroup label="Đang phụ trách bệnh nhân">
                                                                                    <c:forEach var="st" items="${clinicalStaff}">
                                                                                        <c:if test="${st.id == req.patientNurseId or st.id == req.patientCaregiverId}">
                                                                                            <option value="${st.id}" ${req.assignedStaffId == st.id ? 'selected' : ''}>
                                                                                                <c:out value="${st.label}" />
                                                                                            </option>
                                                                                        </c:if>
                                                                                    </c:forEach>
                                                                                </optgroup>
                                                                                <optgroup label="Nhân viên khác">
                                                                                    <c:forEach var="st" items="${clinicalStaff}">
                                                                                        <c:if test="${st.id != req.patientNurseId and st.id != req.patientCaregiverId}">
                                                                                            <option value="${st.id}" ${req.assignedStaffId == st.id ? 'selected' : ''}>
                                                                                                <c:out value="${st.label}" />
                                                                                            </option>
                                                                                        </c:if>
                                                                                    </c:forEach>
                                                                                </optgroup>
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <c:forEach var="st" items="${clinicalStaff}">
                                                                                    <option value="${st.id}" ${req.assignedStaffId == st.id ? 'selected' : ''}>
                                                                                        <c:out value="${st.label}" />
                                                                                    </option>
                                                                                </c:forEach>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </select>
                                                                </div>
                                                                <div class="col-12">
                                                                    <label class="form-label fw-semibold small">Phản hồi gửi gia đình (nếu có)</label>
                                                                    <textarea name="responseText" rows="3" class="form-control"
                                                                              placeholder="Nhập nội dung phản hồi tới gia đình..."><c:out value="${req.response}" /></textarea>
                                                                    <div class="form-text">Chỉ dùng khi Quản lý trả lời trực tiếp; nếu giao Bác sĩ / Nhân viên, phản hồi sẽ gửi sau khi xử lý xong.</div>
                                                                </div>
                                                            </div>
                                                        </div>
                                                        <div class="modal-footer justify-content-between">
                                                            <button type="button" class="btn btn-outline-danger"
                                                                    data-bs-dismiss="modal"
                                                                    data-bs-toggle="modal" data-bs-target="#rejectModal-${req.id}">
                                                                Từ chối
                                                            </button>
                                                            <div class="d-flex gap-2">
                                                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                                                                <button type="submit" name="action" value="assign" class="btn btn-bm-primary">Lưu xử lý</button>
                                                            </div>
                                                        </div>
                                                    </form>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Modal Từ chối yêu cầu -->
                                        <div class="modal fade" id="rejectModal-${req.id}" tabindex="-1" aria-hidden="true">
                                            <div class="modal-dialog">
                                                <div class="modal-content">
                                                    <form action="${pageContext.request.contextPath}/manager/care-requests" method="post">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                        <input type="hidden" name="requestId" value="${req.id}">
                                                        <input type="hidden" name="action" value="reject">
                                                        <div class="modal-header">
                                                            <h5 class="modal-title fw-bold text-danger">Từ chối yêu cầu</h5>
                                                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                                                        </div>
                                                        <div class="modal-body">
                                                            <div class="mb-3 p-3 rounded bg-light small">
                                                                <div class="fw-bold mb-1"><c:out value="${req.title}" /></div>
                                                                <div class="text-muted"><c:out value="${req.contentBody}" /></div>
                                                            </div>
                                                            <div>
                                                                <label class="form-label small fw-semibold">Lý do từ chối gửi gia đình *</label>
                                                                <textarea name="responseText" rows="3" class="form-control" required
                                                                          placeholder="Nêu rõ lý do từ chối để gia đình nắm được..."></textarea>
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
