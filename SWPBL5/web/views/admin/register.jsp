<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<%-- Nhúng Header chung (Ẩn Topbar cho màn hình xác thực) --%>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Đăng ký tài khoản" />
    <jsp:param name="bodyClass" value="dscc-auth-body dscc-login-body" />
</jsp:include>

<div class="container">
    <div class="row align-items-center justify-content-center g-4 py-4">
        <div class="col-11 col-md-8 col-lg-5">
            <aside class="dscc-auth-contact h-100">
                <div class="auth-contact-orb"><i class="bi bi-people-fill"></i></div>
                <span class="auth-contact-eyebrow">KẾT NỐI CÙNG DSCC</span>
                <h2 class="fw-bold mt-2">Đồng hành cùng<br>người thân yêu.</h2>
                <p class="text-white-50">Tạo tài khoản Family để theo dõi và kết nối với trung tâm chăm sóc.</p>
                <div class="auth-contact-info">
                    <div><span class="auth-contact-icon"><i class="bi bi-chat-dots-fill"></i></span><span><small>Zalo / Điện thoại</small><strong>0972 757 184</strong></span></div>
                    <div><span class="auth-contact-icon"><i class="bi bi-envelope-fill"></i></span><span><small>Email Admin</small><strong>duongbdh2004vk@gmail.com</strong></span></div>
                </div>
                <div class="auth-contact-note"><i class="bi bi-info-circle me-2"></i>Tài khoản Family được Admin duyệt trước khi sử dụng.</div>
            </aside>
        </div>
        <div class="col-11 col-md-8 col-lg-7">
            <div class="dscc-auth-card">
                <div class="dscc-auth-banner">
                    <div class="dscc-auth-logo">
                        <i class="bi bi-person-plus-fill"></i>
                    </div>
                    <h4 class="fw-bold mb-1">ĐĂNG KÝ TÀI KHOẢN</h4>
                    <p class="mb-0 small opacity-75">DSCC Care Center &mdash; Chờ Admin phê duyệt trước khi sử dụng</p>
                </div>

                <div class="p-4">
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center small py-2" role="alert">
                            <i class="bi bi-exclamation-triangle-fill me-2"></i>
                            <div><c:out value="${error}" /></div>
                        </div>
                    </c:if>

                    <form id="registerForm" action="${pageContext.request.contextPath}/register" method="post" novalidate>
                        <div class="row g-3">
                            <div class="col-12">
                                <label for="regFullName" class="form-label fw-medium">Họ và tên hiển thị <span class="text-danger">*</span></label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-person-vcard text-primary"></i></span>
                                    <input type="text" id="regFullName" name="fullName" maxlength="100" class="form-control ${not empty fieldErrors.fullName ? 'is-invalid' : ''}"
                                           value="${fn:escapeXml(param.fullName)}"
                                           placeholder="Nhập họ và tên" autocomplete="name" required>
                                </div>
                                <div class="field-error text-danger small mt-1" id="regFullNameError"><c:out value="${fieldErrors.fullName}" /></div>
                            </div>

                            <div class="col-md-6">
                                <label for="regEmail" class="form-label fw-medium">Email đăng nhập (Gmail) <span class="text-danger">*</span></label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-envelope text-primary"></i></span>
                                    <input type="email" id="regEmail" name="email" maxlength="50" class="form-control ${not empty fieldErrors.email ? 'is-invalid' : ''}"
                                           value="${fn:escapeXml(param.email)}"
                                           placeholder="name@gmail.com" autocomplete="email" required>
                                </div>
                                <div class="field-error text-danger small mt-1" id="regEmailError"><c:out value="${fieldErrors.email}" /></div>
                                <div class="form-text">Dùng email này để đăng nhập và nhận mã đặt lại mật khẩu.</div>
                            </div>
                            <div class="col-md-6">
                                <label for="regPhone" class="form-label fw-medium">Số điện thoại</label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-telephone text-primary"></i></span>
                                    <input type="text" id="regPhone" name="phone" maxlength="20" class="form-control ${not empty fieldErrors.phone ? 'is-invalid' : ''}"
                                           value="${fn:escapeXml(param.phone)}"
                                           placeholder="09xx xxx xxx" autocomplete="tel">
                                </div>
                                <div class="field-error text-danger small mt-1" id="regPhoneError"><c:out value="${fieldErrors.phone}" /></div>
                            </div>

                            <div class="col-md-6">
                                <label for="regPassword" class="form-label fw-medium">Mật khẩu <span class="text-danger">*</span></label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-lock text-primary"></i></span>
                                    <input type="password" id="regPassword" name="password" class="form-control ${not empty fieldErrors.password ? 'is-invalid' : ''}"
                                           placeholder="Tối thiểu 8 ký tự" autocomplete="new-password" minlength="8" required>
                                </div>
                                <div class="field-error text-danger small mt-1" id="regPasswordError"><c:out value="${fieldErrors.password}" /></div>
                            </div>
                            <div class="col-md-6">
                                <label for="regConfirmPassword" class="form-label fw-medium">Xác nhận mật khẩu <span class="text-danger">*</span></label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-shield-check text-primary"></i></span>
                                    <input type="password" id="regConfirmPassword" name="confirmPassword" class="form-control ${not empty fieldErrors.confirmPassword ? 'is-invalid' : ''}"
                                           placeholder="Nhập lại mật khẩu" autocomplete="new-password" required>
                                </div>
                                <div class="field-error text-danger small mt-1" id="regConfirmPasswordError"><c:out value="${fieldErrors.confirmPassword}" /></div>
                            </div>

                            <div class="col-12">
                                <div class="alert alert-success d-flex gap-2 align-items-start mb-0">
                                    <i class="bi bi-people-fill text-success mt-1"></i>
                                    <div><strong>Đăng ký dành cho người nhà bệnh nhân</strong><div class="small">Tài khoản sẽ có vai trò Family và chờ Admin phê duyệt.</div></div>
                                </div>
                            </div>
                        </div>

                        <button type="submit" class="btn btn-bm-teal w-100 py-2 mt-4">
                            <i class="bi bi-send-check me-1"></i>Gửi đăng ký (Chờ duyệt)
                        </button>
                    </form>

                    <div class="text-center mt-3 small">
                        <span class="text-muted">Bạn là nhân viên y tế hoặc chăm sóc?</span>
                        <a href="${pageContext.request.contextPath}/staff-application" class="fw-semibold text-decoration-none ms-1">Gửi hồ sơ ứng tuyển riêng</a>
                    </div>

                    <div class="text-center mt-4 pt-3 border-top small">
                        <a href="${pageContext.request.contextPath}/login" class="fw-semibold text-decoration-none">
                            <i class="bi bi-arrow-left me-1"></i>Quay lại trang Đăng nhập
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<%-- Nhúng Footer & Bootstrap JS Bundle chung --%>
<jsp:include page="/views/common/footer.jsp" />
