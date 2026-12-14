<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<%-- Màn hình xác thực dùng chung thương hiệu và design system --%>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Đăng nhập hệ thống" />
    <jsp:param name="bodyClass" value="dscc-auth-body dscc-login-body" />
</jsp:include>

<div class="container">
    <div class="row justify-content-center align-items-center g-4 g-xl-5 dscc-login-grid">
        <div class="col-12 col-lg-6 col-xl-6">
            <section class="dscc-login-info" aria-labelledby="loginInfoTitle">
                <div class="dscc-login-info-topline">
                    <span class="dscc-login-info-mark"><i class="bi bi-heart-pulse-fill"></i></span>
                    <span>CHĂM SÓC SA SÚT TRÍ TUỆ</span>
                </div>
                <h1 id="loginInfoTitle" class="dscc-login-info-title">Chăm sóc tận tâm,<br><span>kết nối trọn vẹn.</span></h1>
                <p class="dscc-login-info-lead">DSCC Care Center kết nối đội ngũ chăm sóc và gia đình để đồng hành cùng người bệnh trong từng ngày.</p>

                <div class="dscc-login-care-list">
                    <div class="dscc-login-care-item">
                        <span class="dscc-login-care-icon"><i class="bi bi-clipboard2-pulse"></i></span>
                        <div><strong>Theo dõi chăm sóc cá nhân</strong><span>Kế hoạch y tế và sinh hoạt được phối hợp rõ ràng.</span></div>
                    </div>
                    <div class="dscc-login-care-item">
                        <span class="dscc-login-care-icon teal"><i class="bi bi-people"></i></span>
                        <div><strong>Kết nối đúng vai trò</strong><span>Bác sĩ, điều dưỡng, nhân viên chăm sóc và gia đình.</span></div>
                    </div>
                    <div class="dscc-login-care-item">
                        <span class="dscc-login-care-icon gold"><i class="bi bi-shield-check"></i></span>
                        <div><strong>Thông tin được kiểm soát</strong><span>Quyền truy cập được giới hạn theo tài khoản và nhiệm vụ.</span></div>
                    </div>
                </div>

                <div class="dscc-login-info-note"><i class="bi bi-quote"></i><span>Lấy người bệnh làm trung tâm, giữ gia đình luôn được kết nối.</span></div>
                <div class="dscc-login-info-decoration" aria-hidden="true"><i class="bi bi-hospital"></i></div>
            </section>
        </div>

        <div class="col-12 col-sm-10 col-md-8 col-lg-6 col-xl-5">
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
                                       value="${fn:escapeXml(param.email)}"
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
