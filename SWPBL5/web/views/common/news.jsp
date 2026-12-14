<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Tin tức" /><jsp:param name="bodyClass" value="dscc-public-home" /><jsp:param name="hideMenu" value="true" /></jsp:include>
<%@ include file="public-nav.jspf" %>
<main class="public-inner-page news-page">
    <section class="news-page-heading"><div class="container"><span class="home-section-kicker">GÓC CHIA SẺ DSCC</span><h1 class="home-section-title mt-2">Tin tức &amp; câu chuyện</h1><p class="home-copy mb-0">Kiến thức chăm sóc người cao tuổi, hoạt động tại trung tâm và chia sẻ từ đội ngũ.</p></div></section>
    <section class="container news-list-section">
        <c:if test="${not empty newsError}"><div class="alert alert-warning"><c:out value="${newsError}" /></div></c:if>
        <c:choose>
            <c:when test="${not empty post}"><article class="news-article"><a class="home-text-link" href="${pageContext.request.contextPath}/news"><i class="bi bi-arrow-left"></i> Tất cả tin tức</a><img class="news-article-image mt-3" src="${pageContext.request.contextPath}/news/image?id=${post.id}" alt="Ảnh bài viết"><div class="news-article-copy"><div class="home-news-meta"><fmt:formatDate value="${post.publishedAt}" pattern="dd/MM/yyyy" /> · <c:out value="${post.authorName}" /></div><h1><c:out value="${post.title}" /></h1><p class="news-article-summary"><c:out value="${post.summary}" /></p><div class="news-article-content"><c:out value="${post.content}" /></div></div></article></c:when>
            <c:when test="${not empty newsList}"><div class="row g-4"><c:forEach var="post" items="${newsList}"><div class="col-md-6 col-lg-4"><article class="home-news-card h-100"><a href="${pageContext.request.contextPath}/news?id=${post.id}"><img src="${pageContext.request.contextPath}/news/image?id=${post.id}" alt="Ảnh bài viết"><div class="home-news-body"><span class="home-news-meta"><fmt:formatDate value="${post.publishedAt}" pattern="dd/MM/yyyy" /> · <c:out value="${post.authorName}" /></span><h2><c:out value="${post.title}" /></h2><p><c:out value="${post.summary}" /></p><span class="home-text-link">Đọc bài viết <i class="bi bi-arrow-right"></i></span></div></a></article></div></c:forEach></div></c:when>
            <c:otherwise><div class="home-news-empty"><i class="bi bi-journal-richtext"></i><div><strong>Chưa có bài viết được xuất bản.</strong><p class="mb-0">Các bài chia sẻ sẽ xuất hiện tại đây sau khi Manager duyệt.</p></div></div></c:otherwise>
        </c:choose>
    </section>
</main>
<jsp:include page="/views/common/footer.jsp" />
