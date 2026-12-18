<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Bài viết của tôi" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="staff-news" />
    </jsp:include>

    <main class="flex-grow-1 p-3 p-lg-4 dscc-main staff-news-workspace">
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
            <div>
                <nav aria-label="breadcrumb">
                    <ol class="breadcrumb mb-2 small">
                        <li class="breadcrumb-item">
                            <a class="text-decoration-none" href="${pageContext.request.contextPath}/home">Trang chủ</a>
                        </li>
                        <li class="breadcrumb-item">Góc chia sẻ</li>
                        <li class="breadcrumb-item active" aria-current="page">Bài viết của tôi</li>
                    </ol>
                </nav>
                <h1 class="h3 fw-bold mb-1">Quản lý bài viết của tôi</h1>
                <p class="text-muted mb-0">Theo dõi trạng thái, lý do xử lý và cập nhật bài viết đã bị từ chối hoặc gỡ.</p>
            </div>
            <div class="d-flex gap-2">
                <a href="${pageContext.request.contextPath}/staff/news?create=1" class="btn btn-bm-primary">
                    <i class="bi bi-plus-lg me-1"></i>Tạo bài viết
                </a>
                <a href="${pageContext.request.contextPath}/news" class="btn btn-outline-success">
                    <i class="bi bi-box-arrow-up-right me-1"></i>Xem Tin tức
                </a>
            </div>
        </div>

        <c:if test="${success}">
            <div class="alert alert-success">
                <i class="bi bi-check-circle me-2"></i>Bài viết đã gửi và đang chờ Manager duyệt.
            </div>
        </c:if>
        <c:if test="${updated}">
            <div class="alert alert-success">
                <i class="bi bi-arrow-repeat me-2"></i>Bài viết đã cập nhật và gửi lại Manager duyệt.
            </div>
        </c:if>
        <c:if test="${error == 'stale'}">
            <div class="alert alert-warning">Bài viết không còn ở trạng thái có thể gửi lại. Danh sách đã được cập nhật.</div>
        </c:if>
        <c:if test="${error == 'fields'}">
            <div class="alert alert-warning">Không cập nhật được bài viết: kiểm tra lại các giới hạn tiêu đề, tóm tắt và nội dung. Bản đã lưu vẫn được giữ nguyên.</div>
        </c:if>
        <c:if test="${error == 'invalid'}">
            <div class="alert alert-warning">Không cập nhật được bài viết. Hãy kiểm tra lại nội dung và ảnh rồi gửi lại.</div>
        </c:if>
        <c:if test="${error == 'db'}">
            <div class="alert alert-danger">Chưa cập nhật được bài viết do lỗi hệ thống. Vui lòng thử lại.</div>
        </c:if>
        <c:if test="${error == 'image'}">
            <div class="alert alert-danger">Ảnh không hợp lệ hoặc vượt quá 5 MB. Hãy chọn JPG, PNG hoặc WEBP phù hợp.</div>
        </c:if>
        <c:if test="${not empty loadError}">
            <div class="alert alert-warning"><c:out value="${loadError}" /></div>
        </c:if>

        <nav class="staff-news-status-tabs" aria-label="Lọc bài viết theo trạng thái">
            <button class="btn btn-success active" type="button" data-filter-status="ALL">
                <i class="bi bi-collection me-1"></i>Tất cả
                <span class="badge rounded-pill text-bg-light">
                    <c:out value="${totalPostCount}" />
                </span>
            </button>
            <button class="btn btn-outline-success" type="button" data-filter-status="PENDING">
                <i class="bi bi-hourglass-split me-1"></i>Chờ duyệt
                <span class="badge rounded-pill text-bg-warning">
                    <c:out value="${pendingCount}" />
                </span>
            </button>
            <button class="btn btn-outline-success" type="button" data-filter-status="PUBLISHED">
                <i class="bi bi-check2-circle me-1"></i>Đã đăng
                <span class="badge rounded-pill text-bg-success">
                    <c:out value="${publishedCount}" />
                </span>
            </button>
            <button class="btn btn-outline-success" type="button" data-filter-status="REJECTED">
                <i class="bi bi-pencil-square me-1"></i>Từ chối / đã gỡ
                <span class="badge rounded-pill text-bg-danger">
                    <c:out value="${rejectedCount}" />
                </span>
            </button>
        </nav>

        <section class="card-medical">
            <div class="card-medical-header flex-wrap">
                <span><i class="bi bi-journal-text me-2"></i>DANH SÁCH BÀI VIẾT CỦA TÔI</span>
                <span class="badge bg-light text-success"><span id="filteredPostCount"><c:out value="${totalPostCount}" /></span> bài</span>
            </div>

            <div class="p-3 border-bottom bg-light-subtle row g-2 align-items-end">
                <div class="col-md-9">
                    <label class="form-label small" for="staffNewsKeyword">Tìm theo tiêu đề hoặc nội dung</label>
                    <div class="input-group">
                        <span class="input-group-text bg-white">
                            <i class="bi bi-search text-success"></i>
                        </span>
                        <input class="form-control"
                               id="staffNewsKeyword"
                               type="search"
                               maxlength="100"
                               placeholder="Nhập từ khóa...">
                    </div>
                </div>
                <div class="col-md-3 d-flex gap-2">
                    <button class="btn btn-success flex-grow-1" id="newsSearchButton" type="button">
                        <i class="bi bi-search me-1"></i>Tìm
                    </button>
                    <button class="btn btn-outline-secondary" id="newsResetButton" type="button" title="Xóa bộ lọc">
                        <i class="bi bi-arrow-counterclockwise"></i>
                    </button>
                </div>
            </div>

            <div class="table-responsive">
                <table id="staffNewsTable" class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>BÀI VIẾT</th>
                            <th>NGÀY GỬI</th>
                            <th>TRẠNG THÁI</th>
                            <th>PHẢN HỒI MANAGER</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="post" items="${myPosts}">
                            <tr class="staff-news-row" data-status="${post.status}">
                                <td style="min-width:300px">
                                    <div class="d-flex align-items-start gap-3">
                                        <img class="staff-news-table-image"
                                             style="width:64px;height:64px;min-width:64px;max-width:64px;flex:0 0 64px;object-fit:cover;border-radius:10px"
                                             src="${pageContext.request.contextPath}/news/image?id=${post.id}"
                                             alt="Ảnh bài viết">
                                        <div>
                                            <strong class="d-block"><c:out value="${post.title}" /></strong>
                                            <span class="small text-muted"><c:out value="${post.summary}" /></span>

                                            <details class="small mt-2">
                                                <summary>Xem nội dung</summary>
                                                <p class="mt-2 mb-0 text-break"><c:out value="${post.content}" /></p>
                                            </details>

                                            <c:if test="${post.status == 'REJECTED'}">
                                                <details class="staff-edit-details mt-2">
                                                    <summary><i class="bi bi-pencil me-1"></i>Sửa bài và gửi lại</summary>
                                                    <form action="${pageContext.request.contextPath}/staff/news"
                                                          method="post"
                                                          enctype="multipart/form-data"
                                                          class="row g-2 mt-2">
                                                        <input type="hidden" name="csrfToken" value="${sessionScope.staffNewsToken}">
                                                        <input type="hidden" name="action" value="resubmit">
                                                        <input type="hidden" name="postId" value="${post.id}">

                                                        <div class="col-12">
                                                            <label class="form-label small">Tiêu đề</label>
                                                            <input class="form-control form-control-sm"
                                                                   name="title"
                                                                   maxlength="180"
                                                                   value="<c:out value='${post.title}' />"
                                                                   required>
                                                        </div>
                                                        <div class="col-12">
                                                            <label class="form-label small">Tóm tắt</label>
                                                            <textarea class="form-control form-control-sm"
                                                                      name="summary"
                                                                      maxlength="500"
                                                                      rows="2"
                                                                      required><c:out value="${post.summary}" /></textarea>
                                                        </div>
                                                        <div class="col-12">
                                                            <label class="form-label small">Nội dung</label>
                                                            <textarea class="form-control form-control-sm"
                                                                      name="content"
                                                                      maxlength="12000"
                                                                      rows="5"
                                                                      required><c:out value="${post.content}" /></textarea>
                                                        </div>
                                                        <div class="col-12">
                                                            <label class="form-label small">Ảnh mới (không bắt buộc)</label>
                                                            <input class="form-control form-control-sm"
                                                                   type="file"
                                                                   name="coverImage"
                                                                   accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp">
                                                        </div>
                                                        <div class="col-12 text-end">
                                                            <button class="btn btn-sm btn-success" type="submit">
                                                                <i class="bi bi-arrow-repeat me-1"></i>Cập nhật &amp; gửi lại
                                                            </button>
                                                        </div>
                                                    </form>
                                                </details>
                                            </c:if>
                                        </div>
                                    </div>
                                </td>

                                <td class="text-nowrap">
                                    <fmt:formatDate value="${post.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                </td>

                                <td class="text-nowrap">
                                    <c:choose>
                                        <c:when test="${post.status == 'PENDING'}">
                                            <span class="badge rounded-pill text-bg-warning">Chờ duyệt</span>
                                        </c:when>
                                        <c:when test="${post.status == 'PUBLISHED'}">
                                            <span class="badge rounded-pill text-bg-success">Đã duyệt &amp; đăng</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge rounded-pill text-bg-danger">Từ chối / đã gỡ</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td style="min-width:220px">
                                    <c:choose>
                                        <c:when test="${not empty post.reviewNote}">
                                            <span class="small"><c:out value="${post.reviewNote}" /></span>
                                        </c:when>
                                        <c:when test="${post.status == 'PENDING'}">
                                            <span class="small text-muted">Đang chờ Manager xem xét</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="small text-muted">Không có ghi chú</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>

                        <tr id="newsEmptyState" class="d-none">
                            <td colspan="4">
                                <div class="staff-news-empty">
                                    <i class="bi bi-journal-plus"></i>
                                    <p class="mb-0">Không tìm thấy bài viết phù hợp với bộ lọc.</p>
                                    <a class="btn btn-sm btn-outline-success mt-2" href="${pageContext.request.contextPath}/staff/news?create=1">Tạo bài viết đầu tiên</a>
                                </div>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </section>

        <div class="d-flex justify-content-between align-items-center small text-muted mt-3">
            <span id="newsPageSummary">Trang 1 / 1 · 0 bài</span>
            <nav aria-label="Phân trang bài viết"><ul id="newsPagination" class="pagination pagination-sm mb-0"></ul></nav>
        </div>
    </main>
