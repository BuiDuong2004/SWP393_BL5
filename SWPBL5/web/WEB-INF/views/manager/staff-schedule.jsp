<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="staffBase" value="${pageContext.request.contextPath}/manager/staff" />
<c:set var="roleLabels" value="${{'DOCTOR':'Bác sĩ','NURSE':'Y tá','CAREGIVER':'Chăm sóc viên'}}" />
<c:set var="shiftLabels" value="${{'MORNING':'Ca Sáng (06:00–14:00)','AFTERNOON':'Ca Chiều (14:00–22:00)','NIGHT':'Ca Đêm (22:00–06:00)','ALL_DAY':'Cả ngày'}}" />
<c:set var="empLabels" value="${{'WORKING':'Đang làm việc','ON_LEAVE':'Nghỉ phép','RESIGNED':'Đã nghỉ việc'}}" />
<c:set var="isLocked" value="${weekConfig.status == 'LOCKED'}" />

<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Nhân sự, Phân công phòng & Lịch trực" /></jsp:include>
<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="manager-staff" /></jsp:include>

    <main class="flex-grow-1 p-3 p-lg-4 dscc-main" style="min-width:0;">
        <div class="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-1">Nhân sự, Phân công phòng &amp; Trực ca ngoài giờ</h4>
                <p class="text-muted mb-0">Phân công Bác sĩ / Y tá theo phòng (giờ hành chính) và lập, chốt lịch trực ngoài giờ (Chiều/Đêm T2–T6; cả ngày T7–CN).</p>
            </div>
            <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/manager/facility">
                <i class="bi bi-building-check me-1"></i>Xem phòng &amp; tỷ lệ lấp đầy
            </a>
        </div>

        <c:if test="${not empty staffSuccess}">
            <div class="alert alert-success" role="status"><i class="bi bi-check-circle me-2"></i><c:out value="${staffSuccess}" /></div>
        </c:if>
        <c:if test="${not empty staffError}">
            <div class="alert alert-danger" role="alert"><i class="bi bi-exclamation-triangle me-2"></i><c:out value="${staffError}" /></div>
        </c:if>

        <c:if test="${staffLoaded}">
            <%-- Thanh điều hướng tab chức năng --%>
            <ul class="nav nav-pills gap-2 mb-4">
                <li class="nav-item">
                    <a class="nav-link ${activeTab == 'rooms' ? 'active' : 'bg-white border text-dark'}" href="${staffBase}?tab=rooms&amp;week=${weekStart}">
                        <i class="bi bi-door-open me-1"></i>Phân công theo phòng
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${activeTab == 'schedule' ? 'active' : 'bg-white border text-dark'}" href="${staffBase}?tab=schedule&amp;week=${weekStart}">
                        <i class="bi bi-calendar3 me-1"></i>Lịch trực 3 ca (${isLocked ? 'Đã chốt' : 'Nháp'})
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${activeTab == 'requests' ? 'active' : 'bg-white border text-dark'}" href="${staffBase}?tab=requests&amp;week=${weekStart}">
                        <i class="bi bi-arrow-left-right me-1"></i>Nghỉ phép &amp; Đổi ca
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${activeTab == 'staff' ? 'active' : 'bg-white border text-dark'}" href="${staffBase}?tab=staff&amp;week=${weekStart}">
                        <i class="bi bi-people me-1"></i>Định mức nhân sự
                    </a>
                </li>
            </ul>

            <c:choose>
                <%-- ==================== TAB 1: PHÂN CÔNG NHÂN VIÊN THEO PHÒNG ==================== --%>
                <c:when test="${activeTab == 'rooms'}">
                    <section class="card-medical p-3 mb-4">
                        <h5 class="fs-6 fw-bold text-primary mb-2"><i class="bi bi-moon-stars me-2"></i>Nghỉ bù sáng sau ca đêm · tuần ${weekStart} → ${weekEnd}</h5>
                        <p class="small text-muted mb-3">Nhân viên trực 22:00–06:00 được nghỉ sáng hôm sau. Các phòng dưới đây là phòng họ đang được phân công; cần bố trí người phụ trách thay trong buổi sáng đó.</p>
                        <c:choose>
                            <c:when test="${not empty restMornings}">
                                <div class="table-responsive">
                                    <table class="table table-sm table-hover align-middle mb-0">
                                        <thead><tr><th>Sáng nghỉ bù</th><th>Nhân viên</th><th>Vai trò</th><th>Phòng phụ trách</th><th>Ca đêm trước đó</th></tr></thead>
                                        <tbody>
                                            <c:forEach var="rest" items="${restMornings}">
                                                <tr>
                                                    <td class="fw-semibold">${rest.restDate}</td>
                                                    <td><c:out value="${rest.staffName}" /></td>
                                                    <td><c:out value="${roleLabels[rest.roleName]}" /></td>
                                                    <td><c:out value="${rest.roomCode}" default="Chưa phân công phòng" /> <c:if test="${not empty rest.roomName}">· <c:out value="${rest.roomName}" /></c:if></td>
                                                    <td>${rest.nightDate} · 22:00–06:00</td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:when>
                            <c:otherwise><span class="small text-muted">Tuần này không có sáng nghỉ bù sau trực đêm.</span></c:otherwise>
                        </c:choose>
                    </section>
                    <form action="${staffBase}" method="post">
                        <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                        <input type="hidden" name="action" value="assignRoomStaff">
                        <input type="hidden" name="tab" value="rooms">
                        <input type="hidden" name="week" value="${weekStart}">

                        <div class="row g-4">
                            <div class="col-lg-4">
                                <section class="card-medical p-3 h-100">
                                    <h5 class="fs-6 fw-bold text-primary mb-3"><i class="bi bi-person-plus me-2"></i>Gán / Đổi nhân sự phụ trách phòng</h5>
                                    <p class="small text-muted">Tích chọn 1 hoặc nhiều phòng (ví dụ P1–P5) bên bảng phải rồi chọn vai trò và nhân viên phụ trách.</p>

                                    <div class="mb-3">
                                        <label for="roomStaffRole" class="form-label fw-semibold">Vai trò phụ trách *</label>
                                        <select id="roomStaffRole" name="staffRole" class="form-select" required>
                                            <option value="DOCTOR">Bác sĩ (DOCTOR)</option>
                                            <option value="NURSE">Y tá (NURSE)</option>
                                            <option value="CAREGIVER">Chăm sóc viên (CAREGIVER)</option>
                                        </select>
                                    </div>
                                    <div class="mb-3">
                                        <label for="roomStaffMember" class="form-label fw-semibold">Nhân viên phụ trách *</label>
                                        <select id="roomStaffMember" name="staffId" class="form-select" required>
                                            <option value="">-- Chọn nhân viên --</option>
                                            <c:forEach var="st" items="${staffList}">
                                                <c:if test="${st.userStatus == 'ACTIVE' and st.employmentStatus == 'WORKING'}">
                                                    <option value="${st.id}" data-role="${st.roleName}">
                                                        [<c:out value="${roleLabels[st.roleName]}" />] <c:out value="${st.fullName}" />
                                                        <c:if test="${not empty st.maxPatients}"> (${st.currentPatients}/${st.maxPatients} BN)</c:if>
                                                    </option>
                                                </c:if>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="form-check mb-3">
                                        <input class="form-check-input" type="checkbox" id="syncPatients" name="syncPatients" value="1" checked>
                                        <label class="form-check-label small" for="syncPatients">
                                            Đồng bộ cập nhật phụ trách cho bệnh nhân đang nằm trong các phòng đã chọn
                                        </label>
                                    </div>
                                    <div class="mb-3">
                                        <label for="roomStaffNote" class="form-label">Ghi chú</label>
                                        <input id="roomStaffNote" name="note" class="form-control" maxlength="255" placeholder="Ví dụ: Phụ trách khu tầng 1...">
                                    </div>
                                    <button type="submit" class="btn btn-bm-primary w-100">
                                        <i class="bi bi-check2-circle me-1"></i>Lưu phân công cho phòng đã chọn
                                    </button>
                                </section>
                            </div>

                            <div class="col-lg-8">
                                <section class="card-medical">
                                    <div class="p-3 border-bottom d-flex flex-wrap justify-content-between align-items-center gap-2">
                                        <h5 class="fs-6 fw-bold mb-0">Danh sách phòng chăm sóc &amp; Ê-kíp hiện tại</h5>
                                        <div class="d-flex gap-2">
                                            <button type="button" class="btn btn-sm btn-outline-primary" id="selectAllCareRooms">Chọn tất cả</button>
                                            <button type="button" class="btn btn-sm btn-outline-secondary" id="clearAllCareRooms">Bỏ chọn</button>
                                        </div>
                                    </div>
                                    <div class="table-responsive">
                                        <table class="table table-hover align-middle mb-0">
                                            <thead>
                                                <tr>
                                                    <th style="width:42px;">Chọn</th>
                                                    <th>Phòng chăm sóc</th>
                                                    <th>Bệnh nhân</th>
                                                    <th>Bác sĩ phụ trách</th>
                                                    <th>Y tá phụ trách</th>
                                                    <th>Chăm sóc viên</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="r" items="${careRooms}">
                                                    <tr>
                                                        <td><input type="checkbox" class="form-check-input care-room-cb" name="roomIds" value="${r.id}"></td>
                                                        <td>
                                                            <div class="fw-semibold text-primary"><c:out value="${r.roomCode}" /></div>
                                                            <div class="small text-muted"><c:out value="${r.name}" /> <c:if test="${not empty r.floorNo}">· Tầng ${r.floorNo}</c:if></div>
                                                        </td>
                                                        <td><span class="badge bg-light text-dark border">${r.patientCount} / ${r.bedCount} giường</span></td>
                                                        <td><c:out value="${r.doctorName}" default="— Chưa gán —" /></td>
                                                        <td><c:out value="${r.nurseName}" default="— Chưa gán —" /></td>
                                                        <td><c:out value="${r.caregiverName}" default="— Chưa gán —" /></td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </section>
                            </div>
                        </div>
                    </form>

                    <section class="card-medical mt-4">
                        <div class="p-3 border-bottom"><h5 class="fs-6 fw-bold mb-0">Lịch sử thay đổi nhân sự phụ trách phòng</h5></div>
                        <div class="table-responsive">
                            <table class="table table-sm table-hover align-middle mb-0">
                                <thead><tr><th>Phòng</th><th>Vai trò</th><th>Nhân viên</th><th>Từ ngày</th><th>Đến ngày</th><th>Người phân công</th><th>Ghi chú</th></tr></thead>
                                <tbody>
                                    <c:forEach var="h" items="${roomHistory}">
                                        <tr>
                                            <td><strong><c:out value="${h.roomCode}" /></strong> — <c:out value="${h.roomName}" /></td>
                                            <td><span class="badge bg-primary-subtle text-primary"><c:out value="${roleLabels[h.staffRole]}" /></span></td>
                                            <td><c:out value="${h.staffName}" /> (<c:out value="${h.staffCode}" />)</td>
                                            <td>${h.fromDate}</td>
                                            <td><c:choose><c:when test="${empty h.toDate}"><span class="badge bg-success-subtle text-success">Đang phụ trách</span></c:when><c:otherwise>${h.toDate}</c:otherwise></c:choose></td>
                                            <td><c:out value="${h.assignedByName}" default="—" /></td>
                                            <td><c:out value="${h.note}" default="—" /></td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty roomHistory}"><tr><td colspan="7" class="text-center text-muted py-4">Chưa có lịch sử phân công phòng.</td></tr></c:if>
                                </tbody>
                            </table>
                        </div>
                    </section>
                </c:when>

                <%-- ==================== TAB 2: LẬP & CHỐT LỊCH TRỰC 3 CA 8 TIẾNG ==================== --%>
                <c:when test="${activeTab == 'schedule'}">
                    <c:if test="${not empty restMornings}">
                        <div class="alert alert-info small">
                            Người trực đêm 22:00–06:00 được nghỉ bù và không có tên trong danh sách giờ hành chính hôm sau.
                            <a href="${staffBase}?tab=rooms&amp;week=${weekStart}" class="alert-link">Xem nhân viên và phòng bị ảnh hưởng</a>.
                        </div>
                    </c:if>
                    <section class="card-medical p-3 mb-4">
                        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
                            <div class="d-flex align-items-center gap-2">
                                <a class="btn btn-sm btn-outline-secondary" href="${staffBase}?tab=schedule&amp;week=${prevWeek}"><i class="bi bi-chevron-left"></i> Tuần trước</a>
                                <span class="fw-bold px-2">Tuần ${weekStart} → ${weekEnd}</span>
                                <a class="btn btn-sm btn-outline-secondary" href="${staffBase}?tab=schedule&amp;week=${nextWeek}">Tuần sau <i class="bi bi-chevron-right"></i></a>
                                <span class="badge ${isLocked ? 'bg-success' : 'bg-warning-subtle text-warning-emphasis'} ms-2">
                                    ${isLocked ? 'ĐÃ CHỐT LỊCH (LOCKED)' : 'BẢN NHÁP (DRAFT)'}
                                </span>
                            </div>

                            <div class="d-flex flex-wrap gap-2">
                                <c:choose>
                                    <c:when test="${not isLocked}">
                                        <form action="${staffBase}" method="post" class="m-0">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                            <input type="hidden" name="action" value="autoSchedule">
                                            <input type="hidden" name="tab" value="schedule">
                                            <input type="hidden" name="week" value="${weekStart}">
                                            <button type="submit" class="btn btn-outline-primary"><i class="bi bi-magic me-1"></i>Phân ca tự động công bằng</button>
                                        </form>
                                        <form action="${staffBase}" method="post" class="m-0">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                            <input type="hidden" name="action" value="lockWeek">
                                            <input type="hidden" name="tab" value="schedule">
                                            <input type="hidden" name="week" value="${weekStart}">
                                            <button type="submit" class="btn btn-bm-primary"><i class="bi bi-lock-fill me-1"></i>Chốt lịch tuần</button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <form action="${staffBase}" method="post" class="m-0">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                            <input type="hidden" name="action" value="unlockWeek">
                                            <input type="hidden" name="tab" value="schedule">
                                            <input type="hidden" name="week" value="${weekStart}">
                                            <button type="submit" class="btn btn-outline-danger"><i class="bi bi-unlock me-1"></i>Mở khóa sửa nháp</button>
                                        </form>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <%-- Cấu hình định mức tối thiểu từng ca trong tuần --%>
                        <form action="${staffBase}" method="post" class="row g-2 align-items-end mt-3 pt-3 border-top">
                            <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                            <input type="hidden" name="action" value="updateQuota">
                            <input type="hidden" name="tab" value="schedule">
                            <input type="hidden" name="week" value="${weekStart}">
                            <div class="col-auto"><span class="small fw-semibold text-muted">Định mức tối thiểu / mỗi ca:</span></div>
                            <div class="col-6 col-sm-2">
                                <label class="form-label small mb-1" for="minDoc">Bác sĩ</label>
                                <input id="minDoc" name="minDoctor" type="number" min="0" max="20" class="form-control form-control-sm" value="${weekConfig.min_doctor}" ${isLocked ? 'disabled' : ''}>
                            </div>
                            <div class="col-6 col-sm-2">
                                <label class="form-label small mb-1" for="minNur">Y tá</label>
                                <input id="minNur" name="minNurse" type="number" min="0" max="20" class="form-control form-control-sm" value="${weekConfig.min_nurse}" ${isLocked ? 'disabled' : ''}>
                            </div>
                            <div class="col-6 col-sm-2">
                                <label class="form-label small mb-1" for="minCg">Chăm sóc viên</label>
                                <input id="minCg" name="minCaregiver" type="number" min="0" max="20" class="form-control form-control-sm" value="${weekConfig.min_caregiver}" ${isLocked ? 'disabled' : ''}>
                            </div>
                            <div class="col-auto">
                                <button type="submit" class="btn btn-sm btn-outline-primary" ${isLocked ? 'disabled' : ''}>Lưu định mức</button>
                            </div>
                        </form>
                    </section>

                    <%-- Lưới 7 ngày x 3 ca cố định 8 tiếng --%>
                    <section class="card-medical mb-4">
                        <div class="table-responsive">
                            <table class="table table-bordered align-top mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th style="width:165px;">Khung giờ</th>
                                        <c:forEach var="d" items="${weekGrid}">
                                            <th class="text-center ${d.isWeekend ? 'table-warning' : ''}" style="min-width:145px;">
                                                <div>${d.dayLabel}</div>
                                                <div class="small fw-normal text-muted">${d.date}</div>
                                            </th>
                                        </c:forEach>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="type" items="${['MORNING','AFTERNOON','NIGHT']}">
                                        <tr>
                                            <td class="bg-light fw-semibold">
                                                <c:choose>
                                                    <c:when test="${type == 'MORNING'}">
                                                        <div>Giờ hành chính</div>
                                                        <div class="small fw-normal text-muted mb-2">Thứ 2 – Thứ 6</div>
                                                        <div>Ca sáng cuối tuần</div>
                                                        <div class="small fw-normal text-muted">06:00–14:00</div>
                                                    </c:when>
                                                    <c:otherwise><div><c:out value="${shiftLabels[type]}" /></div></c:otherwise>
                                                </c:choose>
                                                <div class="small fw-normal text-muted">${type == 'MORNING' ? 'Định mức cuối tuần' : 'Định mức'}: ${weekConfig.min_doctor} BS · ${weekConfig.min_nurse} YT · ${weekConfig.min_caregiver} CS</div>
                                            </td>
                                            <c:forEach var="d" items="${weekGrid}">
                                                <c:set var="cell" value="${d.shifts[type]}" />
                                                <td class="${cell.quotaMet ? '' : 'bg-danger-subtle'}">
                                                    <div class="d-flex flex-column gap-1">
                                                        <c:if test="${cell.isOfficeHours}">
                                                            <div class="small fw-semibold text-primary">Giờ hành chính · ${cell.doctorCount + cell.nurseCount + cell.caregiverCount} người</div>
                                                            <c:if test="${empty cell.items}"><span class="small text-muted">Không có nhân viên làm việc</span></c:if>
                                                        </c:if>
                                                        <c:forEach var="sh" items="${cell.items}">
                                                            <div class="d-flex justify-content-between align-items-center bg-white border rounded px-2 py-1 small">
                                                                <div>
                                                                    <span class="badge ${sh.roleName == 'DOCTOR' ? 'bg-primary' : (sh.roleName == 'NURSE' ? 'bg-info text-dark' : 'bg-success')}">
                                                                        ${sh.roleName == 'DOCTOR' ? 'BS' : (sh.roleName == 'NURSE' ? 'YT' : 'CS')}
                                                                    </span>
                                                                    <span class="ms-1"><c:out value="${sh.staffName}" /></span>
                                                                    <c:if test="${not empty sh.restDate}"><div class="text-primary ms-1">Nghỉ bù sáng ${sh.restDate}</div></c:if>
                                                                    <c:if test="${sh.status == 'LEAVE'}"><span class="badge bg-warning text-dark">Nghỉ</span></c:if>
                                                                    <c:if test="${not empty sh.roomCodes}"><div class="text-muted ms-1">Phòng phụ trách: <c:out value="${sh.roomCodes}" /></div></c:if>
                                                                    <c:if test="${cell.isOfficeHours and empty sh.roomCodes}"><div class="text-muted ms-1">Chưa phân phòng</div></c:if>
                                                                </div>
                                                                <c:if test="${not cell.isOfficeHours and not isLocked}">
                                                                    <form action="${staffBase}" method="post" class="m-0 ms-1">
                                                                        <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                                                        <input type="hidden" name="action" value="removeShift">
                                                                        <input type="hidden" name="tab" value="schedule">
                                                                        <input type="hidden" name="week" value="${weekStart}">
                                                                        <input type="hidden" name="shiftId" value="${sh.id}">
                                                                        <button type="submit" class="btn btn-link btn-sm text-danger p-0 text-decoration-none" title="Xóa ca">&times;</button>
                                                                    </form>
                                                                </c:if>
                                                            </div>
                                                        </c:forEach>
                                                        <c:if test="${not cell.isOfficeHours}">
                                                            <c:choose>
                                                                <c:when test="${cell.quotaMet}"><span class="badge bg-success-subtle text-success">Đủ định mức</span></c:when>
                                                                <c:otherwise><span class="badge bg-danger text-white"><c:out value="${cell.missingText}" /></span></c:otherwise>
                                                            </c:choose>
                                                        </c:if>
                                                    </div>
                                                </td>
                                            </c:forEach>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </section>

                    <div class="row g-4 mb-4">
                        <%-- Xếp ca thủ công (khi DRAFT) --%>
                        <div class="col-lg-6">
                            <section class="card-medical p-3 h-100">
                                <h6 class="fw-bold text-primary mb-3"><i class="bi bi-plus-circle me-2"></i>Xếp thêm ca trực thủ công</h6>
                                <form action="${staffBase}" method="post" class="row g-2">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                    <input type="hidden" name="action" value="addShift">
                                    <input type="hidden" name="tab" value="schedule">
                                    <input type="hidden" name="week" value="${weekStart}">
                                    <div class="col-md-6">
                                        <label class="form-label small" for="addShiftStaff">Nhân viên *</label>
                                        <select id="addShiftStaff" name="staffId" class="form-select form-select-sm" required ${isLocked ? 'disabled' : ''}>
                                            <option value="">-- Chọn nhân viên --</option>
                                            <c:forEach var="st" items="${staffList}">
                                                <c:if test="${st.userStatus == 'ACTIVE' and st.employmentStatus == 'WORKING'}">
                                                    <option value="${st.id}">[<c:out value="${roleLabels[st.roleName]}" />] <c:out value="${st.fullName}" /></option>
                                                </c:if>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-3">
                                        <label class="form-label small" for="addShiftDate">Ngày trực *</label>
                                        <input id="addShiftDate" name="shiftDate" type="date" min="${weekStart}" max="${weekEnd}" value="${weekStart}" class="form-control form-control-sm" required ${isLocked ? 'disabled' : ''}>
                                    </div>
                                    <div class="col-md-3">
                                        <label class="form-label small" for="addShiftType">Ca trực *</label>
                                        <select id="addShiftType" name="shiftType" class="form-select form-select-sm" ${isLocked ? 'disabled' : ''}>
                                            <option value="MORNING">Sáng (06-14h)</option>
                                            <option value="AFTERNOON">Chiều (14-22h)</option>
                                            <option value="NIGHT">Đêm (22-06h)</option>
                                        </select>
                                    </div>
                                    <div class="col-12">
                                        <input name="note" class="form-control form-control-sm" maxlength="255" placeholder="Ghi chú (tùy chọn)..." ${isLocked ? 'disabled' : ''}>
                                    </div>
                                    <div class="col-12">
                                        <button type="submit" class="btn btn-sm btn-bm-primary" ${isLocked ? 'disabled' : ''}>Thêm vào lịch tuần</button>
                                        <span class="small text-muted ms-2">Chỉ xếp ca ngoài giờ hành chính (Chiều/Đêm T2–T6, cả ngày T7–CN) và tự kiểm tra nghỉ bù sau ca đêm.</span>
                                    </div>
                                </form>
                            </section>
                        </div>

                        <%-- Hoán đổi 2 ca trực tiếp (dùng được cả khi LOCKED) --%>
                        <div class="col-lg-6">
                            <section class="card-medical p-3 h-100">
                                <h6 class="fw-bold text-primary mb-3"><i class="bi bi-arrow-left-right me-2"></i>Hoán đổi nhanh 2 ca trực cùng vai trò</h6>
                                <p class="small text-muted">Chỉ đổi hai ca đêm với nhau hoặc hai ca cùng vào cuối tuần. Người nhận ca đêm được nghỉ sáng hôm sau. Các cặp ca vi phạm thời gian nghỉ sẽ không hiển thị.</p>
                                <c:if test="${empty swappableShifts}">
                                    <p class="alert alert-light border mb-0">Chưa có cặp ca phù hợp trong tuần đã chọn.</p>
                                </c:if>
                                <form action="${staffBase}" method="post" class="row g-2 ${empty swappableShifts ? 'd-none' : ''}" data-swap-pair>
                                    <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                    <input type="hidden" name="action" value="directSwap">
                                    <input type="hidden" name="tab" value="schedule">
                                    <input type="hidden" name="week" value="${weekStart}">
                                    <div class="col-md-6">
                                        <label class="form-label small" for="swapS1">Ca thứ nhất *</label>
                                        <select id="swapS1" name="shift1Id" class="form-select form-select-sm" required>
                                            <option value="">-- Chọn ca 1 --</option>
                                            <c:forEach var="sh" items="${swappableShifts}">
                                                <option value="${sh.id}" data-targets="${sh.swapTargetIds}">${sh.shiftDate} · ${shiftLabels[sh.shiftType]} · [${roleLabels[sh.roleName]}] <c:out value="${sh.staffName}" /><c:if test="${not empty sh.roomCodes}"> · Phòng <c:out value="${sh.roomCodes}" /></c:if></option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label small" for="swapS2">Ca thứ hai *</label>
                                        <select id="swapS2" name="shift2Id" class="form-select form-select-sm" required>
                                            <option value="">-- Chọn ca 2 --</option>
                                            <c:forEach var="sh" items="${swappableShifts}">
                                                <option value="${sh.id}">${sh.shiftDate} · ${shiftLabels[sh.shiftType]} · [${roleLabels[sh.roleName]}] <c:out value="${sh.staffName}" /><c:if test="${not empty sh.roomCodes}"> · Phòng <c:out value="${sh.roomCodes}" /></c:if></option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-12 mt-2">
                                        <button type="submit" class="btn btn-sm btn-outline-primary">Hoán đổi 2 ca</button>
                                    </div>
                                </form>
                            </section>
                        </div>
                    </div>

                    <%-- Thống kê công bằng trực đêm & cuối tuần --%>
                    <section class="card-medical">
                        <div class="p-3 border-bottom"><h6 class="fw-bold mb-0">Thống kê công bằng trực đêm &amp; cuối tuần (${weekStart} → ${weekEnd})</h6></div>
                        <div class="table-responsive">
                            <table class="table table-sm table-hover align-middle mb-0">
                                <thead><tr><th>Nhân viên</th><th>Vai trò</th><th>Tổng ca trong tuần</th><th>Số ca Đêm</th><th>Số ca Cuối tuần (T7/CN)</th><th>Ngày nghỉ đã duyệt</th></tr></thead>
                                <tbody>
                                    <c:forEach var="f" items="${fairnessList}">
                                        <tr>
                                            <td><c:out value="${f.fullName}" /> <span class="small text-muted">(${f.staffCode})</span></td>
                                            <td><span class="badge bg-light text-dark border"><c:out value="${roleLabels[f.roleName]}" /></span></td>
                                            <td class="fw-bold">${f.totalShifts}</td>
                                            <td>${f.nightShifts}</td>
                                            <td>${f.weekendShifts}</td>
                                            <td>${f.approvedLeaves}</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </section>
                </c:when>

                <%-- ==================== TAB 3: DUYỆT NGUYỆN VỌNG NGHỈ & ĐỔI CA ==================== --%>
                <c:when test="${activeTab == 'requests'}">
                    <div class="row g-4">
                        <div class="col-12">
                            <section class="card-medical">
                                <div class="p-3 border-bottom"><h5 class="fs-6 fw-bold mb-0">Yêu cầu đổi ca giữa nhân viên</h5></div>
                                <div class="table-responsive">
                                    <table class="table table-hover align-middle mb-0">
                                        <thead><tr><th>Vai trò</th><th>Người đề nghị (Ca cũ)</th><th>Người nhận đổi (Ca đổi)</th><th>Lý do</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                                        <tbody>
                                            <c:forEach var="sw" items="${swaps}">
                                                <tr>
                                                    <td><span class="badge bg-primary-subtle text-primary"><c:out value="${roleLabels[sw.roleName]}" /></span></td>
                                                    <td><strong><c:out value="${sw.requesterName}" /></strong><div class="small text-muted">${sw.reqDate} · ${shiftLabels[sw.reqShiftType]}</div></td>
                                                    <td><strong><c:out value="${sw.targetName}" /></strong><div class="small text-muted">${sw.tgtDate} · ${shiftLabels[sw.tgtShiftType]}</div></td>
                                                    <td><c:out value="${sw.reason}" /></td>
                                                    <td><%@ include file="../swap-status.jspf" %></td>
                                                    <td>
                                                        <c:if test="${sw.status == 'PENDING_MANAGER' or sw.status == 'PENDING_PEER'}">
                                                            <div class="d-flex gap-1">
                                                                <form action="${staffBase}" method="post" class="m-0">
                                                                    <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                                                    <input type="hidden" name="action" value="reviewSwap">
                                                                    <input type="hidden" name="tab" value="requests">
                                                                    <input type="hidden" name="week" value="${weekStart}">
                                                                    <input type="hidden" name="swapId" value="${sw.id}">
                                                                    <input type="hidden" name="decision" value="approve">
                                                                    <button type="submit" class="btn btn-sm btn-bm-primary" ${sw.status == 'PENDING_PEER' or not sw.allowedPair ? 'disabled' : ''}>Duyệt đổi ca</button>
                                                                </form>
                                                                <form action="${staffBase}" method="post" class="m-0">
                                                                    <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                                                    <input type="hidden" name="action" value="reviewSwap">
                                                                    <input type="hidden" name="tab" value="requests">
                                                                    <input type="hidden" name="week" value="${weekStart}">
                                                                    <input type="hidden" name="swapId" value="${sw.id}">
                                                                    <input type="hidden" name="decision" value="reject">
                                                                    <button type="submit" class="btn btn-sm btn-outline-danger">Từ chối</button>
                                                                </form>
                                                            </div>
                                                        </c:if>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                            <c:if test="${empty swaps}"><tr><td colspan="6" class="text-center text-muted py-4">Chưa có yêu cầu đổi ca nào.</td></tr></c:if>
                                        </tbody>
                                    </table>
                                </div>
                            </section>
                        </div>

                        <div class="col-12">
                            <section class="card-medical">
                                <div class="p-3 border-bottom"><h5 class="fs-6 fw-bold mb-0">Nguyện vọng nghỉ phép của nhân viên</h5></div>
                                <div class="table-responsive">
                                    <table class="table table-hover align-middle mb-0">
                                        <thead><tr><th>Nhân viên</th><th>Vai trò</th><th>Ngày xin nghỉ</th><th>Ca</th><th>Lý do</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                                        <tbody>
                                            <c:forEach var="lv" items="${leaves}">
                                                <tr>
                                                    <td><strong><c:out value="${lv.staffName}" /></strong><div class="small text-muted">${lv.staffCode}</div></td>
                                                    <td><span class="badge bg-light text-dark border"><c:out value="${roleLabels[lv.roleName]}" /></span></td>
                                                    <td>${lv.leaveDate}</td>
                                                    <td><c:out value="${shiftLabels[lv.shiftType]}" /></td>
                                                    <td><c:out value="${lv.reason}" /></td>
                                                    <td><span class="badge ${lv.status == 'APPROVED' ? 'bg-success' : (lv.status == 'REJECTED' ? 'bg-danger' : 'bg-warning-subtle text-warning-emphasis')}"><c:out value="${lv.status}" /></span></td>
                                                    <td>
                                                        <c:if test="${lv.status == 'PENDING'}">
                                                            <div class="d-flex gap-1">
                                                                <form action="${staffBase}" method="post" class="m-0">
                                                                    <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                                                    <input type="hidden" name="action" value="reviewLeave">
                                                                    <input type="hidden" name="tab" value="requests">
                                                                    <input type="hidden" name="week" value="${weekStart}">
                                                                    <input type="hidden" name="leaveId" value="${lv.id}">
                                                                    <input type="hidden" name="decision" value="approve">
                                                                    <button type="submit" class="btn btn-sm btn-bm-primary">Duyệt</button>
                                                                </form>
                                                                <form action="${staffBase}" method="post" class="m-0">
                                                                    <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                                                    <input type="hidden" name="action" value="reviewLeave">
                                                                    <input type="hidden" name="tab" value="requests">
                                                                    <input type="hidden" name="week" value="${weekStart}">
                                                                    <input type="hidden" name="leaveId" value="${lv.id}">
                                                                    <input type="hidden" name="decision" value="reject">
                                                                    <button type="submit" class="btn btn-sm btn-outline-danger">Từ chối</button>
                                                                </form>
                                                            </div>
                                                        </c:if>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                            <c:if test="${empty leaves}"><tr><td colspan="7" class="text-center text-muted py-4">Chưa có nguyện vọng nghỉ phép nào.</td></tr></c:if>
                                        </tbody>
                                    </table>
                                </div>
                            </section>
                        </div>
                    </div>
                </c:when>

                <%-- ==================== TAB 4: ĐỊNH MỨC BỆNH NHÂN & TRẠNG THÁI NHÂN SỰ ==================== --%>
                <c:otherwise>
                    <section class="card-medical">
                        <div class="p-3 border-bottom"><h5 class="fs-6 fw-bold mb-0">Cấu hình định mức bệnh nhân tối đa (max_patients) &amp; trạng thái làm việc</h5></div>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead><tr><th>Mã NV</th><th>Họ tên</th><th>Vai trò</th><th>Đang phụ trách</th><th>Định mức tối đa</th><th>Trạng thái làm việc</th><th>Lưu</th></tr></thead>
                                <tbody>
                                    <c:forEach var="st" items="${staffList}">
                                        <tr>
                                            <td><c:out value="${st.staffCode}" /></td>
                                            <td><strong><c:out value="${st.fullName}" /></strong><div class="small text-muted"><c:out value="${st.email}" /></div></td>
                                            <td><span class="badge bg-primary-subtle text-primary"><c:out value="${roleLabels[st.roleName]}" /></span></td>
                                            <td>${st.currentPatients} BN</td>
                                            <td colspan="3">
                                                <form action="${staffBase}" method="post" class="d-flex flex-wrap gap-2 align-items-center m-0">
                                                    <input type="hidden" name="csrfToken" value="${sessionScope.staffToken}">
                                                    <input type="hidden" name="action" value="updateStaffConfig">
                                                    <input type="hidden" name="tab" value="staff">
                                                    <input type="hidden" name="week" value="${weekStart}">
                                                    <input type="hidden" name="staffId" value="${st.id}">
                                                    <input type="number" name="maxPatients" min="0" max="50" class="form-control form-control-sm" style="width:90px;" value="${st.maxPatients}" placeholder="Không giới hạn">
                                                    <select name="employmentStatus" class="form-select form-select-sm" style="width:165px;">
                                                        <c:forEach var="emp" items="${empLabels}">
                                                            <option value="${emp.key}" ${st.employmentStatus == emp.key ? 'selected' : ''}><c:out value="${emp.value}" /></option>
                                                        </c:forEach>
                                                    </select>
                                                    <button type="submit" class="btn btn-sm btn-bm-primary">Lưu</button>
                                                </form>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </section>
                </c:otherwise>
            </c:choose>
        </c:if>
    </main>
