<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Danh sách & Hồ sơ bệnh nhân" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="${activeMenu}" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-0">DANH SÁCH &amp; HỒ SƠ BỆNH NHÂN</h4>
            </div>
            <c:if test="${sessionScope.currentUser.roleName == 'MANAGER'}">
                <a href="${pageContext.request.contextPath}/manager/admission" class="btn btn-bm-primary">
                    <i class="bi bi-person-plus-fill me-1"></i>Tiếp nhận bệnh nhân mới
                </a>
            </c:if>
        </div>

        <c:if test="${param.msg == 'notfound'}">
            <div class="alert alert-warning mb-4">Không tìm thấy hồ sơ bệnh nhân yêu cầu.</div>
        </c:if>
        <jsp:include page="/views/common/error-alerts.jsp" />

        <div class="card-medical">
            <div class="card-medical-header">
                <span><i class="bi bi-person-lines-fill me-2"></i>HỒ SƠ BỆNH NHÂN</span>
                <span class="badge bg-primary-subtle text-primary">${patients.size()} hồ sơ</span>
            </div>

            <div class="p-3 border-bottom bg-light">
                <form action="${pageContext.request.contextPath}${basePath}" method="get" class="row g-2 align-items-end">
                    <div class="col-md-5">
                        <label class="form-label small fw-medium mb-1">Tìm theo mã BN, họ tên, CCCD</label>
                        <input type="text" name="keyword" class="form-control form-control-sm"
                               value="<c:out value='${keyword}' />" placeholder="VD: BN00001 hoặc Nguyễn Văn...">
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-medium mb-1">Trạng thái nội trú</label>
                        <select name="status" class="form-select form-select-sm">
                            <option value="">Tất cả trạng thái</option>
                            <option value="ADMITTED" ${status == 'ADMITTED' ? 'selected' : ''}>Đang nội trú</option>
                            <option value="DISCHARGED" ${status == 'DISCHARGED' ? 'selected' : ''}>Đã xuất viện</option>
                            <option value="DECEASED" ${status == 'DECEASED' ? 'selected' : ''}>Đã mất</option>
                        </select>
                    </div>
                    <div class="col-md-3 d-flex gap-1">
                        <button type="submit" class="btn btn-sm btn-bm-primary flex-grow-1">
                            <i class="bi bi-search me-1"></i>Tìm kiếm
                        </button>
                        <a href="${pageContext.request.contextPath}${basePath}" class="btn btn-sm btn-outline-secondary" title="Xóa bộ lọc">
                            <i class="bi bi-x-lg"></i>
                        </a>
                    </div>
                </form>
            </div>

            <div class="p-3">
                <div class="table-responsive">
                    <table class="table table-medical table-hover align-middle mb-0">
                        <thead>
                            <tr class="text-nowrap">
                                <th style="width: 105px;">Mã BN</th>
                                <th style="min-width: 165px;">Họ tên &amp; Ngày sinh</th>
                                <th style="min-width: 130px;">Phòng / Giường</th>
                                <th style="min-width: 210px;">CCCD &amp; Địa chỉ</th>
                                <th style="min-width: 230px;">Nhân sự &amp; Family liên kết</th>
                                <th class="text-center" style="width: 125px;">Trạng thái</th>
                                <th class="text-end" style="width: 130px;">Chi tiết</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty patients}">
                                    <tr>
                                        <td colspan="7" class="text-center text-muted py-4">
                                            <i class="bi bi-inbox fs-3 d-block mb-2"></i>
                                            Chưa có hồ sơ bệnh nhân nào phù hợp.
                                        </td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="pt" items="${patients}">
                                        <tr>
                                            <td class="fw-bold text-primary text-nowrap"><c:out value="${pt.patientCode}" /></td>
                                            <td>
                                                <div class="fw-semibold text-dark"><c:out value="${pt.fullName}" /></div>
                                                <small class="text-muted text-nowrap">
                                                    <c:choose>
                                                        <c:when test="${pt.dateOfBirth != null}">
                                                            Sinh: <fmt:formatDate value="${pt.dateOfBirth}" pattern="dd/MM/yyyy" />
                                                        </c:when>
                                                        <c:otherwise>Chưa rõ ngày sinh</c:otherwise>
                                                    </c:choose>
                                                    &bull;
                                                    <c:choose>
                                                        <c:when test="${pt.gender == 'M'}">Nam</c:when>
                                                        <c:when test="${pt.gender == 'F'}">Nữ</c:when>
                                                        <c:otherwise>Khác</c:otherwise>
                                                    </c:choose>
                                                </small>
                                            </td>
                                            <td class="small">
                                                <c:choose>
                                                    <c:when test="${not empty pt.roomName}">
                                                        <div class="fw-semibold text-dark"><c:out value="${pt.roomName}" /></div>
                                                        <div class="text-muted">Giường <c:out value="${pt.bedNumber}" /></div>
                                                    </c:when>
                                                    <c:otherwise><span class="text-muted fst-italic">Chưa xếp giường</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="small" style="max-width: 240px;">
                                                <c:choose>
                                                    <c:when test="${not empty pt.idCardNo}">
                                                        <div class="fw-medium text-dark">CCCD: <c:out value="${pt.idCardNo}" /></div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div class="text-muted fst-italic">Chưa cập nhật CCCD</div>
                                                    </c:otherwise>
                                                </c:choose>
                                                <c:if test="${not empty pt.address}">
                                                    <div class="text-muted"><c:out value="${pt.address}" /></div>
                                                </c:if>
                                            </td>
                                            <td class="small">
                                                <c:if test="${not empty pt.doctorName}">
                                                    <div class="text-dark">
                                                        <span class="text-muted">Bác sĩ:</span>
                                                        <c:out value="${fn:startsWith(pt.doctorName, 'BS.') ? fn:trim(fn:substringAfter(pt.doctorName, 'BS.')) : pt.doctorName}" />
                                                    </div>
                                                </c:if>
                                                <c:if test="${not empty pt.nurseName}">
                                                    <div class="text-dark">
                                                        <span class="text-muted">Y tá:</span>
                                                        <c:out value="${fn:startsWith(pt.nurseName, 'YT.') ? fn:trim(fn:substringAfter(pt.nurseName, 'YT.')) : pt.nurseName}" />
                                                    </div>
                                                </c:if>
                                                <c:if test="${not empty pt.caregiverName}">
                                                    <div class="text-dark">
                                                        <span class="text-muted">Điều dưỡng:</span>
                                                        <c:set var="cleanCg" value="${fn:startsWith(pt.caregiverName, 'ĐD.') ? fn:trim(fn:substringAfter(pt.caregiverName, 'ĐD.')) : (fn:startsWith(pt.caregiverName, 'CS.') ? fn:trim(fn:substringAfter(pt.caregiverName, 'CS.')) : pt.caregiverName)}" />
                                                        <c:out value="${cleanCg}" />
                                                    </div>
                                                </c:if>
                                                <c:choose>
                                                    <c:when test="${not empty pt.primaryFamilySummary}">
                                                        <div class="text-success mt-1"><i class="bi bi-people-fill me-1"></i><c:out value="${pt.primaryFamilySummary}" /></div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div class="text-warning-emphasis mt-1">Chưa liên kết Family</div>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-center text-nowrap">
                                                <c:choose>
                                                    <c:when test="${pt.admissionStatus == 'ADMITTED'}">
                                                        <span class="badge rounded-pill bg-success-subtle text-success border border-success-subtle px-2 py-1">Đang nội trú</span>
                                                    </c:when>
                                                    <c:when test="${pt.admissionStatus == 'DISCHARGED'}">
                                                        <span class="badge rounded-pill bg-secondary-subtle text-secondary-emphasis border border-secondary-subtle px-2 py-1">Đã xuất viện</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge rounded-pill bg-dark text-white px-2 py-1">Đã mất</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end text-nowrap">
                                                <a href="${pageContext.request.contextPath}${basePath}?id=${pt.id}" class="btn btn-sm btn-bm-teal text-nowrap px-3">
                                                    <i class="bi bi-eye me-1"></i>Xem hồ sơ
                                                </a>
                                            </td>
                                        </tr>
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
