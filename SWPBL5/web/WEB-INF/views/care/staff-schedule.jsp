<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="schedBase" value="${pageContext.request.contextPath}/staff/schedule" />
<c:set var="shiftLabels" value="${{'MORNING':'Ca Sáng (06:00–14:00)','AFTERNOON':'Ca Chiều (14:00–22:00)','NIGHT':'Ca Đêm (22:00–06:00)','ALL_DAY':'Cả ngày'}}" />
<c:set var="roleLabels" value="${{'DOCTOR':'Bác sĩ','NURSE':'Y tá','CAREGIVER':'Chăm sóc viên'}}" />

<c:set var="shiftStatuses" value="${{'SCHEDULED':'Đã xếp lịch','WORKING':'Đang trực','DONE':'Đã trực','COMPLETED':'Đã trực','ABSENT':'Vắng mặt','LEAVE':'Nghỉ phép'}}" />
<jsp:include page="/views/common/header.jsp"><jsp:param name="pageTitle" value="Lịch trực & Xin đổi ca" /></jsp:include>
<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp"><jsp:param name="activeMenu" value="staff-schedule" /></jsp:include>

    <main class="flex-grow-1 p-3 p-lg-4 dscc-main" style="min-width:0;">
        <div class="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-1">Lịch trực &amp; Xin đổi ca</h4>
                <p class="text-muted mb-0">Người nhận ca đêm được nghỉ sáng hôm sau, kể cả thứ Bảy và Chủ nhật.</p>
            </div>
            <c:if test="${scheduleLoaded}">
                <div class="d-flex flex-wrap gap-2">
                    <a class="btn btn-bm-primary" href="#xin-doi-ca"><i class="bi bi-arrow-left-right me-2"></i>Xin đổi ca</a>
                    <a class="btn btn-outline-primary" href="#yeu-cau-doi-ca">Yêu cầu đã gửi và nhận</a>
                </div>
            </c:if>
        </div>

        <c:if test="${not empty scheduleSuccess}">
            <div class="alert alert-success" role="status"><i class="bi bi-check-circle me-2"></i><c:out value="${scheduleSuccess}" /></div>
        </c:if>
        <c:if test="${not empty scheduleError}">
            <div class="alert alert-danger" role="alert"><i class="bi bi-exclamation-triangle me-2"></i><c:out value="${scheduleError}" /></div>
        </c:if>

        <c:if test="${scheduleLoaded}">
            <%-- Phòng chăm sóc đang phụ trách --%>
            <section class="card-medical p-3 mb-4">
                <h6 class="fw-bold text-primary mb-2"><i class="bi bi-door-open me-2"></i>Phòng chăm sóc đang phụ trách (<c:out value="${roleLabels[me.roleName]}" />)</h6>
                <c:choose>
                    <c:when test="${not empty myRooms}">
                        <div class="d-flex flex-wrap gap-2">
                            <c:forEach var="r" items="${myRooms}">
                                <span class="badge bg-success-subtle text-success border px-3 py-2">
                                    <strong><c:out value="${r.roomCode}" /></strong> — <c:out value="${r.name}" /> (từ ${r.fromDate})
                                </span>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise><span class="small text-muted">Chưa được phân công phòng cố định.</span></c:otherwise>
                </c:choose>
            </section>

            <c:if test="${not empty restMornings}">
                <section class="card-medical p-3 mb-4">
                    <h6 class="fw-bold text-primary mb-2"><i class="bi bi-moon-stars me-2"></i>Sáng nghỉ bù sau trực đêm</h6>
                    <p class="small text-muted mb-2">Sau ca Đêm 22:00–06:00, bạn được nghỉ sáng hôm sau, kể cả khi đang phụ trách phòng vào giờ hành chính. Không cần gửi thêm đơn xin nghỉ cho buổi sáng này.</p>
                    <ul class="mb-0 small">
                        <c:forEach var="rest" items="${restMornings}">
                            <li>
                                <strong>${rest.restDate}</strong> (sau ca đêm ${rest.nightDate})
                                <c:if test="${not empty rest.roomCodes}">· Phòng phụ trách: <c:out value="${rest.roomCodes}" /></c:if>
                            </li>
                        </c:forEach>
                    </ul>
                </section>
            </c:if>

            <%-- Lịch trực cá nhân trong tuần --%>
            <section class="card-medical mb-4">
                <div class="p-3 border-bottom d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                        <h5 class="fs-6 fw-bold mb-0">Lịch làm việc của tôi (${weekStart} → ${weekEnd})</h5>
                        <span class="badge ${weekConfig.status == 'LOCKED' ? 'bg-success' : 'bg-warning-subtle text-warning-emphasis'} mt-1">
                            ${weekConfig.status == 'LOCKED' ? 'Lịch tuần đã chốt' : 'Lịch tuần đang bản nháp'}
                        </span>
                    </div>
                    <div class="d-flex flex-wrap gap-2">
                        <a class="btn btn-sm btn-outline-secondary" href="${schedBase}?week=${prevWeek}">&lt; Tuần trước</a>
                        <a class="btn btn-sm btn-outline-primary" href="${schedBase}">Tuần này</a>
                        <a class="btn btn-sm btn-outline-secondary" href="${schedBase}?week=${nextWeek}">Tuần sau &gt;</a>
                    </div>
                </div>
                <div class="p-3 border-bottom">
                    <h6 class="fw-bold mb-3">Giờ hành chính</h6>
                    <div class="row row-cols-1 row-cols-sm-2 row-cols-xl-5 g-2">
                        <c:forEach var="day" items="${officeDays}">
                            <div class="col">
                                <div class="border rounded p-2 h-100 ${day.officeStatus == 'ON_DUTY' ? '' : 'bg-light'}">
                                    <div class="fw-semibold">${day.dayLabel} <span class="small fw-normal text-muted">${day.workDate}</span></div>
                                    <c:choose>
                                        <c:when test="${day.officeStatus == 'REST'}">
                                            <span class="badge bg-info-subtle text-info-emphasis mt-2">Nghỉ bù</span>
                                            <div class="small text-muted mt-1">Sau ca đêm hôm trước</div>
                                        </c:when>
                                        <c:when test="${day.officeStatus == 'LEAVE'}">
                                            <span class="badge bg-warning-subtle text-warning-emphasis mt-2">Nghỉ phép</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-success-subtle text-success mt-2">Làm việc</span>
                                            <div class="small mt-1"><c:if test="${not empty day.roomCodes}">Phòng </c:if><c:out value="${day.roomCodes}" default="Chưa phân phòng" /></div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                    <c:if test="${empty officeDays}"><p class="small text-muted mb-0">Bạn chưa có lịch hành chính trong tuần này.</p></c:if>
                </div>
                <h6 class="fw-bold p-3 mb-0">Ca trực ngoài giờ</h6>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead><tr><th>Ngày trực</th><th>Ca trực (8 tiếng)</th><th>Khung giờ</th><th>Phòng phụ trách</th><th>Trạng thái</th><th>Ghi chú</th></tr></thead>
                        <tbody>
                            <c:forEach var="sh" items="${myShifts}">
                                <tr>
                                    <td class="fw-semibold">${sh.shiftDate}</td>
                                    <td>
                                        <c:out value="${shiftLabels[sh.shiftType]}" />
                                        <c:if test="${not empty sh.restDate}">
                                            <div class="small text-primary"><i class="bi bi-moon-stars me-1"></i>Nghỉ bù sáng ${sh.restDate}</div>
                                        </c:if>
                                    </td>
                                    <td>${sh.startTime} – ${sh.endTime}</td>
                                    <td><c:out value="${sh.roomCodes}" default="Chưa phân công" /></td>
                                    <td>
                                        <span class="badge ${sh.status == 'LEAVE' ? 'bg-warning text-dark' : 'bg-primary-subtle text-primary'}"><c:out value="${shiftStatuses[sh.status]}" default="${sh.status}" /></span>
                                        <c:if test="${sh.swapPending == 1}"><a href="#yeu-cau-doi-ca" class="d-block small">Đang chờ đổi ca</a></c:if>
                                    </td>
                                    <td><c:out value="${sh.note}" default="—" /></td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty myShifts}"><tr><td colspan="6" class="text-center text-muted py-4">Bạn chưa có ca trực ngoài giờ trong tuần này.</td></tr></c:if>
                        </tbody>
                    </table>
                </div>
            </section>

            <div class="row g-4 mb-4">
                <%-- Form đề xuất đổi ca --%>
                <div class="col-lg-6">
                    <section id="xin-doi-ca" class="card-medical p-3 h-100" style="scroll-margin-top:calc(var(--bm-topbar-height) + 1rem)">
                        <h6 class="fw-bold text-primary mb-2"><i class="bi bi-arrow-left-right me-2"></i>Xin đổi ca</h6>
                        <p class="small text-muted">Chỉ đổi hai ca đêm với nhau hoặc hai ca cùng vào cuối tuần. Sau khi đồng nghiệp cùng vai trò đồng ý và quản lý duyệt, ngày nghỉ bù chuyển sang người nhận ca đêm.</p>
                        <c:choose>
                            <c:when test="${empty mySwappableShifts}">
                                <p class="alert alert-light border mb-0">Chưa có cặp ca phù hợp trong tuần đã chọn. Hệ thống loại các ca đã bắt đầu, đang chờ đổi hoặc khiến một trong hai người phải trực sáng ngay sau ca đêm.</p>
                            </c:when>
                            <c:otherwise>
                                <form action="${schedBase}" method="post" class="row g-2" data-swap-pair>
                                    <input type="hidden" name="csrfToken" value="${sessionScope.scheduleToken}">
                                    <input type="hidden" name="action" value="requestSwap">
                                    <input type="hidden" name="week" value="${weekStart}">
                                    <div class="col-12">
                                        <label class="form-label small" for="myShiftId">Ca của tôi muốn đổi *</label>
                                        <select id="myShiftId" name="myShiftId" class="form-select form-select-sm" required>
                                            <option value="">-- Chọn ca của tôi --</option>
                                            <c:forEach var="sh" items="${mySwappableShifts}">
                                                <option value="${sh.id}" data-targets="${sh.swapTargetIds}">${sh.shiftDate} · ${shiftLabels[sh.shiftType]}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-12">
                                        <label class="form-label small" for="targetShiftId">Đổi lấy ca của đồng nghiệp (<c:out value="${roleLabels[me.roleName]}" />) *</label>
                                        <select id="targetShiftId" name="targetShiftId" class="form-select form-select-sm" required>
                                            <option value="">-- Chọn ca đồng nghiệp --</option>
                                            <c:forEach var="ps" items="${peerShifts}">
                                                <option value="${ps.id}">${ps.shiftDate} · ${shiftLabels[ps.shiftType]} · <c:out value="${ps.staffName}" /><c:if test="${not empty ps.roomCodes}"> · Phòng <c:out value="${ps.roomCodes}" /></c:if><c:if test="${not empty ps.restDate}"> · Nghỉ bù sáng ${ps.restDate}</c:if></option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-12">
                                        <label class="form-label small" for="swapReason">Lý do đổi ca *</label>
                                        <input id="swapReason" name="reason" class="form-control form-control-sm" maxlength="255" required placeholder="Nhập lý do đổi ca...">
                                    </div>
                                    <div class="col-12 mt-2">
                                        <button type="submit" class="btn btn-sm btn-bm-primary">Gửi yêu cầu đổi ca</button>
                                    </div>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </section>
                </div>

                <%-- Form đăng ký nguyện vọng nghỉ phép --%>
                <div class="col-lg-6">
                    <section class="card-medical p-3 h-100">
                        <h6 class="fw-bold text-primary mb-3"><i class="bi bi-calendar-x me-2"></i>Đăng ký nguyện vọng nghỉ</h6>
                        <form action="${schedBase}" method="post" class="row g-2">
                            <input type="hidden" name="csrfToken" value="${sessionScope.scheduleToken}">
                            <input type="hidden" name="action" value="submitLeave">
                            <input type="hidden" name="week" value="${weekStart}">
                            <div class="col-md-6">
                                <label class="form-label small" for="leaveDate">Ngày xin nghỉ *</label>
                                <input id="leaveDate" name="leaveDate" type="date" value="${weekStart}" class="form-control form-control-sm" required>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small" for="leaveShiftType">Ca xin nghỉ *</label>
                                <select id="leaveShiftType" name="shiftType" class="form-select form-select-sm">
                                    <option value="ALL_DAY">Cả ngày</option>
                                    <option value="MORNING">Ca Sáng (06-14h)</option>
                                    <option value="AFTERNOON">Ca Chiều (14-22h)</option>
                                    <option value="NIGHT">Ca Đêm (22-06h)</option>
                                </select>
                            </div>
                            <div class="col-12">
                                <label class="form-label small" for="leaveReason">Lý do *</label>
                                <input id="leaveReason" name="reason" class="form-control form-control-sm" maxlength="255" required placeholder="Ví dụ: Khám sức khỏe, việc gia đình...">
                            </div>
                            <div class="col-12 mt-2">
                                <button type="submit" class="btn btn-sm btn-outline-primary">Gửi nguyện vọng nghỉ</button>
                            </div>
                        </form>
                    </section>
                </div>
            </div>

            <%-- Danh sách yêu cầu đổi ca liên quan đến tôi --%>
            <section id="yeu-cau-doi-ca" class="card-medical mb-4" style="scroll-margin-top:calc(var(--bm-topbar-height) + 1rem)">
                <div class="p-3 border-bottom"><h6 class="fw-bold mb-0">Yêu cầu đổi ca đã gửi và nhận</h6></div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead><tr><th>Người đề nghị</th><th>Người nhận</th><th>Lý do</th><th>Trạng thái</th><th>Phản hồi</th></tr></thead>
                        <tbody>
                            <c:forEach var="sw" items="${swaps}">
                                <tr>
                                    <td><strong><c:out value="${sw.requesterName}" /></strong><div class="small text-muted">${sw.reqDate} · ${shiftLabels[sw.reqShiftType]}</div></td>
                                    <td><strong><c:out value="${sw.targetName}" /></strong><div class="small text-muted">${sw.tgtDate} · ${shiftLabels[sw.tgtShiftType]}</div></td>
                                    <td><c:out value="${sw.reason}" /></td>
                                    <td><%@ include file="../swap-status.jspf" %></td>
                                    <td>
                                        <c:if test="${sw.status == 'PENDING_PEER' and sw.targetStaffId == me.id}">
                                            <div class="d-flex gap-1">
                                                <form action="${schedBase}" method="post" class="m-0">
                                                    <input type="hidden" name="csrfToken" value="${sessionScope.scheduleToken}">
                                                    <input type="hidden" name="action" value="respondSwap">
                                                    <input type="hidden" name="week" value="${weekStart}">
                                                    <input type="hidden" name="swapId" value="${sw.id}">
                                                    <input type="hidden" name="decision" value="accept">
                                                    <button type="submit" class="btn btn-sm btn-bm-primary" ${sw.allowedPair ? '' : 'disabled'}>Đồng ý đổi</button>
                                                </form>
                                                <form action="${schedBase}" method="post" class="m-0">
                                                    <input type="hidden" name="csrfToken" value="${sessionScope.scheduleToken}">
                                                    <input type="hidden" name="action" value="respondSwap">
                                                    <input type="hidden" name="week" value="${weekStart}">
                                                    <input type="hidden" name="swapId" value="${sw.id}">
                                                    <input type="hidden" name="decision" value="decline">
                                                    <button type="submit" class="btn btn-sm btn-outline-danger">Từ chối</button>
                                                </form>
                                            </div>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty swaps}"><tr><td colspan="5" class="text-center text-muted py-3">Chưa có yêu cầu đổi ca nào.</td></tr></c:if>
                        </tbody>
                    </table>
                </div>
            </section>

            <%-- Danh sách nguyện vọng nghỉ đã gửi --%>
            <section class="card-medical">
                <div class="p-3 border-bottom"><h6 class="fw-bold mb-0">Lịch sử nguyện vọng nghỉ đã gửi</h6></div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead><tr><th>Ngày xin nghỉ</th><th>Ca</th><th>Lý do</th><th>Trạng thái</th><th>Người duyệt</th></tr></thead>
                        <tbody>
                            <c:forEach var="lv" items="${leaves}">
                                <tr>
                                    <td>${lv.leaveDate}</td>
                                    <td><c:out value="${shiftLabels[lv.shiftType]}" /></td>
                                    <td><c:out value="${lv.reason}" /></td>
                                    <td><span class="badge ${lv.status == 'APPROVED' ? 'bg-success' : (lv.status == 'REJECTED' ? 'bg-danger' : 'bg-warning-subtle text-warning-emphasis')}"><c:out value="${lv.status}" /></span></td>
                                    <td><c:out value="${lv.reviewedByName}" default="—" /></td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty leaves}"><tr><td colspan="5" class="text-center text-muted py-3">Chưa gửi nguyện vọng nghỉ nào.</td></tr></c:if>
                        </tbody>
                    </table>
                </div>
            </section>
        </c:if>
    </main>
</div>
<script src="${pageContext.request.contextPath}/assets/js/shift-swap.js"></script>
<jsp:include page="/views/common/footer.jsp" />
