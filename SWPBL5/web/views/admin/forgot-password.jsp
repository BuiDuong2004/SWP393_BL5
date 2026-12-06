<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Quên mật khẩu" />
    <jsp:param name="bodyClass" value="dscc-auth-body dscc-login-body" />
</jsp:include>

<div class="container">
    <div class="row justify-content-center">
        <div class="col-11 col-sm-9 col-md-7 col-lg-5">
            <div class="dscc-auth-card">
                <div class="dscc-auth-banner">
                    <div class="dscc-auth-logo"><i class="bi bi-envelope-lock-fill"></i></div>
                    <h4 class="fw-bold mb-1">ĐẶT LẠI MẬT KHẨU</h4>
                    <p class="mb-0 small opacity-75">Mã xác nhận sẽ được gửi đến email đăng ký</p>
                </div>
                <div class="p-4">
                    <h5 class="fw-bold text-primary mb-1">Quên mật khẩu?</h5>
                    <p class="text-muted small mb-4">Nhập Gmail bạn đã dùng khi đăng ký.</p>
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger small" role="alert"><c:out value="${error}" /></div>
                    </c:if>
                    <form action="${pageContext.request.contextPath}/forgot-password" method="post">
                        <div class="mb-4">
                            <label for="resetEmail" class="form-label fw-medium">Email đăng ký</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light"><i class="bi bi-envelope text-primary"></i></span>
                                <input type="email" id="resetEmail" name="email" class="form-control"
                                       value="<c:out value='${param.email}' />" placeholder="name@gmail.com"
                                       autocomplete="email" required autofocus>
                            </div>
                        </div>
                        <button type="submit" class="btn btn-bm-primary w-100 py-2">
                            <i class="bi bi-send me-1"></i>Gửi mã xác nhận
                        </button>
                    </form>
                    <div class="text-center mt-4 pt-3 border-top small">
                        <a href="${pageContext.request.contextPath}/login" class="fw-semibold text-decoration-none">
                            <i class="bi bi-arrow-left me-1"></i>Quay lại đăng nhập
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<jsp:include page="/views/common/footer.jsp" />
