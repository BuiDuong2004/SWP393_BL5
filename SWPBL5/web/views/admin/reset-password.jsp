<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Xác nhận đặt lại mật khẩu" />
    <jsp:param name="bodyClass" value="dscc-auth-body dscc-login-body" />
</jsp:include>

<div class="container">
    <div class="row justify-content-center">
        <div class="col-11 col-sm-9 col-md-7 col-lg-5">
            <div class="dscc-auth-card">
                <div class="dscc-auth-banner">
                    <div class="dscc-auth-logo"><i class="bi bi-shield-lock-fill"></i></div>
                    <h4 class="fw-bold mb-1">XÁC NHẬN EMAIL</h4>
                    <p class="mb-0 small opacity-75">Nhập mã trong email và tạo mật khẩu mới</p>
                </div>
                <div class="p-4">
                    <c:if test="${sent}">
                        <div class="alert alert-success small" role="status">
                            Nếu email đã được đăng ký, mã xác nhận sẽ đến trong hộp thư của bạn. Mã có hiệu lực 10 phút.
                        </div>
                    </c:if>
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger small" role="alert"><c:out value="${error}" /></div>
                    </c:if>
                    <form action="${pageContext.request.contextPath}/reset-password" method="post" autocomplete="off">
                        <div class="mb-3">
                            <label for="resetCode" class="form-label fw-medium">Mã xác nhận 6 số</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light"><i class="bi bi-key text-primary"></i></span>
                                <input type="text" id="resetCode" name="code" class="form-control"
                                       inputmode="numeric" pattern="[0-9]{6}" maxlength="6" required>
                            </div>
                        </div>
                        <div class="mb-3">
                            <label for="newPassword" class="form-label fw-medium">Mật khẩu mới</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light"><i class="bi bi-lock text-primary"></i></span>
                                <input type="password" id="newPassword" name="password" class="form-control"
                                       autocomplete="new-password" minlength="8" required>
                            </div>
                        </div>
                        <div class="mb-4">
                            <label for="confirmPassword" class="form-label fw-medium">Xác nhận mật khẩu mới</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light"><i class="bi bi-shield-check text-primary"></i></span>
                                <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                                       autocomplete="new-password" required>
                            </div>
                        </div>
                        <button type="submit" class="btn btn-bm-primary w-100 py-2">
                            <i class="bi bi-check2-circle me-1"></i>Cập nhật mật khẩu
                        </button>
                    </form>
                    <div class="text-center mt-4 pt-3 border-top small">
                        <a href="${pageContext.request.contextPath}/forgot-password" class="text-decoration-none">Yêu cầu mã mới</a>
                        <span class="text-muted mx-2">|</span>
                        <a href="${pageContext.request.contextPath}/login" class="text-decoration-none">Đăng nhập</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<jsp:include page="/views/common/footer.jsp" />
