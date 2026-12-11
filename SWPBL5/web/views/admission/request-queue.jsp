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
            <a href="${pageContext.request.contextPath}/manager/admission" class="btn btn-bm-primary">
                <i class="bi bi-person-plus-fill me-1"></i>Quyết định tiếp nhận
            </a>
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
        <c:if test="${not empty param.err}">
            <div class="alert alert-danger mb-4"><c:out value="${param.err}" /></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-danger mb-4"><c:out value="${error}" /></div>
        </c:if>

        <!-- Thanh tóm tắt sức chứa v_admission_capacity -->
        <c:if test="${capacity != null}">
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="stat-card">
                        <div>
                            <div class="text-muted small fw-semibold">Giường trống</div>
                            <div class="fs-4 fw-bold text-primary">${capacity.freeBeds} / ${capacity.totalBeds}</div>
                        </div>
                        <span class="stat-card-icon bg-primary-subtle text-primary"><i class="bi bi-hospital"></i></span>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="stat-card">
                        <div>
                            <div class="text-muted small fw-semibold">Slot Caregiver còn trống</div>
                            <div class="fs-4 fw-bold text-success">${capacity.freeCaregiverSlots} / ${capacity.caregiverSlots}</div>
                        </div>
                        <span class="stat-card-icon bg-success-subtle text-success"><i class="bi bi-people"></i></span>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="stat-card">
                        <div>
                            <div class="text-muted small fw-semibold">Tiếp nhận thêm tối đa</div>
                            <div class="fs-4 fw-bold ${capacity.canAdmitMore > 0 ? 'text-success' : 'text-danger'}">${capacity.canAdmitMore} bệnh nhân</div>
                        </div>
                        <span class="stat-card-icon ${capacity.canAdmitMore > 0 ? 'bg-success-subtle text-success' : 'bg-danger-subtle text-danger'}">
                            <i class="bi bi-check2-square"></i>
                        </span>
                    </div>
                </div>
            </div>
        </c:if>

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
                            <option value="ADMISSION" ${filterType == 'ADMISSION' ? 'selected' : ''}>Xin tiếp nhận</option>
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
                            <option value="RECEIVED" ${filterStatus == 'RECEIVED' ? 'selected' : ''}>Đã tiếp nhận</option>
                            <option value="ASSESSING" ${filterStatus == 'ASSESSING' ? 'selected' : ''}>Đang đánh giá</option>
                            <option value="IN_PROGRESS" ${filterStatus == 'IN_PROGRESS' ? 'selected' : ''}>Đang xử lý</option>
                            <option value="ACCEPTED" ${filterStatus == 'ACCEPTED' ? 'selected' : ''}>Đã chấp nhận</option>
                            <option value="RESOLVED" ${filterStatus == 'RESOLVED' ? 'selected' : ''}>Đã phản hồi</option>
                            <option value="REJECTED" ${filterStatus == 'REJECTED' ? 'selected' : ''}>Từ chối</option>
                            <option value="CLOSED" ${filterStatus == 'CLOSED' ? 'selected' : ''}>Đã đóng</option>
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
                                                <c:if test="${req.requestType == 'ADMISSION'}">
                                                    <div class="small text-primary">
                                                        BN: <strong><c:out value="${req.patientName}" /></strong> (<fmt:formatDate value="${req.patientDob}" pattern="dd/MM/yyyy" />)
                                                        <c:if test="${req.desiredAdmitDate != null}">
                                                            | Ngày vào: <strong><fmt:formatDate value="${req.desiredAdmitDate}" pattern="dd/MM/yyyy" /></strong>
                                                        </c:if>
                                                        | <span>${req.stayType == 'SHORT_TERM' ? 'Ngắn ngày' : 'Ở lâu dài'}</span>
                                                        <c:if test="${req.expectedDepartureDate != null}">
                                                            | Ngày đi: <strong><fmt:formatDate value="${req.expectedDepartureDate}" pattern="dd/MM/yyyy" /></strong>
                                                        </c:if>
                                                        <c:if test="${not empty req.preferredBedLabel}">
                                                            | Đặt trước: <strong><c:out value="${req.preferredBedLabel}" /></strong>
                                                        </c:if>
                                                    </div>
                                                </c:if>
                                                <c:if test="${not empty req.linkedPatientName and req.requestType != 'ADMISSION'}">
                                                    <div class="small text-primary">
                                                        BN: <strong><c:out value="${req.linkedPatientName}" /></strong> (<c:out value="${req.patientCode}" />)
                                                    </div>
                                                </c:if>
                                                <div class="small text-muted"><c:out value="${req.contentBody}" /></div>
                                                <c:if test="${req.hasAttachment}">
                                                    <div class="mt-1">
                                                        <a href="${pageContext.request.contextPath}/care/medical-file?requestId=${req.id}"
                                                           target="_blank" class="btn btn-sm btn-outline-danger py-0 px-2">
                                                            <i class="bi bi-file-earmark-pdf-fill me-1"></i>Bệnh án PDF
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
                                                <c:if test="${not empty req.capacityNote}">
                                                    <div class="text-muted">Sức chứa: <c:out value="${req.capacityNote}" /></div>
                                                </c:if>
                                                <c:if test="${not empty req.assessmentNote}">
                                                    <div class="text-success mt-1"><i class="bi bi-clipboard-check me-1"></i>BS đã ghi đánh giá</div>
                                                </c:if>
                                            </td>
                                            <td class="text-end text-nowrap">
                                                <c:choose>
                                                    <c:when test="${req.status == 'ACCEPTED' and req.patientId != null}">
                                                        <a href="${pageContext.request.contextPath}/manager/patients?id=${req.patientId}" class="btn btn-sm btn-outline-success">
                                                            <i class="bi bi-person-vcard me-1"></i>Xem hồ sơ
                                                        </a>
                                                    </c:when>
                                                    <c:when test="${req.status != 'ACCEPTED' and req.status != 'REJECTED' and req.status != 'CLOSED'}">
                                                        <button type="button" class="btn btn-sm btn-bm-teal"
                                                                data-bs-toggle="modal" data-bs-target="#assignModal-${req.id}">
                                                            <i class="bi bi-sliders2-vertical me-1"></i>Xử lý yêu cầu
                                                        </button>
                                                        <c:if test="${req.requestType == 'ADMISSION'}">
                                                            <a href="${pageContext.request.contextPath}/manager/admission" class="btn btn-sm btn-outline-primary">
                                                                Quyết định tiếp nhận
                                                            </a>
                                                        </c:if>
                                                    </c:when>
                                                </c:choose>
                                            </td>
                                        </tr>

                                        <!-- Modal Phân loại / Chuyển xử lý -->
                                        <div class="modal fade" id="assignModal-${req.id}" tabindex="-1" aria-hidden="true">
                                            <div class="modal-dialog modal-lg">
                                                <div class="modal-content">
                                                    <form action="${pageContext.request.contextPath}/manager/care-requests" method="post">
                                                        <div class="modal-header">
                                                            <h5 class="modal-title fw-bold text-primary">Xử lý yêu cầu</h5>
                                                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                                                        </div>
                                                        <div class="modal-body">
                                                            <input type="hidden" name="requestId" value="${req.id}">
                                                            <div class="mb-3 p-3 rounded bg-light small">
                                                                <div class="fw-bold mb-1"><c:out value="${req.title}" /></div>
                                                                <div><c:out value="${req.contentBody}" /></div>
                                                            </div>

                                                            <div class="row g-3">
                                                                <div class="col-12">
                                                                    <label class="form-label fw-semibold small">Trạng thái mới</label>
                                                                    <select name="nextStatus" class="form-select">
                                                                        <option value="RECEIVED" ${req.status == 'RECEIVED' ? 'selected' : ''}>RECEIVED (Đã tiếp nhận hồ sơ)</option>
                                                                        <option value="ASSESSING" ${req.requestType == 'ADMISSION' or req.status == 'ASSESSING' ? 'selected' : ''}>ASSESSING (Chuyển Bác sĩ đánh giá)</option>
                                                                        <option value="IN_PROGRESS" ${req.status == 'IN_PROGRESS' ? 'selected' : ''}>IN_PROGRESS (Đang xử lý)</option>
                                                                        <option value="RESOLVED" ${req.status == 'RESOLVED' ? 'selected' : ''}>RESOLVED (Hoàn tất tư vấn / Phản hồi)</option>
                                                                        <option value="CLOSED">CLOSED (Đóng yêu cầu &mdash; kết thúc)</option>
                                                                    </select>
                                                                </div>
                                                                <div class="col-md-6">
                                                                    <label class="form-label fw-semibold small">Chuyển Bác sĩ đánh giá / tư vấn</label>
                                                                    <select name="doctorId" class="form-select">
                                                                        <option value="">-- Không chỉ định --</option>
                                                                        <c:forEach var="doc" items="${doctors}">
                                                                            <option value="${doc.id}" ${req.doctorId == doc.id ? 'selected' : ''}>
                                                                                <c:out value="${doc.label}" />
                                                                            </option>
                                                                        </c:forEach>
                                                                    </select>
                                                                </div>
                                                                <div class="col-md-6">
                                                                    <label class="form-label fw-semibold small">Chuyển nhân viên thực hiện</label>
                                                                    <select name="assignedStaffId" class="form-select">
                                                                        <option value="">-- Không chỉ định --</option>
                                                                        <c:forEach var="st" items="${clinicalStaff}">
                                                                            <option value="${st.id}" ${req.assignedStaffId == st.id ? 'selected' : ''}>
                                                                                <c:out value="${st.label}" />
                                                                            </option>
                                                                        </c:forEach>
                                                                    </select>
                                                                </div>
                                                                <div class="col-12">
                                                                    <label class="form-label fw-semibold small">Phản hồi gửi Family (nếu có)</label>
                                                                    <textarea name="responseText" rows="3" class="form-control"
                                                                              placeholder="Nhập nội dung phản hồi tới gia đình..."><c:out value="${req.response}" /></textarea>
                                                                </div>
                                                            </div>
                                                        </div>
                                                        <div class="modal-footer justify-content-between">
                                                            <button type="submit" name="action" value="reject" class="btn btn-outline-danger"
                                                                    onclick="return confirm('Xác nhận từ chối yêu cầu này? Nhớ điền lý do vào ô Phản hồi.')">
                                                                Từ chối
                                                            </button>
                                                            <div class="d-flex gap-2">
                                                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                                                                <button type="submit" name="action" value="assign" class="btn btn-bm-primary">Lưu điều phối</button>
                                                            </div>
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
