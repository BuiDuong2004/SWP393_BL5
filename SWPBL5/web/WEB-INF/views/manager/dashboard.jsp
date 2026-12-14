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
                <p class="text-muted mb-0">Theo dõi tài khoản và mức sử dụng khu phòng bệnh.</p>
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
    </main>
</div>
<jsp:include page="/views/common/footer.jsp" />
