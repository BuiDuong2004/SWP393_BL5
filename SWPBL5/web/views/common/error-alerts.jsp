<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${param.msg == 'dberr'}">
    <div class="alert alert-danger alert-dismissible fade show mb-4" role="alert">
        <i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${not empty param.dbErrMsg ? param.dbErrMsg : 'Hệ thống gặp lỗi khi xử lý dữ liệu. Vui lòng thử lại sau.'}" />
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
    </div>
</c:if>
<c:if test="${not empty param.err}">
    <div class="alert alert-danger mb-4"><c:out value="${param.err}" /></div>
</c:if>
<c:if test="${not empty error}">
    <div class="alert alert-danger d-flex align-items-center mb-4" role="alert">
        <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
        <div><c:out value="${error}" /></div>
    </div>
</c:if>
