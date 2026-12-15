<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Trang chủ" />
</jsp:include>
<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp" />
    <main class="flex-grow-1 p-4 dscc-main">
        <div class="mb-4">
            <h4 class="fw-bold text-primary mb-1">CHÀO MỪNG ĐẾN DSCC CARE CENTER</h4>
            <p class="text-muted mb-0">Xin chào <strong><c:out value="${sessionScope.currentUser.fullName}" /></strong>.</p>
        </div>
        <div class="card-medical">
            <div class="card-medical-header"><span><i class="bi bi-heart-pulse me-2"></i>KHÔNG GIAN LÀM VIỆC</span></div>
            <div class="p-4">
                <p class="mb-2">Bạn đã đăng nhập thành công với vai trò
                    <span class="badge bg-primary-subtle text-primary"><c:out value="${sessionScope.currentUser.roleName}" /></span>.
                </p>
                <p class="text-muted mb-0">Các chức năng theo vai trò sẽ hiển thị tại menu điều hướng khi được triển khai.</p>
                <c:if test="${sessionScope.currentUser.roleName == 'NURSE' || sessionScope.currentUser.roleName == 'CAREGIVER'}">
                    <div class="d-flex flex-wrap gap-2 mt-3">
                        <a href="${pageContext.request.contextPath}/care/my-tasks" class="btn btn-bm-primary">
                            <i class="bi bi-clipboard2-check-fill me-1"></i>Nhiệm vụ của tôi
                        </a>
                        <a href="${pageContext.request.contextPath}/care/task-result" class="btn btn-outline-primary">
                            <i class="bi bi-pencil-square me-1"></i>Ghi nhận kết quả
                        </a>
                    </div>
                </c:if>
            </div>
        </div>
    </main>
</div>
<jsp:include page="/views/common/footer.jsp" />
