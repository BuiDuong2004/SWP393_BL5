<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="userRole" value="${sessionScope.currentUser.roleName}" />

<aside class="offcanvas-lg offcanvas-start dscc-sidebar" tabindex="-1" id="dsccSidebar" aria-labelledby="dsccSidebarLabel">
    <div class="offcanvas-header border-bottom">
        <h6 class="offcanvas-title fw-bold text-primary" id="dsccSidebarLabel">
            <i class="bi bi-hospital-fill me-2"></i>DSCC MENU
        </h6>
        <button type="button" class="btn-close" data-bs-dismiss="offcanvas" data-bs-target="#dsccSidebar" aria-label="Đóng"></button>
    </div>

    <div class="offcanvas-body d-flex flex-column justify-content-between p-0 w-100">
        <div class="py-2">
            <c:choose>
                <%-- 1. ADMIN (BP01 - Account & Access) --%>
                <c:when test="${userRole == 'ADMIN'}">
                    <div class="dscc-sidebar-section">Quản trị hệ thống</div>
                    <ul class="dscc-sidebar-nav">
                        <li>
                            <a href="${pageContext.request.contextPath}/admin/users"
                               class="dscc-sidebar-link ${param.activeMenu == 'admin-users' ? 'active' : ''}">
                                <i class="bi bi-people-fill"></i>
                                <span>Quản lý tài khoản</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/admin/facility"
                               class="dscc-sidebar-link ${param.activeMenu == 'admin-facility' ? 'active' : ''}">
                                <i class="bi bi-building-gear"></i>
                                <span>Cấu hình phòng &amp; giường</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/admin/security-audit"
                               class="dscc-sidebar-link ${param.activeMenu == 'admin-security-audit' ? 'active' : ''}">
                                <i class="bi bi-shield-check"></i>
                                <span>Security &amp; Audit</span>
                            </a>
                        </li>
                    </ul>
                </c:when>

                <%-- 2. MANAGER (BP02, BP06, BP07, BP08, BP09, BP10, BP11) --%>
                <c:when test="${userRole == 'MANAGER'}">
                    <div class="dscc-sidebar-section">Điều hành trung tâm</div>
                    <ul class="dscc-sidebar-nav">
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/dashboard"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-dashboard' ? 'active' : ''}">
                                <i class="bi bi-speedometer2"></i>
                                <span>Dashboard vận hành</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/admission"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-admission' ? 'active' : ''}">
                                <i class="bi bi-person-plus-fill"></i>
                                <span>Tiếp nhận bệnh nhân</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/patients"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-patients' ? 'active' : ''}">
                                <i class="bi bi-person-lines-fill"></i>
                                <span>Hồ sơ bệnh nhân</span>
                            </a>
                        </li>
                                                <li>
                            <a href="${pageContext.request.contextPath}/manager/activities"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-activities' ? 'active' : ''}">
                                <i class="bi bi-puzzle-fill"></i>
                                <span>Kế hoạch hoạt động tháng</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/activities?mode=review"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-f5-review' ? 'active' : ''}">
                                <i class="bi bi-clipboard-check"></i>
                                <span>Duyệt kế hoạch hoạt động</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/activities?mode=finance"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-f5-finance' ? 'active' : ''}">
                                <i class="bi bi-receipt"></i>
                                <span>Ngân sách &amp; hóa đơn</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/activities?mode=report"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-f5-report' ? 'active' : ''}">
                                <i class="bi bi-bar-chart-line"></i>
                                <span>Báo cáo hoạt động tháng</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/task-assign"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-task-assign' ? 'active' : ''}">
                                <i class="bi bi-list-task"></i>
                                <span>Phân công nhiệm vụ</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/doctor/care-history"
                               class="dscc-sidebar-link ${param.activeMenu == 'doctor-care-history' ? 'active' : ''}">
                                <i class="bi bi-clock-history"></i>
                                <span>Lịch sử chăm sóc</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/facility"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-facility' ? 'active' : ''}">
                                <i class="bi bi-building-check"></i>
                                <span>Quản lý phòng &amp; giường</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/activities"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-activities' ? 'active' : ''}">
                                <i class="bi bi-puzzle-fill"></i>
                                <span>Hoạt động nhận thức</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/incidents"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-incidents' ? 'active' : ''}">
                                <i class="bi bi-exclamation-triangle-fill"></i>
                                <span>Điều phối sự cố</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/care-requests"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-requests' ? 'active' : ''}">
                                <i class="bi bi-chat-dots-fill"></i>
                                <span>Yêu cầu gia đình</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/manager/news"
                               class="dscc-sidebar-link ${param.activeMenu == 'manager-news' ? 'active' : ''}">
                                <i class="bi bi-newspaper"></i>
                                <span>Quản lý Tin tức</span>
                            </a>
                        </li>
                    </ul>
                </c:when>

                <%-- 3. DOCTOR (BP03, BP04, BP06, BP07, BP10) --%>
                <c:when test="${userRole == 'DOCTOR'}">
                    <div class="dscc-sidebar-section">Chuyên môn y khoa</div>
                    <ul class="dscc-sidebar-nav">
                        <li>
                            <a href="${pageContext.request.contextPath}/doctor/patients"
                               class="dscc-sidebar-link ${param.activeMenu == 'doctor-patients' ? 'active' : ''}">
                                <i class="bi bi-file-medical-fill"></i>
                                <span>Hồ sơ bệnh án</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/doctor/care-history"
                               class="dscc-sidebar-link ${param.activeMenu == 'doctor-care-history' ? 'active' : ''}">
                                <i class="bi bi-clock-history"></i>
                                <span>Lịch sử chăm sóc</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/doctor/care-plans"
                               class="dscc-sidebar-link ${param.activeMenu == 'doctor-careplan' ? 'active' : ''}">
                                <i class="bi bi-clipboard2-pulse-fill"></i>
                                <span>Kế hoạch chăm sóc</span>
                            </a>
                        </li>
                        <li>
                             <a href="${pageContext.request.contextPath}/manager/task-assign"
                                class="dscc-sidebar-link ${param.activeMenu == 'manager-task-assign' ? 'active' : ''}">
                                 <i class="bi bi-list-task"></i>
                                 <span>Phân công nhiệm vụ</span>
                              </a>
                         </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/doctor/activities"
                               class="dscc-sidebar-link ${param.activeMenu == 'doctor-activities' ? 'active' : ''}">
                                <i class="bi bi-graph-up-arrow"></i>
                                <span>Ghi chú &amp; đánh giá hoạt động</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/doctor/incidents"
                               class="dscc-sidebar-link ${param.activeMenu == 'doctor-incidents' ? 'active' : ''}">
                                <i class="bi bi-shield-exclamation"></i>
                                <span>Cảnh báo sự cố</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/doctor/care-requests"
                               class="dscc-sidebar-link ${param.activeMenu == 'doctor-requests' ? 'active' : ''}">
                                <i class="bi bi-chat-left-heart-fill"></i>
                                <span>Tư vấn gia đình</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/staff/schedule"
                               class="dscc-sidebar-link ${param.activeMenu == 'staff-schedule' ? 'active' : ''}">
                                <i class="bi bi-calendar-week"></i>
                                <span>Lịch trực &amp; Xin đổi ca</span>
                            </a>
                        </li>
                    </ul>
                </c:when>

                <%-- 4. NURSE (BP03, BP04, BP07) --%>
                <c:when test="${userRole == 'NURSE'}">
                    <div class="dscc-sidebar-section">Điều dưỡng y tế</div>
                    <ul class="dscc-sidebar-nav">
                        <li>
                            <a href="${pageContext.request.contextPath}/care/my-tasks"
                               class="dscc-sidebar-link ${param.activeMenu == 'care-my-tasks' ? 'active' : ''}">
                                <i class="bi bi-clipboard2-check-fill"></i>
                                <span>Nhiệm vụ của tôi</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/task-result"
                               class="dscc-sidebar-link ${param.activeMenu == 'care-task-result' ? 'active' : ''}">
                                <i class="bi bi-pencil-square"></i>
                                <span>Ghi nhận kết quả</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/nurse-orders"
                               class="dscc-sidebar-link ${param.activeMenu == 'nurse-orders' ? 'active' : ''}">
                                <i class="bi bi-capsule-pill"></i>
                                <span>Thực hiện y lệnh</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/care-plans"
                               class="dscc-sidebar-link ${param.activeMenu == 'nurse-careplan' ? 'active' : ''}">
                                <i class="bi bi-journal-medical"></i>
                                <span>Lịch chăm sóc y tế</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/incidents"
                               class="dscc-sidebar-link ${param.activeMenu == 'nurse-incidents' ? 'active' : ''}">
                                <i class="bi bi-exclamation-octagon-fill"></i>
                                <span>Báo cáo sự cố</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/staff/schedule"
                               class="dscc-sidebar-link ${param.activeMenu == 'staff-schedule' ? 'active' : ''}">
                                <i class="bi bi-calendar-week"></i>
                                <span>Lịch trực &amp; Xin đổi ca</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/family-requests"
                               class="dscc-sidebar-link ${param.activeMenu == 'care-family-requests' ? 'active' : ''}">
                                <i class="bi bi-chat-left-heart-fill"></i>
                                <span>Yêu cầu gia đình</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/staff/news"
                               class="dscc-sidebar-link ${param.activeMenu == 'staff-news' ? 'active' : ''}">
                                <i class="bi bi-pencil-square"></i>
                                <span>Chia sẻ Tin tức</span>
                            </a>
                        </li>
                    </ul>
                </c:when>

                <%-- 5. CAREGIVER (BP04, BP05, BP06, BP07) --%>
                <c:when test="${userRole == 'CAREGIVER'}">
                    <div class="dscc-sidebar-section">Chăm sóc sinh hoạt</div>
                    <ul class="dscc-sidebar-nav">
                        <li>
                            <a href="${pageContext.request.contextPath}/care/my-tasks"
                               class="dscc-sidebar-link ${param.activeMenu == 'care-my-tasks' ? 'active' : ''}">
                                <i class="bi bi-clipboard2-check-fill"></i>
                                <span>Nhiệm vụ của tôi</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/task-result"
                               class="dscc-sidebar-link ${param.activeMenu == 'care-task-result' ? 'active' : ''}">
                                <i class="bi bi-pencil-square"></i>
                                <span>Ghi nhận kết quả</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/daily-care"
                               class="dscc-sidebar-link ${param.activeMenu == 'caregiver-daily' ? 'active' : ''}">
                                <i class="bi bi-journal-check"></i>
                                <span>Nhật ký sinh hoạt</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/care-plans"
                               class="dscc-sidebar-link ${param.activeMenu == 'caregiver-careplan' ? 'active' : ''}">
                                <i class="bi bi-calendar-heart"></i>
                                <span>Lịch chăm sóc cá nhân</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/activities"
                               class="dscc-sidebar-link ${param.activeMenu == 'caregiver-activities' ? 'active' : ''}">
                                <i class="bi bi-music-note-beamed"></i>
                                <span>Đề xuất hoạt động</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/activities?mode=assigned"
                               class="dscc-sidebar-link ${param.activeMenu == 'caregiver-f5-assigned' ? 'active' : ''}">
                                <i class="bi bi-calendar-check"></i>
                                <span>Hoạt động được giao</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/incidents"
                               class="dscc-sidebar-link ${param.activeMenu == 'caregiver-incidents' ? 'active' : ''}">
                                <i class="bi bi-exclamation-octagon-fill"></i>
                                <span>Báo cáo sự cố</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/staff/schedule"
                               class="dscc-sidebar-link ${param.activeMenu == 'staff-schedule' ? 'active' : ''}">
                                <i class="bi bi-calendar-week"></i>
                                <span>Lịch trực &amp; Xin đổi ca</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/family-requests"
                               class="dscc-sidebar-link ${param.activeMenu == 'care-family-requests' ? 'active' : ''}">
                                <i class="bi bi-chat-left-heart-fill"></i>
                                <span>Yêu cầu gia đình</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/staff/news"
                               class="dscc-sidebar-link ${param.activeMenu == 'staff-news' ? 'active' : ''}">
                                <i class="bi bi-pencil-square"></i>
                                <span>Chia sẻ Tin tức</span>
                            </a>
                        </li>
                    </ul>
                </c:when>

                <%-- 6. FAMILY (BP02, BP07, BP10) --%>
                <c:when test="${userRole == 'FAMILY'}">
                    <div class="dscc-sidebar-section">Cổng thông tin gia đình</div>
                    <ul class="dscc-sidebar-nav">
                        <li>
                            <a href="${pageContext.request.contextPath}/care/family-portal"
                               class="dscc-sidebar-link ${param.activeMenu == 'family-portal' ? 'active' : ''}">
                                <i class="bi bi-house-heart-fill"></i>
                                <span>Nhật ký người thân</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/admission-request"
                               class="dscc-sidebar-link ${param.activeMenu == 'family-admission' ? 'active' : ''}">
                                <i class="bi bi-file-earmark-plus-fill"></i>
                                <span>Đăng ký bệnh nhân mới</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/care-request"
                               class="dscc-sidebar-link ${param.activeMenu == 'family-care-request' ? 'active' : ''}">
                                <i class="bi bi-chat-square-heart-fill"></i>
                                <span>Gửi yêu cầu hỗ trợ</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/care-requests"
                               class="dscc-sidebar-link ${param.activeMenu == 'family-requests' ? 'active' : ''}">
                                <i class="bi bi-list-check"></i>
                                <span>Yêu cầu của tôi</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/family-activities"
                               class="dscc-sidebar-link ${param.activeMenu == 'family-activities' ? 'active' : ''}">
                                <i class="bi bi-images"></i>
                                <span>Album hoạt động người thân</span>
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/care/incidents"
                               class="dscc-sidebar-link ${param.activeMenu == 'family-incidents' ? 'active' : ''}">
                                <i class="bi bi-bell-fill"></i>
                                <span>Thông báo sự cố</span>
                            </a>
                        </li>
                    </ul>
                </c:when>
            </c:choose>

                        <c:if test="${userRole == 'MANAGER' or userRole == 'CAREGIVER' or userRole == 'DOCTOR' or userRole == 'FAMILY'}">
                <div class="dscc-sidebar-section">Hoạt động nhận thức</div>
                <ul class="dscc-sidebar-nav">
                        <li>
                            <a href="${pageContext.request.contextPath}/activities/notifications"
                               class="dscc-sidebar-link ${param.activeMenu == 'bp06-notifications' ? 'active' : ''}">
                                <i class="bi bi-bell"></i>
                                <span>Thông báo</span>
                            </a>
                        </li>
                </ul>
            </c:if>

            <div class="dscc-sidebar-section">Tài khoản</div>
            <ul class="dscc-sidebar-nav">
                <li>
                    <a href="${pageContext.request.contextPath}/logout" class="dscc-sidebar-link text-danger">
                        <i class="bi bi-box-arrow-right text-danger"></i>
                        <span>Đăng xuất</span>
                    </a>
                </li>
            </ul>
        </div>

        <div class="dscc-sidebar-footer">
            <div class="fw-semibold text-primary">DSCC Care System</div>
        </div>
    </div>
</aside>
