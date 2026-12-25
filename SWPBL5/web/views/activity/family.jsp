<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/views/common/header.jsp">
<jsp:param name="pageTitle" value="${pageTitle}" />
</jsp:include>
<link href="${pageContext.request.contextPath}/assets/css/activity-management.css" rel="stylesheet">
<div class="d-flex dscc-layout">
<jsp:include page="/views/common/sidebar.jsp">
<jsp:param name="activeMenu" value="${activeMenu}" />
</jsp:include>
<main class="flex-grow-1 p-3 p-lg-4 dscc-main bp06">
<div class="f5-heading">
<div>
<div class="f5-eyebrow">ELDERLINK / HOẠT ĐỘNG &amp; AN TOÀN</div>
<h1 class="h3 fw-bold">
<c:out value="${pageTitle}" />
</h1>
</div>
<a class="btn btn-outline-success" href="${pageContext.request.contextPath}/activities/notifications">
<i class="bi bi-bell">
</i> Thông báo</a>
</div>
<c:if test="${not empty flash}">
<div role="status" class="alert ${flash.startsWith('Không') ? 'alert-warning' : 'alert-success'}">
<c:out value="${flash}"/>
</div>
</c:if>
<form method="get" action="${base}" class="f5-month">
<label class="form-label">Tháng <input type="month" name="month" class="form-control" value="${month}" required>
</label>
<button class="btn btn-bm-primary">Xem tháng</button>
</form>
<section class="card-medical f5-panel">
<h2 class="h5">Ảnh đã được duyệt chia sẻ</h2>
<c:if test="${empty photos}">
<p class="text-muted">Không có ảnh được phép chia sẻ trong tháng này.</p>
</c:if>
<div class="f5-gallery">
<c:forEach var="im" items="${photos}">
<article class="f5-photo">
<img alt="Ảnh người thân tham gia hoạt động" loading="lazy" src="${pageContext.request.contextPath}/activities/file?kind=photo&amp;id=${im.id}">
<h3 class="h6">
<c:out value="${im.full_name}"/>
</h3>
<p>
<c:out value="${im.title}"/> · <c:out value="${im.start_time}"/>
</p>
<p>
<c:out value="${im.caption}"/>
</p>
</article>
</c:forEach>
</div>
</section>
</main>
</div>
<jsp:include page="/views/common/footer.jsp" />
