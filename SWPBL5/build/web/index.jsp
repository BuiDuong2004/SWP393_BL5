<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Trang chủ" />
    <jsp:param name="bodyClass" value="dscc-public-home" />
    <jsp:param name="hideMenu" value="true" />
</jsp:include>

<main class="dscc-home-main">
    <section class="dscc-home-hero">
        <div class="container py-5">
            <div class="row align-items-center g-5 py-lg-4">
                <div class="col-lg-7">
                    <span class="dscc-home-eyebrow"><i class="bi bi-heart-pulse-fill me-2"></i>CHĂM SÓC SA SÚT TRÍ TUỆ</span>
                    <h1 class="dscc-home-title mt-3">Chăm sóc tận tâm,<br><span>kết nối trọn vẹn.</span></h1>
                    <p class="dscc-home-lead mt-3">
                        DSCC Care Center hỗ trợ đội ngũ trung tâm phối hợp chăm sóc y tế, sinh hoạt hằng ngày
                        và kết nối gia đình trên cùng một nền tảng.
                    </p>
                    <div class="d-flex flex-wrap gap-2 mt-4">
                        <c:choose>
                            <c:when test="${not empty sessionScope.currentUser}">
                                <c:choose>
                                    <c:when test="${sessionScope.currentUser.roleName == 'ADMIN'}">
                                        <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-bm-primary btn-lg">
                                            <i class="bi bi-grid-1x2-fill me-2"></i>Vào trang quản trị
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <a href="${pageContext.request.contextPath}/home" class="btn btn-bm-primary btn-lg">
                                            <i class="bi bi-grid-1x2-fill me-2"></i>Vào không gian làm việc
                                        </a>
                                    </c:otherwise>
                                </c:choose>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/login" class="btn btn-bm-primary btn-lg">
                                    <i class="bi bi-box-arrow-in-right me-2"></i>Đăng nhập
                                </a>
                                <a href="${pageContext.request.contextPath}/register" class="btn btn-outline-bm-green btn-lg">
                                    Đăng ký tài khoản
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="dscc-home-caption mt-4">
                        <i class="bi bi-shield-check me-2"></i>Thông tin được tổ chức theo vai trò và quy trình chăm sóc.
                    </div>
                </div>
                <div class="col-lg-5">
                    <div class="dscc-home-visual">
                        <div class="dscc-home-orbit dscc-home-orbit-one"></div>
                        <div class="dscc-home-orbit dscc-home-orbit-two"></div>
                        <div class="dscc-home-visual-mark"><i class="bi bi-hospital-fill"></i></div>
                        <div class="dscc-home-visual-card">
                            <span class="dscc-home-card-icon"><i class="bi bi-people-fill"></i></span>
                            <div>
                                <strong>Chăm sóc phối hợp</strong>
                                <span>Y tế · Sinh hoạt · Gia đình</span>
                            </div>
                            <i class="bi bi-check-circle-fill text-success ms-auto"></i>
                        </div>
                        <div class="dscc-home-visual-note">
                            <i class="bi bi-leaf-fill me-2"></i>Lấy người bệnh làm trung tâm
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <section class="container dscc-home-features py-5" id="dich-vu">
        <div class="text-center mb-4 mb-lg-5">
            <span class="dscc-home-section-label">MỘT NỀN TẢNG CHĂM SÓC</span>
            <h2 class="dscc-home-section-title mt-2">Đồng hành trong từng bước chăm sóc</h2>
            <p class="text-muted mb-0">Kết nối thông tin để đội ngũ và gia đình cùng theo sát nhu cầu của người bệnh.</p>
        </div>
        <div class="row g-3 g-lg-4">
            <div class="col-md-4">
                <article class="dscc-home-feature-card h-100">
                    <span class="dscc-home-feature-icon"><i class="bi bi-clipboard2-pulse-fill"></i></span>
                    <h3>Kế hoạch cá nhân</h3>
                    <p class="mb-0">Sắp xếp hoạt động và chăm sóc dựa trên hồ sơ, thói quen và nhu cầu riêng.</p>
                </article>
            </div>
            <div class="col-md-4">
                <article class="dscc-home-feature-card h-100">
                    <span class="dscc-home-feature-icon teal"><i class="bi bi-shield-check"></i></span>
                    <h3>An toàn mỗi ngày</h3>
                    <p class="mb-0">Ghi nhận tình trạng, theo dõi nguy cơ và phối hợp xử lý sự cố kịp thời.</p>
                </article>
            </div>
            <div class="col-md-4">
                <article class="dscc-home-feature-card h-100">
                    <span class="dscc-home-feature-icon gold"><i class="bi bi-chat-heart-fill"></i></span>
                    <h3>Kết nối gia đình</h3>
                    <p class="mb-0">Theo dõi nhật ký chăm sóc và gửi yêu cầu hỗ trợ đến trung tâm.</p>
                </article>
            </div>
        </div>
    </section>

    <section class="dscc-home-bottom">
        <div class="container d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3 py-4">
            <div>
                <h2 class="h5 fw-bold mb-1">Cùng xây dựng hành trình chăm sóc an tâm hơn</h2>
                <p class="mb-0 text-muted">Đăng nhập để tiếp tục công việc hoặc gửi yêu cầu tham gia hệ thống.</p>
            </div>
            <a href="${pageContext.request.contextPath}/login" class="btn btn-bm-primary">
                Bắt đầu <i class="bi bi-arrow-right ms-1"></i>
            </a>
        </div>
    </section>
</main>

<jsp:include page="/views/common/footer.jsp" />
