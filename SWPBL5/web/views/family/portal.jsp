<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Cổng Family - Nhật ký người thân" />
    <jsp:param name="bodyClass" value="family-portal" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="family-portal" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="mb-4">
            <h4 class="fw-bold text-primary mb-1">CỔNG FAMILY &mdash; TÌNH TRẠNG NGƯỜI THÂN</h4>
            <p class="text-muted mb-0">Theo dõi sức khỏe, chăm sóc hằng ngày và các thông báo mới nhất từ trung tâm.</p>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-danger d-flex align-items-center mb-4">
                <i class="bi bi-exclamation-triangle-fill me-2"></i>
                <div><c:out value="${error}" /></div>
            </div>
        </c:if>

        <!-- Chọn người thân nếu có nhiều hồ sơ liên kết -->
        <c:if test="${not empty linkedPatients}">
            <div class="d-flex flex-wrap gap-2 mb-4">
                <c:forEach var="lp" items="${linkedPatients}">
                    <a href="${pageContext.request.contextPath}/care/family-portal?patientId=${lp.id}"
                       class="btn ${selectedPatient != null and selectedPatient.id == lp.id ? 'btn-bm-primary' : 'btn-outline-secondary'}">
                        <i class="bi bi-person-heart me-1"></i>
                        <c:out value="${lp.fullName}" /> (${lp.patientCode})
                    </a>
                </c:forEach>
            </div>
        </c:if>

        <div class="row g-4">
            <!-- Cột trái: Tình trạng người thân -->
            <div class="col-xl-7">
                <c:choose>
                    <c:when test="${selectedPatient == null}">
                        <div class="card-medical p-4 text-center">
                            <i class="bi bi-person-plus fs-1 text-primary d-block mb-2"></i>
                            <h5 class="fw-bold">Chưa có hồ sơ người thân nào được liên kết</h5>
                            <p class="text-muted mb-3">
                                Nếu người thân của bạn chưa nhập trung tâm, hãy gửi hồ sơ đăng ký tiếp nhận.
                                Nếu người thân đã ở trung tâm, hãy nhờ Quản lý liên kết tài khoản của bạn với hồ sơ bệnh nhân.
                            </p>
                            <a href="${pageContext.request.contextPath}/care/admission-request" class="btn btn-bm-primary">
                                <i class="bi bi-send-plus me-1"></i>Gửi yêu cầu tiếp nhận
                            </a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <!-- Thông tin tổng quan người thân -->
                        <div class="card-medical mb-4">
                            <div class="card-medical-header">
                                <span><i class="bi bi-person-vcard-fill me-2"></i><c:out value="${selectedPatient.fullName}" /> (${selectedPatient.patientCode})</span>
                                <span class="badge ${selectedPatient.admissionStatus == 'ADMITTED' ? 'bg-success-subtle text-success' : 'bg-secondary-subtle text-secondary-emphasis'}">
                                    <c:out value="${selectedPatient.admissionStatus}" />
                                </span>
                            </div>
                            <div class="p-4">
                                <div class="row g-3 mb-3">
                                    <div class="col-md-6">
                                        <div class="small text-muted">Phòng / Giường hiện tại</div>
                                        <div class="fw-semibold">
                                            <c:choose>
                                                <c:when test="${not empty selectedPatient.roomName}">
                                                    <c:out value="${selectedPatient.roomName}" /> &mdash; Giường <c:out value="${selectedPatient.bedNumber}" />
                                                </c:when>
                                                <c:otherwise><span class="text-muted">Chưa xếp giường</span></c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                    <div class="col-md-6">
                                        <div class="small text-muted">Quan hệ &amp; Mức nhận thông báo</div>
                                        <div class="fw-semibold">
                                            <c:out value="${selectedPatient.relationship}" />
                                            <span class="badge bg-info-subtle text-info-emphasis ms-1"><c:out value="${selectedPatient.notifyLevel}" /></span>
                                        </div>
                                    </div>
                                    <div class="col-md-4">
                                        <div class="small text-muted">Bác sĩ phụ trách</div>
                                        <div class="fw-medium"><c:out value="${not empty selectedPatient.doctorName ? selectedPatient.doctorName : 'Chưa phân công'}" /></div>
                                    </div>
                                    <div class="col-md-4">
                                        <div class="small text-muted">Điều dưỡng (Nurse)</div>
                                        <div class="fw-medium"><c:out value="${not empty selectedPatient.nurseName ? selectedPatient.nurseName : 'Chưa phân công'}" /></div>
                                    </div>
                                    <div class="col-md-4">
                                        <div class="small text-muted">Chăm sóc (Caregiver)</div>
                                        <div class="fw-medium"><c:out value="${not empty selectedPatient.caregiverName ? selectedPatient.caregiverName : 'Chưa phân công'}" /></div>
                                    </div>
                                </div>

                                <div class="d-flex flex-wrap gap-2 pt-2 border-top">
                                    <span class="badge bg-primary-subtle text-primary">Nhận thức: <c:out value="${selectedPatient.cognitiveLevel}" /></span>
                                    <c:if test="${selectedPatient.mmseScore != null}">
                                        <span class="badge bg-info-subtle text-info-emphasis">MMSE: ${selectedPatient.mmseScore}/30</span>
                                    </c:if>
                                    <span class="badge bg-secondary-subtle text-secondary-emphasis">Di chuyển: <c:out value="${selectedPatient.mobilityLevel}" /></span>
                                    <span class="badge ${selectedPatient.wanderingRisk == 'HIGH' ? 'bg-danger' : 'bg-warning-subtle text-warning-emphasis'}">
                                        Nguy cơ đi lạc: <c:out value="${selectedPatient.wanderingRisk}" />
                                    </span>
                                    <span class="badge ${selectedPatient.fallRisk == 'HIGH' ? 'bg-danger' : 'bg-warning-subtle text-warning-emphasis'}">
                                        Nguy cơ té ngã: <c:out value="${selectedPatient.fallRisk}" />
                                    </span>
                                </div>
                            </div>
                        </div>

                        <!-- Chỉ số sức khỏe & Hoạt động chăm sóc gần đây -->
                        <div class="card-medical mb-4">
                            <div class="card-medical-header teal-accent">
                                <span><i class="bi bi-heart-pulse-fill me-2"></i>CHỈ SỐ SỨC KHỎE &amp; KHÁM GẦN ĐÂY</span>
                            </div>
                            <div class="p-3">
                                <c:choose>
                                    <c:when test="${empty recentHealth}">
                                        <p class="text-muted mb-0 small">Chưa có ghi nhận chỉ số sức khỏe nào.</p>
                                    </c:when>
                                    <c:otherwise>
                                        <ul class="list-group list-group-flush">
                                            <c:forEach var="hr" items="${recentHealth}">
                                                <li class="list-group-item px-0">
                                                    <div class="d-flex justify-content-between align-items-center">
                                                        <span class="badge bg-primary-subtle text-primary"><c:out value="${hr.code}" /></span>
                                                        <small class="text-muted">${hr.secondary}</small>
                                                    </div>
                                                    <div class="mt-1"><c:out value="${hr.label}" /></div>
                                                </li>
                                            </c:forEach>
                                        </ul>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <div class="card-medical mb-4">
                            <div class="card-medical-header">
                                <span><i class="bi bi-journal-check me-2"></i>NHẬT KÝ CHĂM SÓC HẰNG NGÀY</span>
                            </div>
                            <div class="p-3">
                                <c:choose>
                                    <c:when test="${empty recentTasks}">
                                        <p class="text-muted mb-0 small">Chưa có công việc chăm sóc nào được ghi nhận.</p>
                                    </c:when>
                                    <c:otherwise>
                                        <ul class="list-group list-group-flush">
                                            <c:forEach var="tk" items="${recentTasks}">
                                                <li class="list-group-item px-0 d-flex justify-content-between align-items-start gap-2">
                                                    <div>
                                                        <span class="badge bg-info-subtle text-info-emphasis me-1"><c:out value="${tk.code}" /></span>
                                                        <span class="fw-medium"><c:out value="${tk.label}" /></span>
                                                        <div class="small text-muted">${tk.secondary}</div>
                                                    </div>
                                                    <span class="badge ${tk.tertiary == 'DONE' ? 'bg-success-subtle text-success' : 'bg-warning-subtle text-warning-emphasis'}">
                                                        <c:out value="${tk.tertiary}" />
                                                    </span>
                                                </li>
                                            </c:forEach>
                                        </ul>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <!-- Cột phải: Thông báo từ trung tâm -->
            <div class="col-xl-5">
                <div class="card-medical mb-4">
                    <div class="card-medical-header">
                        <span>
                            <i class="bi bi-bell-fill me-2"></i>THÔNG BÁO TỪ TRUNG TÂM
                            <c:if test="${unreadCount > 0}">
                                <span class="badge bg-danger ms-1">${unreadCount} mới</span>
                            </c:if>
                        </span>
                        <c:if test="${unreadCount > 0}">
                            <form action="${pageContext.request.contextPath}/care/family-portal" method="post" class="m-0">
                                <input type="hidden" name="action" value="readAll">
                                <input type="hidden" name="patientId" value="${selectedPatient != null ? selectedPatient.id : ''}">
                                <button type="submit" class="btn btn-sm btn-outline-primary">Đọc tất cả</button>
                            </form>
                        </c:if>
                    </div>
                    <div class="p-3">
                        <c:choose>
                            <c:when test="${empty notifications}">
                                <div class="text-center text-muted py-4">
                                    <i class="bi bi-bell-slash fs-2 d-block mb-2"></i>
                                    Chưa có thông báo nào.
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="d-flex flex-column gap-2">
                                    <c:forEach var="nt" items="${notifications}">
                                        <div class="border rounded p-3 ${nt.read ? 'bg-white' : 'bg-success-subtle border-success-subtle'}">
                                            <div class="d-flex justify-content-between align-items-start gap-2">
                                                <div class="fw-bold">
                                                    <c:if test="${not nt.read}">
                                                        <span class="badge bg-danger me-1">Mới</span>
                                                    </c:if>
                                                    <c:out value="${nt.title}" />
                                                </div>
                                                <small class="text-muted text-nowrap">${nt.createdAt}</small>
                                            </div>
                                            <c:if test="${not empty nt.content}">
                                                <p class="mb-2 mt-1 small"><c:out value="${nt.content}" /></p>
                                            </c:if>
                                            <c:if test="${not nt.read}">
                                                <form action="${pageContext.request.contextPath}/care/family-portal" method="post" class="m-0">
                                                    <input type="hidden" name="action" value="readOne">
                                                    <input type="hidden" name="notifId" value="${nt.id}">
                                                    <input type="hidden" name="patientId" value="${selectedPatient != null ? selectedPatient.id : ''}">
                                                    <button type="submit" class="btn btn-sm btn-link p-0 text-decoration-none">Đánh dấu đã đọc</button>
                                                </form>
                                            </c:if>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <c:if test="${not empty recentIncidents}">
                    <div class="card-medical">
                        <div class="card-medical-header">
                            <span><i class="bi bi-exclamation-triangle-fill text-danger me-2"></i>SỰ CỐ ĐƯỢC GHI NHẬN</span>
                        </div>
                        <div class="p-3">
                            <ul class="list-group list-group-flush">
                                <c:forEach var="inc" items="${recentIncidents}">
                                    <li class="list-group-item px-0">
                                        <div class="d-flex justify-content-between align-items-center mb-1">
                                            <span class="badge bg-danger"><c:out value="${inc.code}" /></span>
                                            <small class="text-muted">${inc.secondary}</small>
                                        </div>
                                        <div class="small"><c:out value="${inc.label}" /></div>
                                    </li>
                                </c:forEach>
                            </ul>
                        </div>
                    </div>
                </c:if>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/views/common/footer.jsp" />
