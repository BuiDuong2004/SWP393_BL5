<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- 1. Nhúng Header & Topbar chung --%>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Quản lý Tài khoản & Phân quyền" />
</jsp:include>

<div class="d-flex dscc-layout">
    <%-- 2. Nhúng Sidebar phân quyền động theo Session Role --%>
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="admin-users" />
    </jsp:include>

    <%-- 3. Vùng làm việc chính --%>
    <main class="flex-grow-1 p-4 dscc-main">
        <!-- Tiêu đề trang & Nút hành động chính -->
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-1">QUẢN LÝ TÀI KHOẢN &amp; PHÂN QUYỀN</h4>
                <nav aria-label="breadcrumb">
                    <ol class="breadcrumb mb-0 small">
                        <li class="breadcrumb-item">
                            <a href="${pageContext.request.contextPath}/admin/users" class="text-decoration-none">Trang chủ</a>
                        </li>
                        <li class="breadcrumb-item">Quản trị hệ thống (BP01)</li>
                        <li class="breadcrumb-item active" aria-current="page">Tài khoản người dùng</li>
                    </ol>
                </nav>
            </div>
            <div class="d-flex gap-2">
                <a href="${pageContext.request.contextPath}/admin/users/add" class="btn btn-bm-primary"><i class="bi bi-person-plus me-1"></i>Thêm nhân sự</a>
                <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline-success"><i class="bi bi-arrow-clockwise me-1"></i>Làm mới</a>
            </div>
        </div>

        <c:if test="${param.msg == 'created'}"><div class="alert alert-success"><i class="bi bi-check-circle me-2"></i>Tạo tài khoản nhân sự thành công. Tài khoản đã hoạt động.</div></c:if>
        <c:if test="${message == 'locked'}"><div class="alert alert-success" role="status">Tài khoản đã bị khóa và các phiên hiện tại đã bị thu hồi.</div></c:if>
        <c:if test="${message == 'unlocked'}"><div class="alert alert-success" role="status">Tài khoản đã được mở khóa. Người dùng cần đăng nhập lại.</div></c:if>
        <c:if test="${message == 'loggedout'}"><div class="alert alert-success" role="status">Đã đăng xuất các phiên của tài khoản.</div></c:if>
        <c:if test="${message == 'invalid'}"><div class="alert alert-warning" role="alert">Không thể thực hiện thao tác. Hãy kiểm tra trạng thái tài khoản và quyền thao tác.</div></c:if>
        <c:if test="${param.msg == 'updated'}">
            <div class="alert alert-success alert-dismissible fade show d-flex align-items-center mb-4" role="alert">
                <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                <div>Cập nhật vai trò và trạng thái tài khoản thành công!</div>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>
        <c:if test="${param.msg == 'unchanged'}">
            <div class="alert alert-warning alert-dismissible fade show d-flex align-items-center mb-4" role="alert">
                <i class="bi bi-shield-exclamation me-2 fs-5"></i>
                <div>Không có thay đổi được lưu. Hãy kiểm tra trạng thái tài khoản và quyền thực hiện thao tác.</div>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
            </div>
        </c:if>

        <!-- Thống kê nhanh trạng thái tài khoản -->
        <div class="row g-3 mb-4">
            <div class="col-sm-6 col-xl-3">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Tổng tài khoản</div>
                        <div class="fs-4 fw-bold text-primary">${totalCount}</div>
                    </div>
                    <span class="stat-card-icon bg-primary-subtle text-primary">
                        <i class="bi bi-people-fill"></i>
                    </span>
                </div>
            </div>
            <div class="col-sm-6 col-xl-3">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Đang hoạt động</div>
                        <div class="fs-4 fw-bold text-success">${userStats.ACTIVE}</div>
                    </div>
                    <span class="stat-card-icon bg-success-subtle text-success">
                        <i class="bi bi-person-check-fill"></i>
                    </span>
                </div>
            </div>
            <div class="col-sm-6 col-xl-3">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Chờ phê duyệt</div>
                        <div class="fs-4 fw-bold text-warning-emphasis">${userStats.PENDING}</div>
                    </div>
                    <span class="stat-card-icon bg-warning-subtle text-warning-emphasis">
                        <i class="bi bi-hourglass-split"></i>
                    </span>
                </div>
            </div>
            <div class="col-sm-6 col-xl-3">
                <div class="stat-card">
                    <div>
                        <div class="text-muted small fw-semibold">Đã khóa</div>
                        <div class="fs-4 fw-bold text-danger">${userStats.LOCKED}</div>
                    </div>
                    <span class="stat-card-icon bg-danger-subtle text-danger">
                        <i class="bi bi-person-lock"></i>
                    </span>
                </div>
            </div>
        </div>

        <!-- Khối nội dung chuẩn Card Medical -->
        <div class="card-medical">
            <div class="card-medical-header flex-wrap">
                <span><i class="bi bi-shield-lock-fill me-2"></i>DANH SÁCH &amp; PHÊ DUYỆT TÀI KHOẢN</span>
                <span class="badge bg-primary-subtle text-primary">${totalCount} tài khoản</span>
            </div>

            <div class="p-3 border-bottom bg-light-subtle">
                <div class="row g-2 align-items-center">
                    <div class="col-md-5">
                        <div class="input-group input-group-sm">
                            <span class="input-group-text bg-white"><i class="bi bi-search text-muted"></i></span>
                            <input type="text" id="userSearchInput" class="form-control"
                                   placeholder="Tìm theo username, họ tên, email hoặc SĐT...">
                        </div>
                    </div>
                    <div class="col-sm-6 col-md-3">
                        <select id="roleFilterSelect" class="form-select form-select-sm">
                            <option value="">Tất cả vai trò</option>
                            <option value="ADMIN">ADMIN</option>
                            <option value="MANAGER">MANAGER</option>
                            <option value="DOCTOR">DOCTOR</option>
                            <option value="NURSE">NURSE</option>
                            <option value="CAREGIVER">CAREGIVER</option>
                            <option value="FAMILY">FAMILY</option>
                        </select>
                    </div>
                    <div class="col-sm-6 col-md-3">
                        <select id="statusFilterSelect" class="form-select form-select-sm">
                            <option value="">Tất cả trạng thái</option>
                            <option value="PENDING">Chờ duyệt</option>
                            <option value="ACTIVE">Hoạt động</option>
                            <option value="LOCKED">Đã khóa</option>
                        </select>
                    </div>
                    <div class="col-md-1 text-md-end">
                        <button type="button" id="resetFilterBtn" class="btn btn-sm btn-outline-secondary w-100" title="Xóa bộ lọc">
                            <i class="bi bi-x-lg"></i>
                        </button>
                    </div>
                </div>
            </div>

            <div class="p-3">
                <div class="table-responsive">
                    <table class="table table-medical table-hover align-middle mb-0" id="adminUsersTable">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Email đăng nhập</th>
                                <th>Họ và tên</th>
                                <th>Liên hệ</th>
                                <th>Ảnh &amp; chứng chỉ</th>
                                <th>Vai trò (RBAC)</th>
                                <th>Trạng thái</th>
                                <th class="text-end">Hành động (Duyệt / Khóa)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty userList}">
                                    <tr>
                                        <td colspan="8" class="text-center text-muted py-4">
                                            <i class="bi bi-inbox fs-3 d-block mb-2"></i>
                                            Chưa có tài khoản nào trong hệ thống.
                                        </td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="u" items="${userList}">
                                        <tr class="user-row"
                                            data-role="${u.roleName}"
                                            data-status="${u.status}"
                                            data-search="${u.username} ${u.fullName} ${u.email} ${u.phone}">
                                            <td class="text-muted fw-semibold">#${u.userId}</td>
                                            <td class="fw-bold text-primary">
                                                <i class="bi bi-envelope me-1 text-muted"></i><c:out value="${u.email}" />
                                            </td>
                                            <td class="fw-medium"><c:out value="${u.fullName}" /></td>
                                            <td>
                                                <div><i class="bi bi-envelope me-1 text-muted"></i><c:out value="${u.email}" /></div>
                                                <small class="text-muted">
                                                    <i class="bi bi-telephone me-1"></i><c:out value="${not empty u.phone ? u.phone : 'Chưa cập nhật'}" />
                                                </small>
                                            </td>
                                            <td>
                                                <c:set var="hasDocuments" value="false" />
                                                <c:forEach var="doc" items="${documentsByUser[u.userId]}">
                                                    <c:set var="hasDocuments" value="true" />
                                                    <c:choose>
                                                        <c:when test="${doc.documentType == 'AVATAR'}">
                                                            <a href="${pageContext.request.contextPath}/admin/user-document?id=${doc.documentId}" target="_blank" rel="noopener" title="Xem ảnh đại diện">
                                                            <img class="admin-user-avatar" src="${pageContext.request.contextPath}/admin/user-document?id=${doc.documentId}" alt="Ảnh đại diện">
                                                            </a>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <a class="badge bg-light text-success border text-decoration-none d-inline-block mb-1" href="${pageContext.request.contextPath}/admin/user-document?id=${doc.documentId}" title="Tải chứng chỉ đã nộp">
                                                                <i class="bi bi-patch-check me-1"></i>Chứng chỉ
                                                            </a>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </c:forEach>
                                                <c:if test="${not hasDocuments}"><span class="small text-muted">Chưa có hồ sơ</span></c:if>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${u.roleId == 1}">
                                                        <span class="badge bg-danger-subtle text-danger"><i class="bi bi-shield-lock-fill me-1"></i>ADMIN</span>
                                                        <small class="d-block text-muted mt-1">Vai trò quản trị được bảo vệ</small>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <form id="roleForm-${u.userId}" action="${pageContext.request.contextPath}/admin/users" method="post">
                                                            <input type="hidden" name="csrfToken" value="${adminUserActionToken}">
                                                            <input type="hidden" name="userId" value="${u.userId}">
                                                            <input type="hidden" name="action" value="role">
                                                            <select name="roleId" class="form-select form-select-sm" aria-label="Vai trò tài khoản"
                                                                    onchange="this.form.submit()" title="Thay đổi vai trò sẽ được lưu ngay">
                                                                <option value="2" ${u.roleId == 2 ? 'selected' : ''}>MANAGER</option>
                                                                <option value="3" ${u.roleId == 3 ? 'selected' : ''}>DOCTOR</option>
                                                                <option value="4" ${u.roleId == 4 ? 'selected' : ''}>NURSE</option>
                                                                <option value="5" ${u.roleId == 5 ? 'selected' : ''}>CAREGIVER</option>
                                                                <option value="6" ${u.roleId == 6 ? 'selected' : ''}>FAMILY</option>
                                                            </select>
                                                        </form>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${u.status == 'PENDING'}">
                                                        <span class="badge bg-warning-subtle text-warning-emphasis">
                                                            <i class="bi bi-hourglass-split me-1"></i>Chờ duyệt
                                                        </span>
                                                    </c:when>
                                                    <c:when test="${u.status == 'ACTIVE'}">
                                                        <span class="badge bg-success-subtle text-success">
                                                            <i class="bi bi-check-circle-fill me-1"></i>Hoạt động
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-danger">
                                                            <i class="bi bi-lock-fill me-1"></i>Đã khóa
                                                        </span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end">
                                                <c:choose>
                                                    <c:when test="${u.roleId == 1}">
                                                        <span class="small text-muted">Không cho phép sửa tài khoản Admin</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div class="d-inline-flex gap-1">
                                                            <form action="${pageContext.request.contextPath}/admin/users" method="post" class="m-0">
                                                                <input type="hidden" name="csrfToken" value="${adminUserActionToken}">
                                                                <input type="hidden" name="userId" value="${u.userId}">
                                                                <button type="submit" name="action" value="activate" class="btn btn-sm btn-bm-teal"
                                                                        ${u.status != 'PENDING' ? 'disabled' : ''}
                                                                        title="${u.status == 'PENDING' ? 'Duyệt tài khoản' : 'Chỉ tài khoản đang chờ duyệt'}">
                                                                    <i class="bi bi-check2-circle me-1"></i>Duyệt
                                                                </button>
                                                            </form>
                                                            <c:if test="${u.status == 'ACTIVE'}">
                                                                <form action="${pageContext.request.contextPath}/admin/users" method="post" class="m-0" onsubmit="return confirm('Khóa tài khoản này và đăng xuất mọi phiên đang hoạt động?')">
                                                                    <input type="hidden" name="csrfToken" value="${adminUserActionToken}"><input type="hidden" name="userId" value="${u.userId}">
                                                                    <button type="submit" name="action" value="lock" class="btn btn-sm btn-outline-danger"><i class="bi bi-lock me-1"></i>Khóa</button>
                                                                </form>
                                                            </c:if>
                                                            <c:if test="${u.status == 'LOCKED'}">
                                                                <form action="${pageContext.request.contextPath}/admin/users" method="post" class="m-0"><input type="hidden" name="csrfToken" value="${adminUserActionToken}"><input type="hidden" name="userId" value="${u.userId}"><button type="submit" name="action" value="unlock" class="btn btn-sm btn-outline-success"><i class="bi bi-unlock me-1"></i>Mở khóa</button></form>
                                                            </c:if>
                                                        </div>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
                <nav class="d-flex justify-content-between align-items-center mt-3" aria-label="Phân trang tài khoản">
                    <span class="small text-muted">Trang ${currentPage} / ${totalPages} · ${totalCount} tài khoản</span>
                    <ul class="pagination pagination-sm mb-0">
                        <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}"><a class="page-link" href="${pageContext.request.contextPath}/admin/users?page=${currentPage - 1}" aria-label="Trang trước">‹</a></li>
                        <c:forEach begin="1" end="${totalPages}" var="p">
                            <li class="page-item ${p == currentPage ? 'active' : ''}"><a class="page-link" href="${pageContext.request.contextPath}/admin/users?page=${p}">${p}</a></li>
                        </c:forEach>
                        <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}"><a class="page-link" href="${pageContext.request.contextPath}/admin/users?page=${currentPage + 1}" aria-label="Trang sau">›</a></li>
                    </ul>
                </nav>
            </div>
        </div>
    </main>
