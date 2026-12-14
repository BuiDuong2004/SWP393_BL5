<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- Nhúng Header chung (Ẩn Topbar cho màn hình xác thực) --%>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Đăng ký tài khoản" />
    <jsp:param name="bodyClass" value="dscc-auth-body dscc-login-body" />
</jsp:include>

<div class="container">
    <div class="row justify-content-center">
        <div class="col-11 col-md-8 col-lg-6">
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

                    <form id="registerForm" action="${pageContext.request.contextPath}/register" method="post">
                        <div class="row g-3">
                            <div class="col-12">
                                <label for="regFullName" class="form-label fw-medium">Họ và tên hiển thị <span class="text-danger">*</span></label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-person-vcard text-primary"></i></span>
                                    <input type="text" id="regFullName" name="fullName" class="form-control"
                                           value="<c:out value='${param.fullName}' />"
                                           placeholder="Nhập họ và tên" autocomplete="name" required>
                                </div>
                            </div>

                            <div class="col-md-6">
                                <label for="regEmail" class="form-label fw-medium">Email đăng nhập (Gmail) <span class="text-danger">*</span></label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-envelope text-primary"></i></span>
                                    <input type="email" id="regEmail" name="email" class="form-control"
                                           value="<c:out value='${param.email}' />"
                                           placeholder="name@gmail.com" autocomplete="email" required>
                                </div>
                                <div class="form-text">Dùng email này để đăng nhập và nhận mã đặt lại mật khẩu.</div>
                            </div>
                            <div class="col-md-6">
                                <label for="regPhone" class="form-label fw-medium">Số điện thoại</label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-telephone text-primary"></i></span>
                                    <input type="text" id="regPhone" name="phone" class="form-control"
                                           value="<c:out value='${param.phone}' />"
                                           placeholder="09xx xxx xxx" autocomplete="tel">
                                </div>
                            </div>

                            <div class="col-md-6">
                                <label for="regPassword" class="form-label fw-medium">Mật khẩu <span class="text-danger">*</span></label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-lock text-primary"></i></span>
                                    <input type="password" id="regPassword" name="password" class="form-control"
                                           placeholder="Tối thiểu 8 ký tự" autocomplete="new-password" minlength="8" required>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <label for="regConfirmPassword" class="form-label fw-medium">Xác nhận mật khẩu <span class="text-danger">*</span></label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light"><i class="bi bi-shield-check text-primary"></i></span>
                                    <input type="password" id="regConfirmPassword" name="confirmPassword" class="form-control"
                                           placeholder="Nhập lại mật khẩu" autocomplete="new-password" required>
                                </div>
                            </div>

                            <div class="col-12">
                                <label for="regRoleId" class="form-label fw-medium">Vai trò đăng ký (RBAC)</label>
                                <select id="regRoleId" name="roleId" class="form-select">
                                    <option value="6" ${empty param.roleId or param.roleId == '6' ? 'selected' : ''}>Family (Người nhà bệnh nhân)</option>
                                    <option value="5" ${param.roleId == '5' ? 'selected' : ''}>Caregiver (Chăm sóc sinh hoạt)</option>
                                    <option value="4" ${param.roleId == '4' ? 'selected' : ''}>Nurse (Điều dưỡng / Y tá)</option>
                                    <option value="3" ${param.roleId == '3' ? 'selected' : ''}>Doctor (Bác sĩ)</option>
                                </select>
                                <div class="form-text">Tài khoản đăng ký mới có trạng thái Chờ duyệt cho đến khi Admin kích hoạt.</div>
                            </div>
                        </div>

                        <button type="submit" class="btn btn-bm-teal w-100 py-2 mt-4">
                            <i class="bi bi-send-check me-1"></i>Gửi đăng ký (Chờ duyệt)
                        </button>
                    </form>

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

<script>
    (function () {
        const password = document.getElementById('regPassword');
        const confirmation = document.getElementById('regConfirmPassword');
        function validateConfirmation() {
            confirmation.setCustomValidity(confirmation.value && confirmation.value !== password.value
                    ? 'Mật khẩu xác nhận chưa khớp.' : '');
        }
        password.addEventListener('input', validateConfirmation);
        confirmation.addEventListener('input', validateConfirmation);
    })();
</script>

<%-- Nhúng Footer & Bootstrap JS Bundle chung --%>
<jsp:include page="/views/common/footer.jsp" />
