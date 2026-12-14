<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Hồ sơ y tế của bệnh nhân" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="doctor-patients" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <h4 class="fw-bold text-primary mb-0">HỒ SƠ Y TẾ CỦA BỆNH NHÂN</h4>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-danger mb-4"><c:out value="${error}"/></div>
        </c:if>

        <form method="get" action="${pageContext.request.contextPath}/doctor/patients" class="row g-2 mb-4">
            <div class="col-md-6">
                <select name="requestId" class="form-select" onchange="this.form.submit()">
                    <option value="">-- Chọn hồ sơ nhập viện cần xem --</option>
                    <c:forEach var="r" items="${requestList}">
                        <option value="${r.id}" ${r.id == param.requestId ? 'selected' : ''}>
                            #${r.id} - <c:out value="${r.patientName}"/> (<c:out value="${r.familyName}"/>) - ${r.status}
                        </option>
                    </c:forEach>
                </select>
            </div>
        </form>

        <c:choose>
            <c:when test="${empty req}">
                <div class="card-medical">
                    <div class="p-4 text-muted">Chọn một hồ sơ ở trên để xem thông tin nhập viện và hồ sơ bệnh án.</div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="card-medical mb-4">
                    <div class="card-medical-header">
                        <span><i class="bi bi-file-medical-fill me-2"></i>THÔNG TIN ĐĂNG KÝ NHẬP VIỆN</span>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-sm table-hover align-middle mb-0">
                            <tr><th class="ps-3" style="width:240px">Bệnh nhân</th><td><c:out value="${req.patientName}"/></td></tr>
                            <tr><th class="ps-3">Ngày sinh</th><td><fmt:formatDate value="${req.patientDob}" pattern="dd/MM/yyyy"/></td></tr>
                            <tr><th class="ps-3">Giới tính</th><td>
                                <c:choose><c:when test="${req.patientGender == 'M'}">Nam</c:when>
                                    <c:when test="${req.patientGender == 'F'}">Nữ</c:when><c:otherwise>Khác</c:otherwise></c:choose></td></tr>
                            <tr><th class="ps-3">Ngày muốn nhập viện</th><td><fmt:formatDate value="${req.desiredAdmitDate}" pattern="dd/MM/yyyy"/></td></tr>
                            <tr><th class="ps-3">Hình thức lưu trú</th><td>${req.stayType == 'SHORT_TERM' ? 'Ngắn ngày' : 'Lâu dài'}</td></tr>
                            <tr><th class="ps-3">Dự kiến rời viện</th><td><fmt:formatDate value="${req.expectedDepartureDate}" pattern="dd/MM/yyyy"/></td></tr>
                            <tr><th class="ps-3">Giường mong muốn</th><td><c:out value="${req.preferredBedLabel}"/></td></tr>
                            <tr><th class="ps-3">Tiêu đề</th><td><c:out value="${req.title}"/></td></tr>
                            <tr><th class="ps-3">Nội dung</th><td style="white-space:pre-wrap"><c:out value="${req.contentBody}"/></td></tr>
                            <tr><th class="ps-3">Người gửi (gia đình)</th><td><c:out value="${req.familyName}"/> - <c:out value="${req.familyPhone}"/></td></tr>
                        </table>
                    </div>
                </div>

                <div class="card-medical mb-3">
                    <div class="card-medical-header">
                        <span><i class="bi bi-clipboard2-pulse-fill me-2"></i>HỒ SƠ BỆNH ÁN (MẪU SỐ 03)</span>
                        <c:if test="${req.hasAttachment}">
                            <a class="btn btn-sm btn-outline-primary"
                               href="${pageContext.request.contextPath}/doctor/patient-health/file?requestId=${req.id}">Tải file Word gốc</a>
                        </c:if>
                    </div>
                    <c:choose>
                        <c:when test="${empty exam}">
                            <div class="p-4 text-muted">Gia đình chưa tải lên hồ sơ bệnh án.</div>
                        </c:when>
                        <c:otherwise>
                            <div class="table-responsive">
                                <table class="table table-sm table-bordered mb-0">
                                    <c:set var="g" value=""/>
                                    <c:forEach items="${fields}" var="f">
                                        <c:if test="${f.group ne g}">
                                            <tr class="table-light"><th colspan="2" class="ps-3"><c:out value="${f.group}"/></th></tr>
                                            <c:set var="g" value="${f.group}"/>
                                        </c:if>
                                        <tr>
                                            <td class="ps-3" style="width:240px"><c:out value="${f.label}"/></td>
                                            <td style="white-space:pre-wrap"><c:choose>
                                                <c:when test="${f.check}">${exam[f.key] == '1' ? '☑ Có' : '☐ Không'}</c:when>
                                                <c:otherwise><c:out value="${exam[f.key]}"/></c:otherwise>
                                            </c:choose></td>
                                        </tr>
                                    </c:forEach>
                                </table>
                            </div>
                            <div class="px-3 py-2 border-top small text-muted">
                                File: <c:out value="${exam.original_file_name}"/> · tải lên lúc ${exam.uploaded_at}
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:otherwise>
        </c:choose>
    </main>
</div>

<jsp:include page="/views/common/footer.jsp" />