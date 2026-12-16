<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Quản lý Tin tức" /></jsp:include>
<div class="d-flex dscc-layout"><jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="manager-news" /></jsp:include>
<main class="flex-grow-1 p-3 p-lg-4 dscc-main staff-news-workspace">
    <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div><span class="news-workspace-kicker">BIÊN TẬP NỘI DUNG</span><h1 class="h3 fw-bold mt-2 mb-1">Quản lý Tin tức</h1><p class="text-muted mb-0">Tìm, lọc, xem trạng thái và duyệt các bài viết do đội ngũ gửi.</p></div>
        <a href="${pageContext.request.contextPath}/news" class="btn btn-outline-success"><i class="bi bi-box-arrow-up-right me-1"></i>Xem trang công khai</a>
    </div>
    <c:if test="${success}"><div class="alert alert-success"><i class="bi bi-check-circle me-2"></i>Đã cập nhật trạng thái bài viết.</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-warning"><c:choose><c:when test="${error == 'stale'}">Bài viết đã được xử lý trước đó. Tải lại danh sách để xem trạng thái mới nhất.</c:when><c:when test="${error == 'note'}">Khi từ chối, hãy nhập lý do trong ghi chú (tối đa 500 ký tự).</c:when><c:otherwise>Không xử lý được yêu cầu. Vui lòng thử lại.</c:otherwise></c:choose></div></c:if>
    <c:if test="${not empty loadError}"><div class="alert alert-danger"><c:out value="${loadError}" /></div></c:if>

    <section class="news-manager-stats row g-3 mb-4" aria-label="Tổng quan trạng thái bài viết">
        <div class="col-6 col-xl-3"><a href="${pageContext.request.contextPath}/manager/news?status=ALL" class="news-count-card"><span class="news-count-icon all"><i class="bi bi-collection"></i></span><span><small>Tất cả bài viết</small><strong><c:out value="${totalCount}" /></strong></span></a></div>
        <div class="col-6 col-xl-3"><a href="${pageContext.request.contextPath}/manager/news?status=PENDING" class="news-count-card"><span class="news-count-icon pending"><i class="bi bi-hourglass-split"></i></span><span><small>Chờ duyệt</small><strong><c:out value="${pendingCount}" /></strong></span></a></div>
        <div class="col-6 col-xl-3"><a href="${pageContext.request.contextPath}/manager/news?status=PUBLISHED" class="news-count-card"><span class="news-count-icon published"><i class="bi bi-check2-circle"></i></span><span><small>Đã duyệt &amp; đăng</small><strong><c:out value="${publishedCount}" /></strong></span></a></div>
        <div class="col-6 col-xl-3"><a href="${pageContext.request.contextPath}/manager/news?status=REJECTED" class="news-count-card"><span class="news-count-icon rejected"><i class="bi bi-pencil-square"></i></span><span><small>Từ chối / đã gỡ</small><strong><c:out value="${rejectedCount}" /></strong></span></a></div>
    </section>

    <section class="news-manager-panel mb-4">
        <form action="${pageContext.request.contextPath}/manager/news" method="get" class="row g-2 align-items-end">
            <div class="col-lg-6"><label class="form-label" for="newsKeyword">Tìm theo tiêu đề, nội dung hoặc người đăng</label><div class="input-group"><span class="input-group-text bg-white"><i class="bi bi-search text-success"></i></span><input id="newsKeyword" class="form-control" type="search" name="keyword" value="<c:out value='${keyword}' />" maxlength="100" placeholder="Nhập từ khóa..."></div></div>
            <div class="col-sm-7 col-lg-4"><label class="form-label" for="newsStatus">Trạng thái</label><select class="form-select" id="newsStatus" name="status"><option value="ALL" ${filterStatus == 'ALL' ? 'selected' : ''}>Tất cả trạng thái</option><option value="PENDING" ${filterStatus == 'PENDING' ? 'selected' : ''}>Chờ duyệt</option><option value="PUBLISHED" ${filterStatus == 'PUBLISHED' ? 'selected' : ''}>Đã duyệt &amp; đăng</option><option value="REJECTED" ${filterStatus == 'REJECTED' ? 'selected' : ''}>Đã từ chối</option></select></div>
            <div class="col-sm-5 col-lg-2 d-flex gap-2"><button class="btn btn-success flex-grow-1" type="submit"><i class="bi bi-funnel me-1"></i>Lọc</button><a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/manager/news" title="Xóa bộ lọc"><i class="bi bi-arrow-counterclockwise"></i></a></div>
        </form>
    </section>

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><h2 class="h5 fw-bold mb-0">Danh sách bài viết</h2><span class="small text-muted">Tìm thấy <strong><c:out value="${filteredCount}" /></strong> bài · Trang <c:out value="${page}" /> / <c:out value="${pageCount}" /></span></div>
    <c:choose>
        <c:when test="${not empty posts}"><div class="news-manager-list"><c:forEach var="post" items="${posts}">
            <article class="news-manager-post">
                <img class="news-manager-cover" src="${pageContext.request.contextPath}/news/image?id=${post.id}" alt="Ảnh bài viết">
                <div class="news-manager-content">
                    <div class="d-flex flex-wrap justify-content-between align-items-start gap-2">
                        <div><c:choose><c:when test="${post.status == 'PENDING'}"><span class="badge rounded-pill text-bg-warning mb-2">Chờ duyệt</span></c:when><c:when test="${post.status == 'PUBLISHED'}"><span class="badge rounded-pill text-bg-success mb-2">Đã duyệt &amp; đăng</span></c:when><c:otherwise><span class="badge rounded-pill text-bg-danger mb-2">Từ chối / đã gỡ</span></c:otherwise></c:choose><h3 class="h5 fw-bold mb-1"><c:out value="${post.title}" /></h3></div>
                        <div class="small text-muted text-end"><fmt:formatDate value="${post.createdAt}" pattern="dd/MM/yyyy HH:mm" /><c:if test="${not empty post.reviewedAt}"><br>Đã xử lý <fmt:formatDate value="${post.reviewedAt}" pattern="dd/MM/yyyy HH:mm" /></c:if></div>
                    </div>
                    <div class="small text-muted mb-2">Người đăng: <strong><c:out value="${post.authorName}" /></strong></div>
                    <p class="news-manager-summary"><c:out value="${post.summary}" /></p>
                    <details class="news-manager-details"><summary>Xem nội dung bài viết</summary><p><c:out value="${post.content}" /></p></details>
                    <c:if test="${not empty post.reviewNote}"><div class="news-review-note"><strong>Ghi chú xử lý:</strong> <c:out value="${post.reviewNote}" /></div></c:if>
                    <c:if test="${post.status == 'PENDING'}"><form action="${pageContext.request.contextPath}/manager/news" method="post" class="review-news-actions mt-3"><input type="hidden" name="csrfToken" value="${sessionScope.newsReviewToken}"><input type="hidden" name="postId" value="${post.id}"><textarea class="form-control form-control-sm" name="reviewNote" rows="2" maxlength="500" placeholder="Ghi chú cho người đăng (bắt buộc nếu từ chối)"></textarea><button class="btn btn-success" name="decision" value="PUBLISHED"><i class="bi bi-check-lg me-1"></i>Duyệt &amp; xuất bản</button><button class="btn btn-outline-danger" name="decision" value="REJECTED"><i class="bi bi-x-lg me-1"></i>Từ chối</button></form></c:if>
                    <c:if test="${post.status == 'PUBLISHED'}"><form action="${pageContext.request.contextPath}/manager/news" method="post" class="review-news-actions mt-3"><input type="hidden" name="csrfToken" value="${sessionScope.newsReviewToken}"><input type="hidden" name="postId" value="${post.id}"><label class="form-label small mb-1" for="unpublish-note-${post.id}">Lý do gỡ bài (bắt buộc)</label><textarea class="form-control form-control-sm" id="unpublish-note-${post.id}" name="reviewNote" rows="2" maxlength="500" required placeholder="Cho tác giả biết cần chỉnh sửa nội dung nào"></textarea><button class="btn btn-outline-danger" name="decision" value="UNPUBLISH"><i class="bi bi-pencil-square me-1"></i>Gỡ bài / yêu cầu chỉnh sửa</button></form></c:if>
                </div>
            </article>
        </c:forEach></div></c:when>
        <c:otherwise><div class="staff-news-panel staff-news-empty"><i class="bi bi-search"></i><h2 class="h5 mt-2">Không tìm thấy bài viết</h2><p class="text-muted mb-0">Hãy thử từ khóa khác hoặc chọn một trạng thái khác.</p></div></c:otherwise>
    </c:choose>

    <c:if test="${pageCount > 1}"><nav class="mt-4" aria-label="Phân trang Tin tức"><ul class="pagination justify-content-center flex-wrap">
        <c:if test="${hasPrevious}"><c:url var="previousUrl" value="/manager/news"><c:param name="status" value="${filterStatus}" /><c:param name="keyword" value="${keyword}" /><c:param name="page" value="${previousPage}" /></c:url><li class="page-item"><a class="page-link" href="${previousUrl}">Trước</a></li></c:if>
        <c:forEach var="pageNumber" items="${pageNumbers}"><c:url var="pageUrl" value="/manager/news"><c:param name="status" value="${filterStatus}" /><c:param name="keyword" value="${keyword}" /><c:param name="page" value="${pageNumber}" /></c:url><li class="page-item ${pageNumber == page ? 'active' : ''}"><a class="page-link" href="${pageUrl}"><c:out value="${pageNumber}" /></a></li></c:forEach>
        <c:if test="${hasNext}"><c:url var="nextUrl" value="/manager/news"><c:param name="status" value="${filterStatus}" /><c:param name="keyword" value="${keyword}" /><c:param name="page" value="${nextPage}" /></c:url><li class="page-item"><a class="page-link" href="${nextUrl}">Tiếp</a></li></c:if>
    </ul></nav></c:if>
</main></div>
<jsp:include page="/views/common/footer.jsp" />
