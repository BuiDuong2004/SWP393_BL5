<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Đăng tin" /></jsp:include>
<div class="d-flex dscc-layout"><jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="staff-news" /></jsp:include>
<main class="flex-grow-1 p-3 p-lg-4 dscc-main staff-news-workspace">
    <div class="d-flex flex-wrap align-items-end justify-content-between gap-3 mb-4"><div><span class="news-workspace-kicker">GÓC CHIA SẺ DSCC</span><h1 class="h3 fw-bold mt-2 mb-1">Đăng tin &amp; theo dõi bài viết</h1><p class="text-muted mb-0">Gửi câu chuyện chăm sóc hoặc kiến thức hữu ích. Manager sẽ duyệt trước khi bài xuất hiện công khai.</p></div><a href="${pageContext.request.contextPath}/news" class="btn btn-outline-success"><i class="bi bi-box-arrow-up-right me-1"></i>Xem trang Tin tức</a></div>
    <c:if test="${success}"><div class="alert alert-success"><i class="bi bi-check-circle me-2"></i>Bài viết đã gửi và đang chờ Manager duyệt.</div></c:if>
    <c:if test="${updated}"><div class="alert alert-success"><i class="bi bi-arrow-repeat me-2"></i>Bài viết đã được cập nhật và gửi lại Manager duyệt.</div></c:if>
    <c:if test="${not empty loadError}"><div class="alert alert-warning"><c:out value="${loadError}" /></div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger"><c:choose><c:when test="${error == 'fields'}">Hãy kiểm tra tiêu đề, tóm tắt và nội dung bài viết.</c:when><c:when test="${error == 'image'}">Ảnh không hợp lệ hoặc không thể lưu. Chọn JPG, PNG hoặc WEBP tối đa 5 MB.</c:when><c:when test="${error == 'stale'}">Bài viết không còn ở trạng thái có thể gửi lại. Tải lại danh sách để xem trạng thái mới.</c:when><c:otherwise>Chưa gửi được bài viết. Vui lòng thử lại sau.</c:otherwise></c:choose></div></c:if>
    <div class="row g-4">
        <div class="col-xl-5"><section class="staff-news-panel"><div class="news-form-heading mb-3"><span><i class="bi bi-pencil-square"></i></span><div><h2 class="h5 fw-bold mb-1">Tạo bài viết mới</h2><p class="small text-muted mb-0">Bài sẽ ở trạng thái Chờ duyệt sau khi gửi.</p></div></div>
            <form action="${pageContext.request.contextPath}/staff/news" method="post" enctype="multipart/form-data" class="row g-3">
                <input type="hidden" name="csrfToken" value="${sessionScope.staffNewsToken}"><input type="hidden" name="action" value="create">
                <div class="col-12"><label class="form-label" for="newsTitle">Tiêu đề *</label><input class="form-control" id="newsTitle" name="title" maxlength="180" required placeholder="Đặt tiêu đề dễ hiểu"></div>
                <div class="col-12"><label class="form-label" for="newsSummary">Tóm tắt *</label><textarea class="form-control" id="newsSummary" name="summary" rows="3" maxlength="500" required placeholder="Giới thiệu ngắn gọn nội dung"></textarea></div>
                <div class="col-12"><label class="form-label" for="newsContent">Nội dung *</label><textarea class="form-control" id="newsContent" name="content" rows="8" maxlength="12000" required placeholder="Chia sẻ câu chuyện hoặc kiến thức chăm sóc..."></textarea></div>
                <div class="col-12"><label class="form-label" for="newsImage">Ảnh bài viết *</label><input class="form-control" id="newsImage" name="coverImage" type="file" accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp" required><div class="form-text">JPG, PNG hoặc WEBP, tối đa 5 MB. Ảnh chỉ công khai sau khi bài được duyệt.</div></div>
                <div class="col-12 d-flex justify-content-end"><button type="submit" class="btn btn-success px-4"><i class="bi bi-send me-2"></i>Gửi Manager duyệt</button></div>
            </form>
        </section></div>
        <div class="col-xl-7"><section class="staff-news-panel"><div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><div><h2 class="h5 fw-bold mb-1">Bài viết của tôi</h2><p class="small text-muted mb-0">Bao gồm bài chờ duyệt, đã đăng và bị từ chối.</p></div><span class="badge rounded-pill text-bg-light">${fn:length(myPosts)} bài</span></div>
            <c:choose><c:when test="${not empty myPosts}"><div class="staff-news-list"><c:forEach var="post" items="${myPosts}">
                <article class="staff-news-item"><img src="${pageContext.request.contextPath}/news/image?id=${post.id}" alt="Ảnh bài viết"><div class="flex-grow-1">
                    <div class="d-flex flex-wrap justify-content-between gap-2"><strong><c:out value="${post.title}" /></strong><span class="small text-muted"><fmt:formatDate value="${post.createdAt}" pattern="dd/MM/yyyy HH:mm" /></span></div>
                    <p class="small text-muted mb-2 mt-1"><c:out value="${post.summary}" /></p>
                    <c:choose><c:when test="${post.status == 'PUBLISHED'}"><span class="badge rounded-pill text-bg-success">Đã duyệt &amp; đăng</span></c:when><c:when test="${post.status == 'REJECTED'}"><span class="badge rounded-pill text-bg-danger">Đã từ chối</span><div class="staff-review-reason"><i class="bi bi-chat-left-text me-1"></i><strong>Lý do:</strong> <c:out value="${post.reviewNote}" /></div><details class="staff-edit-details"><summary><i class="bi bi-pencil me-1"></i>Sửa bài và gửi lại</summary>
                        <form action="${pageContext.request.contextPath}/staff/news" method="post" enctype="multipart/form-data" class="row g-2 mt-2 staff-edit-form"><input type="hidden" name="csrfToken" value="${sessionScope.staffNewsToken}"><input type="hidden" name="action" value="resubmit"><input type="hidden" name="postId" value="${post.id}">
                            <div class="col-12"><label class="form-label small" for="edit-title-${post.id}">Tiêu đề</label><input class="form-control form-control-sm" id="edit-title-${post.id}" name="title" maxlength="180" value="<c:out value='${post.title}' />" required></div>
                            <div class="col-12"><label class="form-label small" for="edit-summary-${post.id}">Tóm tắt</label><textarea class="form-control form-control-sm" id="edit-summary-${post.id}" name="summary" rows="2" maxlength="500" required><c:out value="${post.summary}" /></textarea></div>
                            <div class="col-12"><label class="form-label small" for="edit-content-${post.id}">Nội dung</label><textarea class="form-control form-control-sm" id="edit-content-${post.id}" name="content" rows="5" maxlength="12000" required><c:out value="${post.content}" /></textarea></div>
                            <div class="col-12"><label class="form-label small" for="edit-image-${post.id}">Ảnh mới (không bắt buộc)</label><input class="form-control form-control-sm" id="edit-image-${post.id}" name="coverImage" type="file" accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp"><div class="form-text">Để trống nếu muốn giữ ảnh hiện tại.</div></div>
                            <div class="col-12 text-end"><button class="btn btn-sm btn-success" type="submit"><i class="bi bi-arrow-repeat me-1"></i>Cập nhật &amp; gửi lại</button></div>
                        </form>
                    </details></c:when><c:otherwise><span class="badge rounded-pill text-bg-warning">Chờ duyệt</span></c:otherwise></c:choose>
                </div></article>
            </c:forEach></div></c:when><c:otherwise><div class="staff-news-empty"><i class="bi bi-journal-plus"></i><p class="mb-0">Bạn chưa gửi bài viết nào.</p></div></c:otherwise></c:choose>
        </section></div>
    </div>
</main></div>
<jsp:include page="/views/common/footer.jsp" />
