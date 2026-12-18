<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Ứng tuyển nhân sự chuyên môn" /></jsp:include>

<main class="container py-5" style="max-width: 850px">
    <div class="card-medical p-4 p-lg-5">
        <span class="badge bg-success-subtle text-success mb-3"><i class="bi bi-person-badge me-1"></i>HỒ SƠ ỨNG TUYỂN RIÊNG</span>
        <h1 class="h3 fw-bold text-primary">Ứng tuyển vị trí chuyên môn</h1>
        <p class="text-muted mb-4">Gửi thông tin và giấy tờ để Admin kiểm tra. Tài khoản chỉ được sử dụng sau khi hồ sơ được duyệt.</p>
        <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}" /></div></c:if>
        <c:if test="${submitted}"><div class="alert alert-success" role="status"><i class="bi bi-check-circle-fill me-2"></i>Đã gửi hồ sơ. Tài khoản đang chờ Admin kiểm tra thông tin và chứng chỉ.</div></c:if>
        <div class="row g-3 mb-4">
            <div class="col-md-4"><div class="stat-card h-100"><i class="bi bi-heart-pulse text-success fs-4"></i><span>Bác sĩ</span></div></div>
            <div class="col-md-4"><div class="stat-card h-100"><i class="bi bi-capsule text-success fs-4"></i><span>Điều dưỡng / Y tá</span></div></div>
            <div class="col-md-4"><div class="stat-card h-100"><i class="bi bi-person-hearts text-success fs-4"></i><span>Chăm sóc</span></div></div>
        </div>
        <button class="btn btn-bm-primary" type="button" data-bs-toggle="modal" data-bs-target="#staffApplicationModal">
            <i class="bi bi-file-earmark-person me-2"></i>Mở hồ sơ ứng tuyển
        </button>
        <a class="btn btn-outline-secondary ms-2" href="${pageContext.request.contextPath}/register">Đăng ký người nhà bệnh nhân</a>
    </div>
</main>

<div class="modal fade" id="staffApplicationModal" tabindex="-1" aria-labelledby="staffApplicationTitle" aria-hidden="true">
    <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
        <div class="modal-content">
            <div class="modal-header bg-success text-white">
                <div><h2 class="modal-title h5 fw-bold" id="staffApplicationTitle">Hồ sơ ứng tuyển chuyên môn</h2><div class="small opacity-75">Các giấy tờ chỉ Admin mới xem được</div></div>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
            </div>
            <c:choose>
                <c:when test="${submitted}">
                    <div class="modal-body text-center py-5">
                        <i class="bi bi-check-circle-fill text-success display-4"></i>
                        <h3 class="h5 fw-bold mt-3">Đã gửi hồ sơ ứng tuyển</h3>
                        <p class="text-muted mb-0">Tài khoản đang chờ Admin kiểm tra thông tin và chứng chỉ.</p>
                    </div>
                    <div class="modal-footer"><a class="btn btn-bm-primary" href="${pageContext.request.contextPath}/">Về trang chủ</a></div>
                </c:when>
                <c:otherwise>
                    <form action="${pageContext.request.contextPath}/staff-application" method="post" enctype="multipart/form-data">
                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                        <div class="modal-body">
                            <div class="row g-3">
                                <div class="col-md-6"><label class="form-label" for="appName">Họ và tên *</label><input class="form-control" id="appName" name="fullName" maxlength="100" required value="${fn:escapeXml(param.fullName)}"></div>
                                <div class="col-md-6"><label class="form-label" for="appEmail">Email đăng nhập *</label><input class="form-control" id="appEmail" name="email" type="email" maxlength="100" required value="${fn:escapeXml(param.email)}"></div>
                                <div class="col-md-6"><label class="form-label" for="appPhone">Số điện thoại</label><input class="form-control" id="appPhone" name="phone" maxlength="20" value="${fn:escapeXml(param.phone)}"></div>
                                <div class="col-md-6"><label class="form-label" for="appRole">Vị trí ứng tuyển *</label><select class="form-select" id="appRole" name="roleId" required><option value="">Chọn vị trí</option><option value="3">Bác sĩ</option><option value="4">Điều dưỡng / Y tá</option><option value="5">Nhân viên chăm sóc</option></select></div>
                                <div class="col-md-6"><label class="form-label" for="appPassword">Mật khẩu *</label><input class="form-control" type="password" id="appPassword" name="password" minlength="8" autocomplete="new-password" required></div>
                                <div class="col-md-6"><label class="form-label" for="appConfirm">Xác nhận mật khẩu *</label><input class="form-control" type="password" id="appConfirm" name="confirmPassword" minlength="8" autocomplete="new-password" required></div>
                                <div class="col-md-6"><label class="form-label" for="appAvatar">Ảnh đại diện (JPG/PNG/WEBP, tối đa 3 MB) *</label><input class="form-control" type="file" id="appAvatar" name="avatar" accept="image/jpeg,image/png,image/webp" required></div>
                                <div class="col-md-6"><label class="form-label" for="appCertificates">Bằng cấp / chứng chỉ (PDF/JPG/PNG, tối đa 3 tệp, 10 MB/tệp) *</label><input class="form-control" type="file" id="appCertificates" name="certificates" accept="application/pdf,image/jpeg,image/png" multiple required></div>
                            </div>
                            <p class="form-text mt-3 mb-0">Hồ sơ sẽ ở trạng thái chờ duyệt. Admin xem giấy tờ trong khu vực quản trị trước khi mở tài khoản.</p>
                        </div>
                        <div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Đóng</button><button type="submit" class="btn btn-bm-primary"><i class="bi bi-send me-1"></i>Gửi hồ sơ</button></div>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>
<script>
    document.addEventListener('DOMContentLoaded', function () {
        var password = document.getElementById('appPassword');
        var confirmation = document.getElementById('appConfirm');
        if (password && confirmation) {
            var validate = function () { confirmation.setCustomValidity(confirmation.value && confirmation.value !== password.value ? 'Mật khẩu xác nhận chưa khớp.' : ''); };
            password.addEventListener('input', validate); confirmation.addEventListener('input', validate);
        }
    });
</script>
<jsp:include page="/views/common/footer.jsp" />
