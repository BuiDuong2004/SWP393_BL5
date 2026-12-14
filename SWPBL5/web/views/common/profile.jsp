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
                <div class="d-flex align-items-center gap-3 mb-4">
                    <c:set var="profileAvatar" value="" />
                    <c:forEach var="doc" items="${profileDocuments}"><c:if test="${doc.documentType == 'AVATAR'}"><c:set var="profileAvatar" value="${doc.documentId}" /></c:if></c:forEach>
                    <c:choose>
                        <c:when test="${not empty profileAvatar}"><img class="admin-user-avatar" style="width:76px;height:76px" src="${pageContext.request.contextPath}/admin/user-document?id=${profileAvatar}" alt="Ảnh đại diện"></c:when>
                        <c:otherwise><span class="rounded-circle bg-success-subtle text-success d-inline-flex align-items-center justify-content-center" style="width:76px;height:76px"><i class="bi bi-person fs-2"></i></span></c:otherwise>
                    </c:choose>
                    <div><div class="fw-bold"><c:out value="${sessionScope.currentUser.fullName}" /></div><div class="text-muted small"><c:out value="${sessionScope.currentUser.roleName}" /></div></div>
                </div>
                <c:if test="${sessionScope.currentUser.roleId >= 2 and sessionScope.currentUser.roleId <= 5}">
                    <section class="mb-4" aria-labelledby="profileDocsTitle">
                        <h2 class="h6 fw-bold" id="profileDocsTitle">Ảnh và chứng chỉ</h2>
                        <div class="d-flex flex-wrap gap-2">
                            <c:forEach var="doc" items="${profileDocuments}">
                                <c:if test="${doc.documentType == 'CERTIFICATE'}">
                                    <a class="btn btn-sm btn-outline-success" href="${pageContext.request.contextPath}/admin/user-document?id=${doc.documentId}"><i class="bi bi-patch-check me-1"></i><c:out value="${doc.originalFilename}" /></a>
                                </c:if>
                            </c:forEach>
                            <c:if test="${empty profileDocuments}"><span class="small text-muted">Chưa có chứng chỉ được lưu.</span></c:if>
                        </div>
                    </section>
                </c:if>
                <form method="post" action="${pageContext.request.contextPath}/profile" enctype="multipart/form-data" class="border-top pt-4 mb-4">
                        <input type="hidden" name="csrfToken" value="${csrfToken}"><input type="hidden" name="action" value="profile">
                        <div class="mb-3"><label class="form-label" for="fullName">Họ và tên</label><input class="form-control" id="fullName" name="fullName" maxlength="100" required value="${fn:escapeXml(sessionScope.currentUser.fullName)}"></div>
                        <div class="mb-3"><label class="form-label" for="email">Email đăng nhập</label><input class="form-control" id="email" readonly value="${fn:escapeXml(sessionScope.currentUser.email)}"><div class="form-text">Email là định danh đăng nhập; cần xác minh email nếu muốn thay đổi.</div></div>
                        <div class="mb-4"><label class="form-label" for="phone">Số điện thoại</label><input class="form-control" id="phone" name="phone" maxlength="20" value="${fn:escapeXml(sessionScope.currentUser.phone)}"></div>
                        <div class="mb-4"><label class="form-label" for="avatarUpload">Ảnh đại diện</label><input class="form-control" id="avatarUpload" name="avatar" type="file" accept="image/jpeg,image/png,image/webp"><div class="form-text">JPG, PNG hoặc WEBP; tối đa 3 MB. Để giữ ảnh hiện tại, không chọn tệp mới.</div></div>
                        <button class="btn btn-bm-primary" type="submit"><i class="bi bi-save me-1"></i>Lưu thông tin và ảnh</button>
                </form>
                <div class="border-top pt-4">
                    <div class="d-flex justify-content-between align-items-center gap-3">
                        <div><h2 class="h6 fw-bold mb-1">Mật khẩu</h2><p class="small text-muted mb-0">Bạn có thể đổi mật khẩu bất cứ lúc nào.</p></div>
                        <button class="btn btn-outline-success" type="button" data-bs-toggle="modal" data-bs-target="#changePasswordModal"><i class="bi bi-key me-1"></i>Đổi mật khẩu</button>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>
<div class="modal fade" id="changePasswordModal" tabindex="-1" aria-labelledby="changePasswordTitle" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <form method="post" action="${pageContext.request.contextPath}/profile">
                <div class="modal-header bg-success text-white">
                    <h2 class="modal-title h5 fw-bold" id="changePasswordTitle">Đổi mật khẩu</h2>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="csrfToken" value="${csrfToken}"><input type="hidden" name="action" value="password">
                    <c:if test="${showPasswordModal and not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}" /></div></c:if>
                    <div class="mb-3"><label class="form-label" for="currentPassword">Mật khẩu hiện tại</label><input class="form-control" id="currentPassword" name="currentPassword" type="password" autocomplete="current-password" required></div>
                    <div class="mb-3"><label class="form-label" for="newPassword">Mật khẩu mới</label><input class="form-control" id="newPassword" name="newPassword" type="password" minlength="8" autocomplete="new-password" required><div class="form-text">Tối thiểu 8 ký tự.</div></div>
                    <div><label class="form-label" for="confirmPassword">Xác nhận mật khẩu mới</label><input class="form-control" id="confirmPassword" name="confirmPassword" type="password" minlength="8" autocomplete="new-password" required></div>
                </div>
                <div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Hủy</button><button class="btn btn-bm-primary" type="submit"><i class="bi bi-check2 me-1"></i>Cập nhật mật khẩu</button></div>
            </form>
        </div>
    </div>
</div>
<c:if test="${showPasswordModal}"><script>document.addEventListener('DOMContentLoaded', function () { var modal = document.getElementById('changePasswordModal'); if (modal && window.bootstrap) new bootstrap.Modal(modal).show(); });</script></c:if>
<script>
    document.addEventListener('DOMContentLoaded', function () {
        var password = document.getElementById('newPassword');
        var confirmation = document.getElementById('confirmPassword');
        if (password && confirmation) {
            var validate = function () { confirmation.setCustomValidity(confirmation.value && confirmation.value !== password.value ? 'Mật khẩu xác nhận chưa khớp.' : ''); };
            password.addEventListener('input', validate); confirmation.addEventListener('input', validate);
        }
    });
</script>
<jsp:include page="/views/common/footer.jsp" />
