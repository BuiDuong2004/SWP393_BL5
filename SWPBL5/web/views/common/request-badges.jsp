<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
    <c:when test="${param.kind == 'type'}">
        <c:choose>
            <c:when test="${param.value == 'ADMISSION'}"><span class="badge bg-primary-subtle text-primary">Xin tiếp nhận</span></c:when>
            <c:when test="${param.value == 'CARE_REQUEST'}"><span class="badge bg-info-subtle text-info-emphasis">Yêu cầu chăm sóc</span></c:when>
            <c:when test="${param.value == 'QUESTION'}"><span class="badge bg-secondary-subtle text-secondary-emphasis">Câu hỏi</span></c:when>
            <c:when test="${param.value == 'BEHAVIOR_CHANGE'}"><span class="badge bg-warning-subtle text-warning-emphasis">Thay đổi hành vi</span></c:when>
            <c:otherwise><span class="badge bg-light text-dark"><c:out value="${param.value}" /></span></c:otherwise>
        </c:choose>
    </c:when>
    <c:when test="${param.kind == 'status'}">
        <c:choose>
            <c:when test="${param.value == 'SUBMITTED'}"><span class="badge bg-secondary-subtle text-secondary-emphasis">Mới gửi</span></c:when>
            <c:when test="${param.value == 'RECEIVED'}"><span class="badge bg-info-subtle text-info-emphasis">Đã tiếp nhận</span></c:when>
            <c:when test="${param.value == 'ASSESSING'}"><span class="badge bg-warning-subtle text-warning-emphasis">Đang đánh giá</span></c:when>
            <c:when test="${param.value == 'IN_PROGRESS'}"><span class="badge bg-primary-subtle text-primary">Đang xử lý</span></c:when>
            <c:when test="${param.value == 'ACCEPTED'}"><span class="badge bg-success-subtle text-success">Đã chấp nhận</span></c:when>
            <c:when test="${param.value == 'RESOLVED'}"><span class="badge bg-success-subtle text-success">Đã phản hồi</span></c:when>
            <c:when test="${param.value == 'REJECTED'}"><span class="badge bg-danger">Từ chối</span></c:when>
            <c:when test="${param.value == 'CLOSED'}"><span class="badge bg-dark-subtle text-dark">Đã đóng</span></c:when>
            <c:otherwise><span class="badge bg-light text-dark"><c:out value="${param.value}" /></span></c:otherwise>
        </c:choose>
    </c:when>
</c:choose>
