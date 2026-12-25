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
<section class="card-medical f5-panel">
<h2 class="h5">Thông báo của tôi</h2>
<c:if test="${empty notifications}">
<p class="text-muted">Không có thông báo.</p>
</c:if>
<c:forEach var="n" items="${notifications}">
<article class="f5-subpanel">
<h3 class="h6">
<c:out value="${n.title}"/>
</h3>
<p>
<c:out value="${n.content}"/>
</p>
<small>
<c:out value="${n.created_at}"/> · <c:out value="${n.notif_type}"/>
</small>
<c:if test="${not n.is_read}">
<form method="post" action="${base}" class="f5-form">
<input type="hidden" name="csrf" value="${csrf}">
<input type="hidden" name="month" value="${month}">
<input type="hidden" name="action" value="readNotification">
<input type="hidden" name="notification" value="${n.id}">
<button type="submit" class="btn btn-outline-success btn-sm">Đánh dấu đã đọc</button>
</form>
</c:if>
</article>
</c:forEach>
</section>
</main>
</div>
<jsp:include page="/views/common/footer.jsp" />
