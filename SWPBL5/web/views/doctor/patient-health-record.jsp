<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/views/common/header.jsp"/>
<jsp:include page="/views/common/sidebar.jsp"/>
<div class="container-fluid py-3">
  <h4>Hồ sơ y tế của bệnh nhân</h4>

  <div class="card mb-3"><div class="card-header">Thông tin đăng ký</div>
    <table class="table table-sm mb-0">
      <tr><th style="width:240px">Bệnh nhân</th><td><c:out value="${req.patientName}"/></td></tr>
      <tr><th>Ngày sinh</th><td><fmt:formatDate value="${req.patientDob}" pattern="dd/MM/yyyy"/></td></tr>
      <tr><th>Giới tính</th><td>
        <c:choose><c:when test="${req.patientGender == 'M'}">Nam</c:when>
          <c:when test="${req.patientGender == 'F'}">Nữ</c:when><c:otherwise>Khác</c:otherwise></c:choose></td></tr>
      <tr><th>Ngày muốn nhập viện</th><td><fmt:formatDate value="${req.desiredAdmitDate}" pattern="dd/MM/yyyy"/></td></tr>
      <tr><th>Hình thức lưu trú</th><td>${req.stayType == 'SHORT_TERM' ? 'Ngắn ngày' : 'Lâu dài'}</td></tr>
      <tr><th>Dự kiến rời viện</th><td><fmt:formatDate value="${req.expectedDepartureDate}" pattern="dd/MM/yyyy"/></td></tr>
      <tr><th>Giường mong muốn</th><td><c:out value="${req.preferredBedLabel}"/></td></tr>
      <tr><th>Tiêu đề</th><td><c:out value="${req.title}"/></td></tr>
      <tr><th>Nội dung</th><td style="white-space:pre-wrap"><c:out value="${req.contentBody}"/></td></tr>
      <tr><th>Người gửi (gia đình)</th><td><c:out value="${req.familyName}"/> - <c:out value="${req.familyPhone}"/></td></tr>
    </table>
  </div>

  <div class="card mb-3">
    <div class="card-header d-flex justify-content-between">
      <span>Giấy khám sức khỏe (Mẫu số 03)</span>
      <c:if test="${req.hasAttachment}">
        <a class="btn btn-sm btn-outline-primary"
           href="${pageContext.request.contextPath}/doctor/patient-health/file?requestId=${req.id}">Tải file Word gốc</a>
      </c:if>
    </div>
    <c:choose>
      <c:when test="${empty exam}">
        <div class="card-body text-muted">Gia đình chưa tải lên hồ sơ bệnh án.</div>
      </c:when>
      <c:otherwise>
        <table class="table table-sm table-bordered mb-0">
          <c:set var="g" value=""/>
          <c:forEach items="${fields}" var="f">
            <c:if test="${f.group ne g}">
              <tr class="table-light"><th colspan="2"><c:out value="${f.group}"/></th></tr>
              <c:set var="g" value="${f.group}"/>
            </c:if>
            <tr>
              <td style="width:240px"><c:out value="${f.label}"/></td>
              <td style="white-space:pre-wrap"><c:choose>
                <c:when test="${f.check}">${exam[f.key] == '1' ? '☑ Có' : '☐ Không'}</c:when>
                <c:otherwise><c:out value="${exam[f.key]}"/></c:otherwise>
              </c:choose></td>
            </tr>
          </c:forEach>
        </table>
        <div class="card-footer small text-muted">
          File: <c:out value="${exam.original_file_name}"/> · tải lên lúc ${exam.uploaded_at}
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<jsp:include page="/views/common/footer.jsp"/>