<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Chia sẻ Tin tức" /></jsp:include>
<div class="d-flex dscc-layout"><jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="staff-news" /></jsp:include>
<main class="flex-grow-1 p-3 p-lg-4 dscc-main staff-news-workspace">
    <div class="d-flex flex-wrap align-items-end justify-content-between gap-3 mb-4"><div><span class="news-workspace-kicker">CHIA SẺ TỪ ĐỘI NGŨ</span><h1 class="h3 fw-bold mt-2 mb-1">Bài viết Tin tức</h1><p class="text-muted mb-0">Chia sẻ kiến thức hoặc câu chuyện chăm sóc. Bài viết sẽ được Manager duyệt trước khi công khai.</p></div><a href="${pageContext.request.contextPath}/news" class="btn btn-outline-success"><i class="bi bi-box-arrow-up-right me-1"></i>Xem trang Tin tức</a></div>
    <c:if test="${success}"><div class="alert alert-success"><i class="bi bi-check-circle me-2"></i>Bài viết đã gửi và đang chờ Manager duyệt.</div></c:if>
    <c:if test="${not empty loadError}"><div class="alert alert-warning"><c:out value="${loadError}" /></div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger"><c:choose><c:when test="${error == 'fields'}">Hãy kiểm tra tiêu đề, tóm tắt và nội dung bài viết.</c:when><c:when test="${error == 'image'}">Ảnh không hợp lệ hoặc không thể lưu. Chọn JPG, PNG hoặc WEBP tối đa 5 MB.</c:when><c:otherwise>Chưa gửi được bài viết. Vui lòng thử lại sau.</c:otherwise></c:choose></div></c:if>
    <div class="row g-4">
        <div class="col-xl-7"><section class="staff-news-panel"><h2 class="h5 fw-bold mb-3">Tạo bài viết mới</h2>
            <form action="${pageContext.request.contextPath}/staff/news" method="post" enctype="multipart/form-data" class="row g-3">
                <input type="hidden" name="csrfToken" value="${sessionScope.staffNewsToken}">
                <div class="col-12"><label class="form-label" for="newsTitle">Tiêu đề *</label><input class="form-control" id="newsTitle" name="title" maxlength="180" required></div>
                <div class="col-12"><label class="form-label" for="newsSummary">Tóm tắt *</label><textarea class="form-control" id="newsSummary" name="summary" rows="2" maxlength="500" required placeholder="Một vài câu giới thiệu nội dung bài viết"></textarea></div>
                <div class="col-12"><label class="form-label" for="newsContent">Nội dung *</label><textarea class="form-control" id="newsContent" name="content" rows="8" maxlength="12000" required placeholder="Chia sẻ câu chuyện hoặc kiến thức chăm sóc..."></textarea></div>
                <div class="col-12"><label class="form-label" for="newsImage">Ảnh bài viết *</label><input class="form-control" id="newsImage" name="coverImage" type="file" accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp" required><div class="form-text">JPG, PNG hoặc WEBP, tối đa 5 MB. Ảnh chỉ hiển thị công khai sau khi bài được duyệt.</div></div>
                <div class="col-12 d-flex justify-content-end"><button type="submit" class="btn btn-success px-4"><i class="bi bi-send me-2"></i>Gửi Manager duyệt</button></div>
            </form>
        </section></div>
        <div class="col-xl-5"><section class="staff-news-panel"><div class="d-flex justify-content-between align-items-center mb-3"><h2 class="h5 fw-bold mb-0">Bài của tôi</h2><span class="badge text-bg-light">${fn:length(myPosts)}</span></div>
            <c:choose><c:when test="${not empty myPosts}"><div class="staff-news-list"><c:forEach var="post" items="${myPosts}"><article class="staff-news-item"><img src="${pageContext.request.contextPath}/news/image?id=${post.id}" alt="Ảnh bài viết"><div class="flex-grow-1"><strong><c:out value="${post.title}" /></strong><span class="d-block small text-muted"><fmt:formatDate value="${post.createdAt}" pattern="dd/MM/yyyy HH:mm" /></span><c:choose><c:when test="${post.status == 'PUBLISHED'}"><span class="badge rounded-pill text-bg-success mt-2">Đã đăng</span></c:when><c:when test="${post.status == 'REJECTED'}"><span class="badge rounded-pill text-bg-danger mt-2">Cần chỉnh sửa</span><c:if test="${not empty post.reviewNote}"><small class="d-block text-muted mt-1"><c:out value="${post.reviewNote}" /></small></c:if></c:when><c:otherwise><span class="badge rounded-pill text-bg-warning mt-2">Chờ duyệt</span></c:otherwise></c:choose></div></article></c:forEach></div></c:when><c:otherwise><div class="staff-news-empty"><i class="bi bi-journal-plus"></i><p class="mb-0">Bạn chưa gửi bài viết nào.</p></div></c:otherwise></c:choose>
        </section></div>
    </div>
</main></div>
<jsp:include page="/views/common/footer.jsp" />