</div>

<script>
    (function () {
        const rows = Array.from(document.querySelectorAll('#staffNewsTable tbody tr.staff-news-row'));
        const statusButtons = Array.from(document.querySelectorAll('[data-filter-status]'));
        const searchInput = document.getElementById('staffNewsKeyword');
        const searchButton = document.getElementById('newsSearchButton');
        const resetButton = document.getElementById('newsResetButton');
        const emptyState = document.getElementById('newsEmptyState');
        const pager = document.getElementById('newsPagination');
        const summary = document.getElementById('newsPageSummary');
        const filteredCount = document.getElementById('filteredPostCount');
        const pageSize = 5;
        let selectedStatus = 'ALL';
        let currentPage = 1;

        function addPageButton(label, page, active, disabled, ariaLabel) {
            const item = document.createElement('li');
            item.className = 'page-item' + (active ? ' active' : '') + (disabled ? ' disabled' : '');
            const button = document.createElement('button');
            button.type = 'button';
            button.className = 'page-link';
            button.textContent = label;
            button.disabled = disabled || active;
            if (ariaLabel) button.setAttribute('aria-label', ariaLabel);
            if (active) button.setAttribute('aria-current', 'page');
            if (!disabled && !active) button.addEventListener('click', function () {
                currentPage = page;
                render();
            });
            item.appendChild(button);
            pager.appendChild(item);
        }

        function renderPagination(pageCount) {
            while (pager.firstChild) pager.removeChild(pager.firstChild);
            if (pageCount <= 1) return;

            addPageButton('‹', currentPage - 1, false, currentPage === 1, 'Trang trước');
            for (let page = Math.max(1, currentPage - 2); page <= Math.min(pageCount, currentPage + 2); page++) {
                addPageButton(String(page), page, page === currentPage, false, 'Trang ' + page);
            }
            addPageButton('›', currentPage + 1, false, currentPage === pageCount, 'Trang sau');
        }

        function render() {
            const keyword = (searchInput.value || '').trim().toLowerCase();
            const visibleRows = rows.filter(function (row) {
                const matchStatus = selectedStatus === 'ALL' || row.dataset.status === selectedStatus;
                const matchKeyword = !keyword || row.textContent.toLowerCase().includes(keyword);
                return matchStatus && matchKeyword;
            });
            const pageCount = Math.max(1, Math.ceil(visibleRows.length / pageSize));
            currentPage = Math.max(1, Math.min(currentPage, pageCount));
            const first = (currentPage - 1) * pageSize;
            rows.forEach(function (row) { row.classList.add('d-none'); });
            visibleRows.slice(first, first + pageSize).forEach(function (row) { row.classList.remove('d-none'); });
            emptyState.classList.toggle('d-none', visibleRows.length > 0);
            filteredCount.textContent = visibleRows.length;
            summary.textContent = 'Trang ' + currentPage + ' / ' + pageCount + ' · ' + visibleRows.length + ' bài';
            renderPagination(pageCount);
        }

        statusButtons.forEach(function (button) {
            button.addEventListener('click', function () {
                selectedStatus = button.dataset.filterStatus;
                currentPage = 1;
                statusButtons.forEach(function (item) {
                    const active = item === button;
                    item.classList.toggle('btn-success', active);
                    item.classList.toggle('btn-outline-success', !active);
                    item.classList.toggle('active', active);
                });
                render();
            });
        });
        searchInput.addEventListener('input', function () { currentPage = 1; render(); });
        searchButton.addEventListener('click', function () { currentPage = 1; render(); });
        resetButton.addEventListener('click', function () {
            searchInput.value = '';
            selectedStatus = 'ALL';
            statusButtons.forEach(function (button) {
                const active = button.dataset.filterStatus === 'ALL';
                button.classList.toggle('btn-success', active);
                button.classList.toggle('btn-outline-success', !active);
                button.classList.toggle('active', active);
            });
            currentPage = 1;
            render();
        });
        render();
    })();
</script>

<jsp:include page="/views/common/footer.jsp" />
