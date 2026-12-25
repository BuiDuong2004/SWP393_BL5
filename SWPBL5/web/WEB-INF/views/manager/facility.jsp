<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Khai báo đường dẫn gốc và bảng ánh xạ mã enum sang nhãn tiếng Việt dùng chung cho các view con --%>
<c:set var="isAdminFacility" value="${facilityMode == 'ADMIN'}" />
<c:set var="base" value="${pageContext.request.contextPath}${not empty facilityBasePath ? facilityBasePath : '/manager/facility'}" />
<c:set var="roomTypes" value="${{'PATIENT_ROOM':'Phòng chăm sóc','MEDICAL':'Phòng y tế','REHAB':'Phục hồi chức năng','ACTIVITY':'Sinh hoạt','DINING':'Phòng ăn','OTHER':'Khác'}}" />
<c:set var="roomStatuses" value="${{'ACTIVE':'Hoạt động','MAINTENANCE':'Bảo trì','CLOSED':'Đã đóng'}}" />
<c:set var="bedStatuses" value="${{'AVAILABLE':'Trống','OCCUPIED':'Đang sử dụng','RESERVED':'Đã giữ chỗ','MAINTENANCE':'Bảo trì'}}" />

<%-- Nạp header chung và CSS riêng của module Phòng & Giường --%>
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="${isAdminFacility ? 'Cấu hình phòng và giường' : 'Tổng quan phòng chăm sóc và giường'}" /></jsp:include>
<link href="${pageContext.request.contextPath}/assets/css/facility.css" rel="stylesheet">
<div class="d-flex dscc-layout">
    <%-- Sidebar điều hướng bên trái (đánh dấu active đúng vai trò ADMIN hoặc MANAGER) --%>
    <jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="${isAdminFacility ? 'admin-facility' : 'manager-facility'}" /></jsp:include>

    <%-- data-reopen-modal: tên modal bị lỗi từ POST trước đó để facility.js tự mở lại kèm dữ liệu đã nhập --%>
    <main class="flex-grow-1 p-3 p-lg-4 dscc-main facility-workspace" data-reopen-modal="<c:out value='${facilityModal}' />">
        <%-- Thanh breadcrumb điều hướng theo màn hình hiện tại --%>
        <nav aria-label="Đường dẫn" class="mb-3"><ol class="breadcrumb small mb-0">
            <li class="breadcrumb-item"><a href="${base}">Phòng &amp; giường</a></li>
            <c:if test="${not empty selectedRoom}"><li class="breadcrumb-item"><a href="${base}?view=room&amp;roomId=${selectedRoom.id}"><c:out value="${selectedRoom.roomCode}" /></a></li></c:if>
            <c:if test="${facilityView == 'history'}"><li class="breadcrumb-item active" aria-current="page">Lịch sử phân công</li></c:if>
        </ol></nav>

        <%-- Hiển thị thông báo flash (thành công hoặc lỗi) nhận từ FacilityController --%>
        <c:if test="${not empty facilitySuccess}"><div class="alert alert-success" role="status"><i class="bi bi-check-circle me-2"></i><c:out value="${facilitySuccess}" /></div></c:if>
        <c:if test="${not empty facilityError}"><div class="alert alert-danger" role="alert"><c:out value="${facilityError}" /></div></c:if>

        <%-- Chỉ render nội dung khi dữ liệu từ FacilityService đã tải thành công --%>
        <c:if test="${facilityLoaded}">
            <%-- Chọn màn hình hiển thị theo tham số facilityView: room (chi tiết phòng), history (lịch sử), hoặc rooms (tổng quan) --%>
            <c:choose>
                <c:when test="${facilityView == 'room'}"><%@ include file="facility-room.jspf" %></c:when>
                <c:when test="${facilityView == 'history'}"><%@ include file="facility-history.jspf" %></c:when>
                <c:otherwise><%@ include file="facility-rooms.jspf" %></c:otherwise>
            </c:choose>
        </c:if>
    </main>
</div>
<%-- Đặt popup trực tiếp trong body, cùng cấp với lớp nền mờ do Bootstrap tạo. --%>
<c:if test="${facilityLoaded}">
    <%@ include file="facility-modals.jspf" %>
</c:if>
<%-- Nạp JS xử lý tương tác client (tìm kiếm phòng, lọc giường theo phòng, mở lại modal lỗi) và footer chung --%>
<script src="${pageContext.request.contextPath}/assets/js/facility.js?v=2" defer></script>
<jsp:include page="/views/common/footer.jsp" />