</div>

<script>
    (function () {
        const searchInput = document.getElementById('userSearchInput');
        const roleSelect = document.getElementById('roleFilterSelect');
        const statusSelect = document.getElementById('statusFilterSelect');
        const resetBtn = document.getElementById('resetFilterBtn');
        const rows = document.querySelectorAll('#adminUsersTable tbody tr.user-row');

        function applyFilters() {
            const keyword = (searchInput.value || '').trim().toLowerCase();
            const role = roleSelect.value;
            const status = statusSelect.value;

            rows.forEach(function (row) {
                const rowSearch = (row.getAttribute('data-search') || '').toLowerCase();
                const rowRole = row.getAttribute('data-role') || '';
                const rowStatus = row.getAttribute('data-status') || '';

                const matchKeyword = !keyword || rowSearch.includes(keyword);
                const matchRole = !role || rowRole === role;
                const matchStatus = !status || rowStatus === status;

                row.classList.toggle('d-none', !(matchKeyword && matchRole && matchStatus));
            });
        }

        if (searchInput && roleSelect && statusSelect) {
            searchInput.addEventListener('input', applyFilters);
            roleSelect.addEventListener('change', applyFilters);
            statusSelect.addEventListener('change', applyFilters);
            if (resetBtn) {
                resetBtn.addEventListener('click', function () {
                    searchInput.value = '';
                    roleSelect.value = '';
                    statusSelect.value = '';
                    applyFilters();
                });
            }
        }
    })();
</script>

<%-- 4. Nhúng Footer & Bootstrap JS Bundle chung --%>
<jsp:include page="/views/common/footer.jsp" />
