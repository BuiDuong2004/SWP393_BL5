<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Trang chủ" />
    <jsp:param name="bodyClass" value="dscc-public-home" />
    <jsp:param name="hideMenu" value="true" />
</jsp:include>
<%@ include file="public-nav.jspf" %>

<main class="dscc-home-main">
    <section class="home-carousel" aria-label="Giới thiệu DSCC Care Center">
        <div id="dsccHomeCarousel" class="carousel slide carousel-fade" data-bs-ride="carousel" data-bs-interval="5600" data-bs-pause="hover">
            <div class="carousel-indicators">
                <button type="button" data-bs-target="#dsccHomeCarousel" data-bs-slide-to="0" class="active" aria-current="true" aria-label="Không gian chăm sóc"></button>
                <button type="button" data-bs-target="#dsccHomeCarousel" data-bs-slide-to="1" aria-label="Hoạt động mỗi ngày"></button>
                <button type="button" data-bs-target="#dsccHomeCarousel" data-bs-slide-to="2" aria-label="Đồng hành cùng gia đình"></button>
            </div>
            <div class="carousel-inner">
                <div class="carousel-item active">
                    <img src="${pageContext.request.contextPath}/assets/img/senior-care-garden.jpg" class="home-slide-image" alt="Người cao tuổi thư giãn trong khu vườn xanh">
                    <div class="home-slide-shade"></div><div class="container home-slide-content">
                        <span class="home-kicker">DSCC CARE CENTER · CHĂM SÓC SA SÚT TRÍ TUỆ</span>
                        <h1>Chăm sóc tận tâm,<br><span>kết nối trọn vẹn.</span></h1>
                        <p>Không gian an toàn, đội ngũ tận tình và gia đình luôn được đồng hành trong từng bước chăm sóc.</p>
                        <a class="btn btn-home-primary" href="${pageContext.request.contextPath}/about">Tìm hiểu về chúng tôi <i class="bi bi-arrow-right ms-2"></i></a>
                    </div>
                </div>
                <div class="carousel-item">
                    <img src="${pageContext.request.contextPath}/assets/img/senior-care-activity.jpg" class="home-slide-image" alt="Hoạt động chăm sóc và tương tác dành cho người cao tuổi">
                    <div class="home-slide-shade"></div><div class="container home-slide-content">
                        <span class="home-kicker">MỖI NGÀY ĐỀU CÓ Ý NGHĨA</span>
                        <h2>Chăm sóc từ những<br><span>điều gần gũi nhất.</span></h2>
                        <p>Hoạt động phù hợp, chăm sóc cá nhân và theo dõi sức khỏe được phối hợp xuyên suốt.</p>
                        <a class="btn btn-home-primary" href="#gioi-thieu">Khám phá cách chăm sóc <i class="bi bi-arrow-right ms-2"></i></a>
                    </div>
                </div>
                <div class="carousel-item">
                    <img src="${pageContext.request.contextPath}/assets/img/senior-family-visit.jpg" class="home-slide-image" alt="Gia đình dành thời gian bên người thân lớn tuổi">
                    <div class="home-slide-shade"></div><div class="container home-slide-content">
                        <span class="home-kicker">GIA ĐÌNH LÀ MỘT PHẦN CỦA HÀNH TRÌNH</span>
                        <h2>Gắn kết gia đình,<br><span>an tâm chăm sóc.</span></h2>
                        <p>Cùng chia sẻ thông tin để mỗi người thân đều được chăm sóc chu đáo và nhất quán.</p>
                        <a class="btn btn-home-primary" href="${pageContext.request.contextPath}/register">Kết nối cùng DSCC <i class="bi bi-arrow-right ms-2"></i></a>
                    </div>
                </div>
            </div>
            <button class="carousel-control-prev" type="button" data-bs-target="#dsccHomeCarousel" data-bs-slide="prev" aria-label="Ảnh trước"><span class="carousel-control-prev-icon"></span></button>
            <button class="carousel-control-next" type="button" data-bs-target="#dsccHomeCarousel" data-bs-slide="next" aria-label="Ảnh tiếp theo"><span class="carousel-control-next-icon"></span></button>
        </div>
        <div class="container home-promise-strip">
            <div><i class="bi bi-heart-pulse"></i><span><strong>Chăm sóc cá nhân</strong><small>Theo nhu cầu từng người</small></span></div>
            <div><i class="bi bi-people"></i><span><strong>Đội ngũ phối hợp</strong><small>Y tế và chăm sóc hằng ngày</small></span></div>
            <div><i class="bi bi-shield-check"></i><span><strong>An toàn, tôn trọng</strong><small>Lấy người bệnh làm trung tâm</small></span></div>
            <div><i class="bi bi-chat-heart"></i><span><strong>Kết nối gia đình</strong><small>Đồng hành trong quá trình chăm sóc</small></span></div>
        </div>
    </section>

    <section class="container home-about-section" id="gioi-thieu">
        <div class="row align-items-center g-5">
            <div class="col-lg-6">
                <div class="home-photo-mosaic">
                    <img class="mosaic-main" src="${pageContext.request.contextPath}/assets/img/duonglao_1.jpg" alt="Không gian sinh hoạt tại trung tâm">
                    <img class="mosaic-small" src="${pageContext.request.contextPath}/assets/img/duonglao_3.jpg" alt="Khu vực chăm sóc người cao tuổi">
                    <div class="mosaic-note"><i class="bi bi-flower1"></i><span>Một nơi an tâm<br>để gọi là nhà</span></div>
                </div>
            </div>
            <div class="col-lg-6">
                <span class="home-section-kicker">VỀ DSCC CARE CENTER</span>
                <h2 class="home-section-title">Chăm sóc bằng chuyên môn,<br><span>đồng hành bằng sự thấu hiểu.</span></h2>
                <p class="home-copy">DSCC là nền tảng hỗ trợ trung tâm chăm sóc người cao tuổi và người sa sút trí tuệ. Chúng tôi kết nối gia đình với đội ngũ y tế và chăm sóc, giúp thông tin, kế hoạch và hoạt động chăm sóc được theo dõi nhất quán.</p>
                <p class="home-copy">Mỗi người có câu chuyện, thói quen và nhu cầu riêng. Vì vậy, sự an toàn luôn đi cùng lòng tôn trọng, giao tiếp nhẹ nhàng và những hoạt động phù hợp.</p>
                <a href="${pageContext.request.contextPath}/about" class="home-text-link">Tìm hiểu thêm về DSCC <i class="bi bi-arrow-right"></i></a>
            </div>
        </div>
    </section>

    <section class="home-care-band">
        <div class="container py-5">
            <div class="text-center mb-4 mb-lg-5"><span class="home-section-kicker">ĐIỀU CHÚNG TÔI QUAN TÂM</span><h2 class="home-section-title mt-2">Một hành trình chăm sóc trọn vẹn</h2></div>
            <div class="row g-3 g-lg-4">
                <div class="col-md-4"><article class="home-care-card"><span><i class="bi bi-clipboard2-pulse"></i></span><h3>Theo dõi sức khỏe</h3><p>Hồ sơ và đánh giá được đội ngũ chuyên môn cập nhật để hỗ trợ chăm sóc phù hợp.</p></article></div>
                <div class="col-md-4"><article class="home-care-card"><span class="warm"><i class="bi bi-sun"></i></span><h3>Sinh hoạt có ý nghĩa</h3><p>Hoạt động nhẹ nhàng giúp duy trì kết nối, thói quen và cảm giác thân thuộc.</p></article></div>
                <div class="col-md-4"><article class="home-care-card"><span class="soft"><i class="bi bi-chat-dots"></i></span><h3>Gia đình đồng hành</h3><p>Người thân có thể gửi yêu cầu, trao đổi và theo dõi thông tin chăm sóc.</p></article></div>
            </div>
        </div>
    </section>

    <section class="container home-doctors-section" id="doi-ngu">
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
            <div><span class="home-section-kicker">ĐỘI NGŨ CHUYÊN MÔN</span><h2 class="home-section-title mt-2 mb-1">Đồng hành trong chăm sóc</h2><p class="home-copy mb-0">Đội ngũ y tế và chăm sóc phối hợp để hỗ trợ người cao tuổi mỗi ngày.</p></div>
            <a class="home-outline-link" href="${pageContext.request.contextPath}/about#doi-ngu">Tìm hiểu đội ngũ</a>
        </div>
        <div class="row g-3 g-lg-4">
            <div class="col-6 col-lg-3"><article class="home-doctor-card"><img src="${pageContext.request.contextPath}/assets/img/bac_si1.jpg" alt="Bác sĩ của DSCC Care Center"><div><strong>Bác sĩ chuyên môn</strong><span>Đánh giá và tư vấn sức khỏe</span></div></article></div>
            <div class="col-6 col-lg-3"><article class="home-doctor-card"><img src="${pageContext.request.contextPath}/assets/img/bac_si2.jpg" alt="Bác sĩ đồng hành cùng người bệnh"><div><strong>Chăm sóc y khoa</strong><span>Theo dõi tình trạng mỗi ngày</span></div></article></div>
            <div class="col-6 col-lg-3"><article class="home-doctor-card"><img src="${pageContext.request.contextPath}/assets/img/bac_si3.jpg" alt="Đội ngũ bác sĩ tư vấn"><div><strong>Tư vấn gia đình</strong><span>Chia sẻ kiến thức chăm sóc</span></div></article></div>
            <div class="col-6 col-lg-3"><article class="home-doctor-card"><img src="${pageContext.request.contextPath}/assets/img/bacsi_4.jpg" alt="Bác sĩ hỗ trợ chăm sóc sức khỏe"><div><strong>Đội ngũ tận tâm</strong><span>Tôn trọng sự khác biệt cá nhân</span></div></article></div>
        </div>
    </section>

    <section class="home-news-band" id="tin-tuc">
        <div class="container py-5">
            <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4"><div><span class="home-section-kicker">GÓC CHIA SẺ</span><h2 class="home-section-title mt-2 mb-1">Tin tức &amp; câu chuyện</h2><p class="home-copy mb-0">Kiến thức chăm sóc và những khoảnh khắc từ đội ngũ DSCC.</p></div><a class="home-text-link" href="${pageContext.request.contextPath}/news">Xem tất cả tin tức <i class="bi bi-arrow-right"></i></a></div>
            <c:choose>
                <c:when test="${not empty latestNews}"><div class="row g-3 g-lg-4"><c:forEach var="post" items="${latestNews}"><div class="col-md-4"><article class="home-news-card h-100"><a href="${pageContext.request.contextPath}/news?id=${post.id}"><img src="${pageContext.request.contextPath}/news/image?id=${post.id}" alt="Ảnh bài viết"><div class="home-news-body"><span class="home-news-meta"><fmt:formatDate value="${post.publishedAt}" pattern="dd/MM/yyyy" /> · <c:out value="${post.authorName}" /></span><h3><c:out value="${post.title}" /></h3><p><c:out value="${post.summary}" /></p><span class="home-text-link">Đọc bài viết <i class="bi bi-arrow-right"></i></span></div></a></article></div></c:forEach></div></c:when>
                <c:otherwise><div class="home-news-empty"><i class="bi bi-journal-richtext"></i><div><strong>Chúng tôi đang chuẩn bị những bài chia sẻ đầu tiên.</strong><p class="mb-0">Tin mới sẽ xuất hiện tại đây sau khi được đội ngũ biên tập duyệt.</p></div></div></c:otherwise>
            </c:choose>
        </div>
    </section>
    <section class="container home-join-banner"><div><span class="home-section-kicker">KẾT NỐI VỚI DSCC</span><h2>Cùng tạo nên hành trình chăm sóc an tâm.</h2><p>Gia đình có thể đăng ký để kết nối với trung tâm và theo dõi thông tin người thân.</p></div><a href="${pageContext.request.contextPath}/register" class="btn btn-home-primary">Đăng ký người nhà <i class="bi bi-arrow-right ms-2"></i></a></section>
</main>
<jsp:include page="/views/common/footer.jsp" />
