<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Tạo bài viết" /></jsp:include>
<div class="d-flex dscc-layout"><jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="staff-news" /></jsp:include>
<main class="flex-grow-1 p-3 p-lg-4 dscc-main staff-news-workspace">
    <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div><nav aria-label="breadcrumb"><ol class="breadcrumb mb-2 small"><li class="breadcrumb-item"><a class="text-decoration-none" href="${pageContext.request.contextPath}/staff/news">Trang chủ</a></li><li class="breadcrumb-item"><a class="text-decoration-none" href="${pageContext.request.contextPath}/staff/news">Bài viết của tôi</a></li><li class="breadcrumb-item active" aria-current="page">Tạo bài viết</li></ol></nav><h1 class="h3 fw-bold mb-1">Tạo bài viết mới</h1><p class="text-muted mb-0">Gửi nội dung để Manager xem xét trước khi đăng công khai.</p></div>
        <a href="${pageContext.request.contextPath}/staff/news" class="btn btn-outline-secondary"><i class="bi bi-arrow-left me-1"></i>Quay lại danh sách</a>
    </div>
    <c:if test="${not empty errorMessage}"><div class="alert alert-danger"><i class="bi bi-exclamation-triangle me-2"></i><c:out value="${errorMessage}" /> Dữ liệu đã nhập vẫn được giữ lại. Nếu lỗi liên quan đến ảnh, hãy chọn lại tệp.</div></c:if>
    <section class="card-medical staff-news-create-card">
        <div class="card-medical-header"><span><i class="bi bi-pencil-square me-2"></i>THÔNG TIN BÀI VIẾT</span><span class="badge bg-light text-success">Chờ Manager duyệt</span></div>
        <form action="${pageContext.request.contextPath}/staff/news" method="post" enctype="multipart/form-data" class="p-3 p-lg-4 row g-3">
            <input type="hidden" name="csrfToken" value="${sessionScope.staffNewsToken}"><input type="hidden" name="action" value="create">
            <div class="col-12"><label class="form-label" for="newsTitle">Tiêu đề * <span class="small text-muted">(tối đa 180 ký tự)</span></label><input class="form-control" id="newsTitle" name="title" value="<c:out value='${titleValue}' />" required placeholder="Đặt tiêu đề dễ hiểu"></div>
            <div class="col-12"><label class="form-label" for="newsSummary">Tóm tắt * <span class="small text-muted">(tối đa 500 ký tự)</span></label><textarea class="form-control" id="newsSummary" name="summary" rows="3" required placeholder="Giới thiệu ngắn gọn nội dung"><c:out value="${summaryValue}" /></textarea></div>
            <div class="col-12"><label class="form-label" for="newsContent">Nội dung * <span class="small text-muted">(tối đa 12.000 ký tự)</span></label><textarea class="form-control" id="newsContent" name="content" rows="10" required placeholder="Chia sẻ câu chuyện hoặc kiến thức chăm sóc..."><c:out value="${contentValue}" /></textarea></div>
            <div class="col-12"><label class="form-label" for="newsImage">Ảnh bìa bài viết *</label><input class="form-control" id="newsImage" name="coverImage" type="file" accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp" required><div class="form-text">JPG, PNG hoặc WEBP, tối đa 5 MB. Java kiểm tra định dạng và chữ ký ảnh.</div></div>
            <div class="col-12 d-flex justify-content-end gap-2"><a href="${pageContext.request.contextPath}/staff/news" class="btn btn-outline-secondary">Hủy</a><button type="submit" class="btn btn-bm-primary px-4"><i class="bi bi-send me-2"></i>Gửi Manager duyệt</button></div>
        </form>
    </section>
</main></div>
<jsp:include page="/views/common/footer.jsp" />
