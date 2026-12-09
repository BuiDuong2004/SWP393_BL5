<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}/manager/facility" />
<c:set var="roomTypes" value="${{'PATIENT_ROOM':'Phòng bệnh','MEDICAL':'Phòng y tế','REHAB':'Phục hồi chức năng','ACTIVITY':'Sinh hoạt','DINING':'Phòng ăn','OTHER':'Khác'}}" />
<c:set var="roomStatuses" value="${{'ACTIVE':'Hoạt động','MAINTENANCE':'Bảo trì','CLOSED':'Đã đóng'}}" />
<c:set var="bedStatuses" value="${{'AVAILABLE':'Trống','OCCUPIED':'Đang sử dụng','MAINTENANCE':'Bảo trì'}}" />
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Quản lý phòng và giường" /></jsp:include>
<link href="${pageContext.request.contextPath}/assets/css/facility.css" rel="stylesheet">
<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="manager-facility" /></jsp:include>
    <main class="flex-grow-1 p-3 p-lg-4 dscc-main facility-workspace" data-reopen-modal="<c:out value='${facilityModal}' />">
        <nav aria-label="Đường dẫn" class="mb-3"><ol class="breadcrumb small mb-0">
            <li class="breadcrumb-item"><a href="${base}">Phòng &amp; giường</a></li>
            <c:if test="${not empty selectedRoom}"><li class="breadcrumb-item"><a href="${base}?view=room&amp;roomId=${selectedRoom.id}"><c:out value="${selectedRoom.roomCode}" /></a></li></c:if>
            <c:if test="${facilityView == 'history'}"><li class="breadcrumb-item active" aria-current="page">Lịch sử phân công</li></c:if>
        </ol></nav>
        <c:if test="${not empty facilitySuccess}"><div class="alert alert-success" role="status"><i class="bi bi-check-circle me-2"></i><c:out value="${facilitySuccess}" /></div></c:if>
        <c:if test="${not empty facilityError}"><div class="alert alert-danger" role="alert"><c:out value="${facilityError}" /></div></c:if>
        <c:if test="${facilityLoaded}">
            <c:choose>
                <c:when test="${facilityView == 'room'}"><%@ include file="facility-room.jspf" %></c:when>
                <c:when test="${facilityView == 'history'}"><%@ include file="facility-history.jspf" %></c:when>
                <c:otherwise><%@ include file="facility-rooms.jspf" %></c:otherwise>
            </c:choose>
            <%@ include file="facility-modals.jspf" %>
        </c:if>
    </main>
</div>
<script src="${pageContext.request.contextPath}/assets/js/facility.js" defer></script>
<jsp:include page="/views/common/footer.jsp" />
