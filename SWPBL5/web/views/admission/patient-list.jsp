<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Danh sách &amp; Hồ sơ bệnh nhân" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="${activeMenu}" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-1">DANH SÁCH &amp; HỒ SƠ BỆNH NHÂN</h4>
                <p class="text-muted mb-0">Tìm kiếm bệnh nhân, xem tình trạng nội trú, mức độ nhận thức và liên kết tài khoản Family.</p>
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
        <c:if test="${not empty error}">
            <div class="alert alert-danger mb-4"><c:out value="${error}" /></div>
        </c:if>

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
                            <option value="ADMITTED" ${status == 'ADMITTED' ? 'selected' : ''}>Đang nội trú (ADMITTED)</option>
                            <option value="DISCHARGED" ${status == 'DISCHARGED' ? 'selected' : ''}>Đã xuất viện (DISCHARGED)</option>
                            <option value="DECEASED" ${status == 'DECEASED' ? 'selected' : ''}>Đã mất (DECEASED)</option>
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
                            <tr>
                                <th>Mã BN</th>
                                <th>Họ tên &amp; Ngày sinh</th>
                                <th>Phòng / Giường</th>
                                <th>Nhận thức &amp; Nguy cơ</th>
                                <th>Nhân sự &amp; Family liên kết</th>
                                <th>Trạng thái</th>
                                <th class="text-end">Chi tiết</th>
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
                                            <td class="fw-bold text-primary"><c:out value="${pt.patientCode}" /></td>
                                            <td>
                                                <div class="fw-semibold"><c:out value="${pt.fullName}" /></div>
                                                <small class="text-muted">Sinh: ${pt.dateOfBirth} | <c:out value="${pt.gender}" /></small>
                                            </td>
                                            <td class="small">
                                                <c:choose>
                                                    <c:when test="${not empty pt.roomName}">
                                                        <span class="fw-medium"><c:out value="${pt.roomName}" /></span>
                                                        <div class="text-muted">Giường <c:out value="${pt.bedNumber}" /></div>
                                                    </c:when>
                                                    <c:otherwise><span class="text-muted">Chưa xếp giường</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="small">
                                                <span class="badge bg-primary-subtle text-primary"><c:out value="${pt.cognitiveLevel}" /></span>
                                                <c:if test="${pt.mmseScore != null}">
                                                    <span class="badge bg-info-subtle text-info-emphasis">MMSE: ${pt.mmseScore}</span>
                                                </c:if>
                                                <div class="text-muted mt-1">
                                                    Lạc: <strong><c:out value="${pt.wanderingRisk}" /></strong> |
                                                    Ngã: <strong><c:out value="${pt.fallRisk}" /></strong>
                                                </div>
                                            </td>
                                            <td class="small">
                                                <c:if test="${not empty pt.doctorName}">
                                                    <div>BS: <c:out value="${pt.doctorName}" /></div>
                                                </c:if>
                                                <c:if test="${not empty pt.caregiverName}">
                                                    <div>CG: <c:out value="${pt.caregiverName}" /></div>
                                                </c:if>
                                                <c:choose>
                                                    <c:when test="${not empty pt.primaryFamilySummary}">
                                                        <div class="text-success"><i class="bi bi-people me-1"></i><c:out value="${pt.primaryFamilySummary}" /></div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="text-warning-emphasis">Chưa liên kết Family</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${pt.admissionStatus == 'ADMITTED'}">
                                                        <span class="badge bg-success-subtle text-success">Đang nội trú</span>
                                                    </c:when>
                                                    <c:when test="${pt.admissionStatus == 'DISCHARGED'}">
                                                        <span class="badge bg-secondary-subtle text-secondary-emphasis">Đã xuất viện</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-dark">DECEASED</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end">
                                                <a href="${pageContext.request.contextPath}${basePath}?id=${pt.id}" class="btn btn-sm btn-bm-teal">
                                                    <i class="bi bi-eye me-1"></i>Xem &amp; Liên kết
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
