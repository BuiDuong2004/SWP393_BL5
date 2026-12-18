<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Dashboard vận hành" /></jsp:include>
<link href="${pageContext.request.contextPath}/assets/css/manager-dashboard.css" rel="stylesheet">
<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="manager-dashboard" /></jsp:include>
    <main class="flex-grow-1 p-3 p-lg-4 dscc-main manager-dashboard">
        <div class="dashboard-heading d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
            <div>
                <div class="dashboard-eyebrow"><i class="bi bi-activity me-1"></i> TỔNG QUAN ĐIỀU HÀNH</div>
                <h1 class="h3 fw-bold mb-1">Dashboard vận hành</h1>
                <p class="text-muted mb-0">Theo dõi nguồn lực, hoạt động chăm sóc và kết quả theo thời gian.</p>
            </div>
            <a href="${pageContext.request.contextPath}/manager/facility" class="btn btn-outline-success">
                <i class="bi bi-building me-1"></i> Quản lý phòng &amp; giường
            </a>
        </div>

        <c:if test="${not empty dashboardError}"><div class="alert alert-warning"><i class="bi bi-exclamation-circle me-2"></i><c:out value="${dashboardError}" /></div></c:if>

        <section class="mb-4" aria-labelledby="account-stats-title">
            <div class="section-heading"><div><h2 id="account-stats-title" class="h5 fw-bold mb-1">Tài khoản người dùng</h2><p class="small text-muted mb-0">Tỷ lệ trạng thái tính trên toàn bộ tài khoản.</p></div></div>
            <div class="row g-3 mt-1">
                <div class="col-12 col-sm-6 col-xl-3"><article class="manager-stat-card stat-total h-100"><div class="stat-top"><span>Tổng tài khoản</span><i class="bi bi-people-fill"></i></div><div class="stat-value"><c:out value="${accountStats.total}" /></div><div class="stat-caption">Tất cả vai trò và trạng thái</div></article></div>
                <div class="col-12 col-sm-6 col-xl-3"><article class="manager-stat-card stat-active h-100"><div class="stat-top"><span>Đang hoạt động</span><i class="bi bi-person-check-fill"></i></div><div class="stat-value"><c:out value="${accountStats.active}" /></div><div class="stat-caption"><fmt:formatNumber value="${accountStats.activePercent}" maxFractionDigits="1" />% tổng tài khoản</div><div class="progress manager-progress"><div class="progress-bar bg-success" role="progressbar" style="width:${accountStats.activePercent}%" aria-valuenow="${accountStats.activePercent}" aria-valuemin="0" aria-valuemax="100"></div></div></article></div>
                <div class="col-12 col-sm-6 col-xl-3"><article class="manager-stat-card stat-pending h-100"><div class="stat-top"><span>Chờ duyệt</span><i class="bi bi-hourglass-split"></i></div><div class="stat-value"><c:out value="${accountStats.pending}" /></div><div class="stat-caption">Tài khoản đang chờ kích hoạt</div></article></div>
                <div class="col-12 col-sm-6 col-xl-3"><article class="manager-stat-card stat-locked h-100"><div class="stat-top"><span>Bị khóa</span><i class="bi bi-person-lock"></i></div><div class="stat-value"><c:out value="${accountStats.locked}" /></div><div class="stat-caption">Tài khoản hiện không thể đăng nhập</div></article></div>
            </div>
        </section>

        <section class="mb-5" aria-labelledby="staff-directory-title">
            <div class="section-heading d-flex flex-wrap justify-content-between align-items-end gap-3">
                <div><h2 id="staff-directory-title" class="h5 fw-bold mb-1">Hồ sơ nhân viên</h2>
                    <p class="small text-muted mb-0">Thông tin nhân sự, ảnh đại diện và bằng cấp/chứng chỉ.</p></div>
                <div class="d-flex align-items-center gap-2"><label class="small" for="staffSearch">Tìm nhân viên</label>
                    <input id="staffSearch" class="form-control" type="search" placeholder="Tên, email, vai trò..." style="max-width:280px" oninput="filterManagerStaff()"></div>
            </div>
            <div class="dashboard-panel mt-3">
                <div class="table-responsive"><table class="table table-hover align-middle mb-0" id="managerStaffTable">
                    <thead><tr><th>Nhân viên</th><th>Vai trò</th><th>Liên hệ</th><th>Trạng thái</th><th>Bằng cấp / chứng chỉ</th></tr></thead>
                    <tbody>
                        <c:forEach items="${staffProfiles}" var="staff"><tr class="manager-staff-row">
                            <td><div class="d-flex align-items-center gap-3">
                                <c:set var="avatarId" value=""/><c:forEach items="${staff.documents}" var="document"><c:if test="${document.type == 'AVATAR'}"><c:set var="avatarId" value="${document.id}"/></c:if></c:forEach>
                                <c:choose><c:when test="${not empty avatarId}"><img src="${pageContext.request.contextPath}/manager/staff-document?id=${avatarId}" alt="Ảnh đại diện nhân viên" style="width:52px;height:52px;object-fit:cover;border-radius:50%"></c:when>
                                    <c:otherwise><span class="rounded-circle bg-light border d-inline-flex align-items-center justify-content-center" style="width:52px;height:52px"><i class="bi bi-person text-muted"></i></span></c:otherwise></c:choose>
                                <div><div class="fw-semibold"><c:out value="${staff.fullName}"/></div><small class="text-muted">Mã nhân viên #<c:out value="${staff.staffId}"/></small></div>
                            </div></td>
                            <td><c:out value="${staff.roleName}"/><div class="small text-muted"><c:out value="${staff.employmentStatus}"/></div></td>
                            <td><c:out value="${staff.email}"/><c:if test="${not empty staff.phone}"><div class="small text-muted"><c:out value="${staff.phone}"/></div></c:if></td>
                            <td><c:out value="${staff.accountStatus}"/></td>
                            <td><c:set var="hasCertificate" value="false"/><c:forEach items="${staff.documents}" var="document"><c:if test="${document.type == 'CERTIFICATE'}"><c:set var="hasCertificate" value="true"/><a class="badge bg-light text-success border text-decoration-none me-1 mb-1" href="${pageContext.request.contextPath}/manager/staff-document?id=${document.id}" title="Tải hồ sơ bằng cấp/chứng chỉ"><i class="bi bi-patch-check me-1"></i><c:out value="${document.filename}"/></a></c:if></c:forEach>
                                <c:if test="${not hasCertificate}"><span class="text-muted small">Chưa có tệp bằng cấp</span></c:if></td>
                        </tr></c:forEach>
                        <c:if test="${empty staffProfiles}"><tr><td colspan="5" class="text-center text-muted py-4">Chưa có hồ sơ nhân viên.</td></tr></c:if>
                    </tbody>
                </table></div>
            </div>
        </section>

        <div class="row g-3">
            <div class="col-12 col-xl-7">
                <section class="dashboard-panel h-100" aria-labelledby="role-stats-title">
                    <div class="section-heading"><div><h2 id="role-stats-title" class="h5 fw-bold mb-1">Cơ cấu theo vai trò</h2><p class="small text-muted mb-0">Phần trăm tính trên tổng số tài khoản.</p></div><i class="bi bi-diagram-3 text-success fs-4"></i></div>
                    <div class="role-stat-list">
                        <c:forEach var="role" items="${accountStats.roles}">
                            <div class="role-stat-row">
                                <div class="d-flex justify-content-between align-items-center gap-3 mb-2"><span class="role-name"><c:out value="${role.name}" /></span><span class="role-count"><c:out value="${role.count}" /> <span class="text-muted fw-normal">tài khoản</span><span class="role-percent"><fmt:formatNumber value="${role.percent}" maxFractionDigits="1" />%</span></span></div>
                                <div class="progress manager-progress"><div class="progress-bar" role="progressbar" style="width:${role.percent}%" aria-valuenow="${role.percent}" aria-valuemin="0" aria-valuemax="100"></div></div>
                            </div>
                        </c:forEach>
                    </div>
                </section>
            </div>
            <div class="col-12 col-xl-5">
                <section class="dashboard-panel room-usage-panel h-100" aria-labelledby="room-stats-title">
                    <div class="section-heading"><div><h2 id="room-stats-title" class="h5 fw-bold mb-1">Sức chứa phòng bệnh</h2><p class="small text-muted mb-0">Chỉ tính phòng bệnh đang hoạt động và giường sẵn sàng sử dụng.</p></div><i class="bi bi-hospital text-success fs-4"></i></div>
                    <div class="occupancy-summary mt-4">
                        <div class="occupancy-number"><fmt:formatNumber value="${roomStats.occupancyPercent}" maxFractionDigits="1" /><span>%</span></div>
                        <div class="text-muted">tỷ lệ giường đang được sử dụng</div>
                        <div class="progress occupancy-progress mt-3"><div class="progress-bar" role="progressbar" style="width:${roomStats.occupancyPercent}%" aria-valuenow="${roomStats.occupancyPercent}" aria-valuemin="0" aria-valuemax="100"></div></div>
                    </div>
                    <div class="room-usage-grid mt-4">
                        <div><strong><c:out value="${roomStats.occupiedBeds}" /> / <c:out value="${roomStats.totalBeds}" /></strong><span>Giường đang dùng / tổng giường khả dụng</span></div>
                        <div><strong><c:out value="${roomStats.fullRooms}" /> / <c:out value="${roomStats.roomsWithBeds}" /></strong><span>Phòng kín giường · <fmt:formatNumber value="${roomStats.fullRoomPercent}" maxFractionDigits="1" />% số phòng có giường</span></div>
                    </div>
                    <div class="room-footnote mt-3"><i class="bi bi-info-circle me-1"></i> Phòng kín là phòng có ít nhất một giường khả dụng và tất cả giường khả dụng đều đang có người.</div>
                    <a href="${pageContext.request.contextPath}/manager/facility" class="btn btn-success w-100 mt-4">Xem chi tiết khu phòng</a>
                </section>
            </div>
        </div>

        <section class="mt-5" aria-labelledby="care-report-title">
            <div class="section-heading d-flex flex-wrap justify-content-between align-items-end gap-3">
                <div><h2 id="care-report-title" class="h5 fw-bold mb-1">Báo cáo chăm sóc và kết quả</h2>
                    <p class="small text-muted mb-0">Số liệu theo tháng được chọn; xu hướng hiển thị sáu tháng gần nhất.</p></div>
                <form method="get" action="${pageContext.request.contextPath}/manager/dashboard" class="d-flex align-items-end gap-2">
                    <label class="small" for="reportMonth">Tháng báo cáo</label>
                    <input class="form-control" type="month" id="reportMonth" name="month" value="${selectedMonth}" required>
                    <button class="btn btn-success" type="submit">Xem báo cáo</button>
                </form>
            </div>
            <div class="row g-3 mt-1">
                <div class="col-12 col-sm-6 col-xl-3"><article class="manager-stat-card stat-total h-100"><div class="stat-top"><span>Nhiệm vụ chăm sóc</span><i class="bi bi-list-check"></i></div><div class="stat-value"><c:out value="${careStats.total}"/></div><div class="stat-caption">Theo thời điểm dự kiến trong tháng</div></article></div>
                <div class="col-12 col-sm-6 col-xl-3"><article class="manager-stat-card stat-active h-100"><div class="stat-top"><span>Đã hoàn thành</span><i class="bi bi-check-circle-fill"></i></div><div class="stat-value"><c:out value="${careStats.done}"/></div><div class="stat-caption">Đang thực hiện: <c:out value="${careStats.in_progress}"/> · Chờ: <c:out value="${careStats.pending}"/></div></article></div>
                <div class="col-12 col-sm-6 col-xl-3"><article class="manager-stat-card stat-pending h-100"><div class="stat-top"><span>Kết quả cần chú ý</span><i class="bi bi-exclamation-triangle-fill"></i></div><div class="stat-value"><c:out value="${careStats.exceptions}"/></div><div class="stat-caption">Nhiệm vụ bỏ lỡ hoặc từ chối</div></article></div>
                <div class="col-12 col-sm-6 col-xl-3"><article class="manager-stat-card stat-locked h-100"><div class="stat-top"><span>Ghi nhận sức khỏe</span><i class="bi bi-heart-pulse-fill"></i></div><div class="stat-value"><c:out value="${healthStats.total}"/></div><div class="stat-caption">Bất thường: <c:out value="${healthStats.abnormal}"/></div></article></div>
            </div>

            <div class="row g-3 mt-1">
                <div class="col-12 col-xl-6"><section class="dashboard-panel h-100" aria-labelledby="workload-title">
                    <div class="section-heading"><div><h3 id="workload-title" class="h6 fw-bold mb-1">Tải công việc theo nhân viên</h3><p class="small text-muted mb-0">Tối đa 10 nhân viên có nhiều nhiệm vụ nhất trong tháng.</p></div><i class="bi bi-person-workspace text-success fs-4"></i></div>
                    <c:choose><c:when test="${empty workload}"><p class="text-muted mb-0 mt-3">Chưa có nhiệm vụ chăm sóc trong tháng này.</p></c:when><c:otherwise>
                        <div class="table-responsive mt-3"><table class="table table-sm align-middle"><thead><tr><th>Nhân viên</th><th>Vai trò</th><th>Nhiệm vụ</th><th>Hoàn thành</th><th>Kết quả cần chú ý</th></tr></thead><tbody>
                            <c:forEach items="${workload}" var="person"><tr><td><c:out value="${person.staffName}"/></td><td><c:out value="${person.roleName}"/></td><td><c:out value="${person.assigned}"/></td><td><c:out value="${person.done}"/> (<fmt:formatNumber value="${person.completionPercent}" maxFractionDigits="1"/>%)</td><td><c:out value="${person.exceptions}"/></td></tr></c:forEach>
                        </tbody></table></div>
                    </c:otherwise></c:choose>
                </section></div>
                <div class="col-12 col-xl-6"><section class="dashboard-panel h-100" aria-labelledby="trend-title">
                    <div class="section-heading"><div><h3 id="trend-title" class="h6 fw-bold mb-1">Xu hướng sáu tháng</h3><p class="small text-muted mb-0">Nhiệm vụ chăm sóc và ghi nhận sức khỏe.</p></div><i class="bi bi-calendar3 text-success fs-4"></i></div>
                    <div class="table-responsive mt-3"><table class="table table-sm align-middle"><thead><tr><th>Tháng</th><th>Nhiệm vụ</th><th>Hoàn thành</th><th>Ghi nhận sức khỏe</th><th>Bất thường</th></tr></thead><tbody>
                        <c:forEach items="${trend}" var="month"><tr><td><c:out value="${month.monthKey}"/></td><td><c:out value="${month.totalTasks}"/></td><td><c:out value="${month.doneTasks}"/> (<fmt:formatNumber value="${month.completionPercent}" maxFractionDigits="1"/>%)</td><td><c:out value="${month.healthRecords}"/></td><td><c:out value="${month.abnormalRecords}"/></td></tr></c:forEach>
                    </tbody></table></div>
                </section></div>
            </div>
            <div class="alert alert-light border mt-3 mb-0"><i class="bi bi-info-circle me-2"></i>Thống kê thuốc chưa khả dụng vì schema MySQL hiện tại chưa có bảng lưu thuốc hoặc y lệnh thuốc. Nhiệm vụ loại thuốc cũng chưa được ghi nhận riêng trong dữ liệu `care_task`.</div>
        </section>
    </main>
</div>
<script>
    function filterManagerStaff() {
        const query = document.getElementById('staffSearch').value.trim().toLocaleLowerCase();
        document.querySelectorAll('#managerStaffTable .manager-staff-row').forEach(function (row) {
            row.hidden = !row.textContent.toLocaleLowerCase().includes(query);
        });
    }
</script>
<jsp:include page="/views/common/footer.jsp" />
