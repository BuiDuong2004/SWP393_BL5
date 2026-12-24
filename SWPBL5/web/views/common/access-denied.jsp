<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Không có quyền truy cập" />
    <jsp:param name="hideMenu" value="true" />
</jsp:include>

<main class="container py-5" style="max-width: 760px;">
    <section class="card border-0 shadow-sm p-4 p-md-5 text-center" role="alert">
        <div class="text-warning mb-3"><i class="bi bi-shield-lock display-3" aria-hidden="true"></i></div>
        <p class="text-uppercase text-muted fw-semibold small mb-2">Truy cập bị từ chối</p>
        <h1 class="h3 fw-bold mb-3">Tài khoản của bạn chưa được phép sử dụng chức năng này</h1>
        <p class="text-muted mb-3">Liên kết này có thể dành cho vai trò khác. Hãy quay về khu vực làm việc phù hợp với tài khoản của bạn.</p>
        <c:if test="${not empty requestScope.deniedRole}">
            <p class="small text-muted">Vai trò hiện tại: <strong><c:out value="${requestScope.deniedRole}" /></strong></p>
        </c:if>
        <div class="d-flex flex-wrap justify-content-center gap-2 mt-2">
            <a class="btn btn-success" href="${pageContext.request.contextPath}/home"><i class="bi bi-house-door me-1"></i>Về trang của tôi</a>
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/"><i class="bi bi-arrow-left me-1"></i>Trang chủ</a>
        </div>
    </section>
</main>

<jsp:include page="/views/common/footer.jsp" />
