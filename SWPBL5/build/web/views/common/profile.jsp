<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Thông tin cá nhân" /></jsp:include>
<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp" />
    <main class="flex-grow-1 p-4 dscc-main">
        <div class="card-medical mx-auto" style="max-width:760px">
            <div class="card-medical-header"><span><i class="bi bi-person-vcard me-2"></i>THÔNG TIN CÁ NHÂN</span></div>
            <div class="p-4">
                <c:if test="${not empty success}"><div class="alert alert-success"><c:out value="${success}" /></div></c:if>
                <c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}" /></div></c:if>
                <form method="post" action="${pageContext.request.contextPath}/profile">
                    <div class="mb-3"><label class="form-label" for="fullName">Họ và tên</label><input class="form-control" id="fullName" name="fullName" maxlength="100" required value="${fn:escapeXml(sessionScope.currentUser.fullName)}"></div>
                    <div class="mb-3"><label class="form-label" for="email">Email đăng nhập</label><input class="form-control" id="email" readonly value="${fn:escapeXml(sessionScope.currentUser.email)}"><div class="form-text">Email là định danh đăng nhập; cần xác minh email nếu muốn thay đổi.</div></div>
                    <div class="mb-4"><label class="form-label" for="phone">Số điện thoại</label><input class="form-control" id="phone" name="phone" maxlength="20" value="${fn:escapeXml(sessionScope.currentUser.phone)}"></div>
                    <button class="btn btn-bm-primary" type="submit"><i class="bi bi-save me-1"></i>Lưu thông tin</button>
                </form>
            </div>
        </div>
    </main>
</div>
<jsp:include page="/views/common/footer.jsp" />
