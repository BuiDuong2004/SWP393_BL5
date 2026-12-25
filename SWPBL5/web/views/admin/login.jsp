<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- Màn hình xác thực dùng chung thương hiệu và design system --%>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Đăng nhập hệ thống" />
    <jsp:param name="bodyClass" value="dscc-auth-body dscc-login-body" />
</jsp:include>

<div class="container">
    <div class="row align-items-center justify-content-center g-4 py-4">
        <div class="col-11 col-sm-9 col-md-8 col-lg-5">
            <aside class="dscc-auth-contact h-100">
                <div class="auth-contact-orb"><i class="bi bi-heart-pulse-fill"></i></div>
                <span class="auth-contact-eyebrow">DSCC CARE CENTER</span>
                <h2 class="fw-bold mt-2">Chăm sóc tận tâm,<br>kết nối an tâm.</h2>
                <p class="text-white-50">Cần hỗ trợ đăng nhập hoặc sử dụng hệ thống? Liên hệ đội ngũ quản lý.</p>
                <div class="auth-contact-info">
                    <div><span class="auth-contact-icon"><i class="bi bi-chat-dots-fill"></i></span><span><small>Zalo / Điện thoại</small><strong>0972 757 184</strong></span></div>
                    <div><span class="auth-contact-icon"><i class="bi bi-envelope-fill"></i></span><span><small>Email Admin</small><strong>duongbdh2004vk@gmail.com</strong></span></div>
                </div>
                <div class="auth-contact-note"><i class="bi bi-shield-check me-2"></i>Thông tin tài khoản được bảo vệ an toàn.</div>
            </aside>
        </div>
        <div class="col-11 col-sm-9 col-md-8 col-lg-5 col-xl-4">
            <div class="dscc-auth-card">
                <div class="dscc-auth-banner">
                    <div class="dscc-auth-logo">
                        <i class="bi bi-hospital-fill"></i>
                    </div>
                    <h4 class="fw-bold mb-1">DSCC CARE CENTER</h4>
                    <p class="mb-0 small opacity-75">Hệ thống Quản lý Chăm sóc Sa sút Trí tuệ</p>
                </div>

                <div class="p-4">
                    <h5 class="fw-bold text-primary mb-1">Đăng nhập hệ thống</h5>
                    <p class="text-muted small mb-4">Đăng nhập bằng địa chỉ email đã đăng ký</p>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center small py-2" role="alert">
                            <i class="bi bi-exclamation-triangle-fill me-2"></i>
                            <div><c:out value="${error}" /></div>
                        </div>
                    </c:if>
                    <c:if test="${not empty success}">
                        <div class="alert alert-success d-flex align-items-center small py-2" role="alert">
                            <i class="bi bi-check-circle-fill me-2"></i>
                            <div><c:out value="${success}" /></div>
                        </div>
                    </c:if>

                    <form action="${pageContext.request.contextPath}/login" method="post">
                        <div class="mb-3">
                            <label for="email" class="form-label fw-medium">Email (Gmail)</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light"><i class="bi bi-envelope text-primary"></i></span>
                                <input type="email" id="email" name="email" class="form-control"
                                       value="<c:out value='${param.email}' />"
                                       placeholder="name@gmail.com" autocomplete="email" required autofocus>
                            </div>
                        </div>

                        <div class="mb-4">
                            <label for="password" class="form-label fw-medium">Mật khẩu</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light"><i class="bi bi-lock text-primary"></i></span>
                                    <input type="password" id="password" name="password" class="form-control"
                                       placeholder="Nhập mật khẩu" autocomplete="current-password" required>
                            </div>
                        </div>

                        <button type="submit" class="btn btn-bm-primary w-100 py-2">
                            <i class="bi bi-box-arrow-in-right me-1"></i>Đăng nhập
                        </button>
                    </form>

                    <div class="text-end mt-3 small">
                        <a href="${pageContext.request.contextPath}/forgot-password" class="text-decoration-none">Quên mật khẩu?</a>
                    </div>

                    <div class="text-center mt-4 pt-3 border-top small">
                        <span class="text-muted">Chưa có tài khoản?</span>
                        <a href="${pageContext.request.contextPath}/register" class="fw-semibold text-decoration-none ms-1">
                            Đăng ký ngay
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<%-- Nhúng Footer & Bootstrap JS Bundle chung --%>
<jsp:include page="/views/common/footer.jsp" />