</div>

<script src="${pageContext.request.contextPath}/assets/js/shift-swap.js"></script>
<script>
document.addEventListener('DOMContentLoaded', function () {
    const cbs = () => Array.from(document.querySelectorAll('.care-room-cb'));
    document.getElementById('selectAllCareRooms')?.addEventListener('click', () => cbs().forEach(cb => { cb.checked = true; }));
    document.getElementById('clearAllCareRooms')?.addEventListener('click', () => cbs().forEach(cb => { cb.checked = false; }));

    // Tự lọc danh sách nhân viên theo vai trò được chọn ở form Phân công theo phòng
    const roleSelect = document.getElementById('roomStaffRole');
    const memberSelect = document.getElementById('roomStaffMember');
    function filterMembersByRole() {
        if (!roleSelect || !memberSelect) return;
        const role = roleSelect.value;
        Array.from(memberSelect.options).forEach(opt => {
            if (!opt.value) return;
            const match = opt.dataset.role === role;
            opt.hidden = !match;
            opt.disabled = !match;
        });
        if (memberSelect.selectedOptions[0]?.disabled) memberSelect.value = '';
    }
    roleSelect?.addEventListener('change', filterMembersByRole);
    filterMembersByRole();
});
</script>
<jsp:include page="/views/common/footer.jsp" />
