<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Tạo tài khoản nhân sự" /></jsp:include>
<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="admin-users" /></jsp:include>
    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <div>
                <h1 class="h4 fw-bold text-primary mb-1">THÊM TÀI KHOẢN NHÂN SỰ</h1>
                <p class="text-muted mb-0">Hệ thống tự sinh mật khẩu và hiển thị để Admin chuyển cho nhân viên.</p>
            </div>
            <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline-secondary"><i class="bi bi-arrow-left me-1"></i>Quay lại</a>
        </div>
        <div class="card-medical mx-auto" style="max-width:900px">
            <div class="card-medical-header"><span><i class="bi bi-person-vcard me-2"></i>THÔNG TIN TÀI KHOẢN VÀ HỒ SƠ</span></div>
            <div class="p-4">
                <c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}" /></div></c:if>
                <form action="${staffCreateAction}" method="post" enctype="multipart/form-data">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <div class="row g-3">
                        <div class="col-md-6"><label class="form-label" for="staffName">Họ và tên *</label><input class="form-control" id="staffName" name="fullName" maxlength="100" required value="${fn:escapeXml(param.fullName)}"></div>
                        <div class="col-md-6"><label class="form-label" for="staffEmail">Email đăng nhập *</label><input class="form-control" id="staffEmail" type="email" name="email" maxlength="100" required value="${fn:escapeXml(param.email)}"></div>
                        <div class="col-md-6"><label class="form-label" for="staffPhone">Số điện thoại</label><input class="form-control" id="staffPhone" name="phone" maxlength="20" value="${fn:escapeXml(param.phone)}"></div>
                        <div class="col-md-6"><label class="form-label" for="staffRole">Vai trò *</label>
                            <select class="form-select" id="staffRole" name="roleId" required><option value="">Chọn vai trò</option>
                                <option value="2" ${param.roleId == '2' ? 'selected' : ''}>Manager</option>
                                <option value="3" ${param.roleId == '3' ? 'selected' : ''}>Bác sĩ (Doctor)</option>
                                <option value="4" ${param.roleId == '4' ? 'selected' : ''}>Điều dưỡng / Y tá (Nurse)</option>
                                <option value="5" ${param.roleId == '5' ? 'selected' : ''}>Nhân viên chăm sóc (Caregiver)</option>
                            </select>
                        </div>
                        <div class="col-md-6"><label class="form-label" for="staffAvatar">Ảnh đại diện (JPG/PNG/WEBP, tối đa 3 MB) *</label><input class="form-control" id="staffAvatar" type="file" name="avatar" accept="image/jpeg,image/png,image/webp" required></div>
                        <div class="col-md-6"><label class="form-label" for="staffCertificates">Chứng chỉ / bằng cấp (PDF/JPG/PNG, tối đa 3 tệp, 10 MB/tệp) *</label><input class="form-control" id="staffCertificates" type="file" name="certificates" accept="application/pdf,image/jpeg,image/png" multiple required></div>
                    </div>
                    <div class="alert alert-info mt-4 mb-3"><i class="bi bi-info-circle me-2"></i>Sau khi tạo, email và mật khẩu ngẫu nhiên chỉ hiện một lần. Nhân viên có thể dùng ngay hoặc tự đổi mật khẩu trong trang hồ sơ.</div>
                    <button type="submit" class="btn btn-bm-primary"><i class="bi bi-person-check me-1"></i>Tạo tài khoản và hồ sơ</button>
                </form>
            </div>
        </div>
    </main>
</div>

<c:if test="${not empty generatedPassword}">
    <div class="modal fade" id="staffCredentialsModal" tabindex="-1" aria-labelledby="staffCredentialsTitle" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <div class="modal-header bg-success text-white">
                    <div><h2 class="modal-title h5 fw-bold" id="staffCredentialsTitle">Tài khoản nhân viên đã được tạo</h2><div class="small opacity-75">Hãy chuyển thông tin này cho nhân viên qua kênh riêng</div></div>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3"><label class="form-label fw-semibold" for="generatedEmail">Email đăng nhập</label><input class="form-control" id="generatedEmail" readonly value="${fn:escapeXml(generatedEmail)}"></div>
                    <div class="mb-3"><label class="form-label fw-semibold" for="generatedPassword">Mật khẩu khởi tạo</label><div class="input-group"><input class="form-control font-monospace" id="generatedPassword" readonly value="${fn:escapeXml(generatedPassword)}"><button class="btn btn-outline-success" id="copyStaffCredentials" type="button"><i class="bi bi-clipboard me-1"></i>Sao chép</button></div></div>
                    <div class="alert alert-info mb-0"><i class="bi bi-info-circle me-2"></i>Nhân viên có thể dùng mật khẩu này để đăng nhập ngay hoặc tự đổi mật khẩu trong trang hồ sơ.</div>
                    <textarea id="staffCredentialPayload" class="visually-hidden" aria-hidden="true">Email: ${fn:escapeXml(generatedEmail)}&#10;Mật khẩu: ${fn:escapeXml(generatedPassword)}</textarea>
                    <div id="copyStaffCredentialsStatus" class="small text-success mt-2" aria-live="polite"></div>
                </div>
                <div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Đóng</button></div>
            </div>
        </div>
    </div>
</c:if>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        var credentialsModal = document.getElementById('staffCredentialsModal');
        if (credentialsModal && window.bootstrap) new bootstrap.Modal(credentialsModal).show();
        var copyButton = document.getElementById('copyStaffCredentials');
        if (copyButton) copyButton.addEventListener('click', function () {
            var payload = document.getElementById('staffCredentialPayload');
            var status = document.getElementById('copyStaffCredentialsStatus');
            var copyFallback = function () { payload.classList.remove('visually-hidden'); payload.select(); document.execCommand('copy'); payload.classList.add('visually-hidden'); };
            if (navigator.clipboard && window.isSecureContext) navigator.clipboard.writeText(payload.value).catch(copyFallback);
            else copyFallback();
            status.textContent = 'Đã sao chép email và mật khẩu.';
        });
    });
</script>
<jsp:include page="/views/common/footer.jsp" />
