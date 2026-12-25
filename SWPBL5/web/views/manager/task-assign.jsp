<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Phân công & theo dõi tiến độ" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="manager-task-assign" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div>
                <h4 class="fw-bold text-primary mb-0">PHÂN CÔNG &amp; THEO DÕI TIẾN ĐỘ</h4>
            </div>
            <form method="get" class="d-flex align-items-center gap-2">
                <label class="form-label small fw-medium mb-0 text-nowrap">Ngày:</label>
                <input type="date" name="date" value="${date}" class="form-control form-control-sm dscc-date-filter" onchange="this.form.submit()">
            </form>
        </div>

        <c:if test="${param.r == 'reassigned'}"><div class="alert alert-success mb-4"><i class="bi bi-check-circle-fill me-2"></i>Đã đổi người phụ trách.</div></c:if>
        <c:if test="${param.r == 'created'}"><div class="alert alert-success mb-4"><i class="bi bi-check-circle-fill me-2"></i>Đã giao nhiệm vụ mới.</div></c:if>
        <c:if test="${param.r == 'locked'}"><div class="alert alert-warning mb-4"><i class="bi bi-exclamation-triangle-fill me-2"></i>Nhiệm vụ đã kết thúc, không đổi người được.</div></c:if>
        <c:if test="${param.r == 'invalid'}"><div class="alert alert-danger mb-4"><i class="bi bi-x-circle-fill me-2"></i>Dữ liệu không hợp lệ.</div></c:if>
        <c:if test="${param.r == 'conflict'}"><div class="alert alert-danger mb-4"><i class="bi bi-x-circle-fill me-2"></i>Nhân viên đã có việc trong giờ này, vui lòng chỉnh sửa.</div></c:if>
        <c:if test="${param.r == 'tpl-created'}"><div class="alert alert-success">Đã tạo nhiệm vụ lặp lại.</div></c:if>
        <c:if test="${param.r == 'tpl-stopped'}"><div class="alert alert-success">Đã dừng nhiệm vụ lặp lại.</div></c:if>
        <div class="card-medical mb-4">
            <div class="card-medical-header">
                <span><i class="bi bi-bar-chart-line-fill me-2"></i>TIẾN ĐỘ TRONG NGÀY</span>
                <span class="badge bg-primary-subtle text-primary">${done}/${total} nhiệm vụ hoàn thành</span>
            </div>
            <div class="p-3">
                <div class="progress" style="height: 22px;">
                    <div class="progress-bar bg-success fw-semibold" style="width:${percent}%">${percent}%</div>
                </div>
            </div>
        </div>

        <div class="card-medical mb-4">
            <div class="card-medical-header">
                <span><i class="bi bi-list-task me-2"></i>DANH SÁCH NHIỆM VỤ</span>
                <span class="badge bg-primary-subtle text-primary">${total} nhiệm vụ</span>
            </div>
            <div class="p-3">
                <div class="table-responsive">
                    <table class="table table-medical table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Giờ</th>
                                <th>Bệnh nhân</th>
                                <th>Nhiệm vụ</th>
                                <th>Trạng thái</th>
                                <th>Người phụ trách</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="t" items="${tasks}">
                                <tr>
                                    <td class="fw-semibold text-primary"><fmt:formatDate value="${t.scheduled_at}" pattern="HH:mm"/></td>
                                    <td><c:out value="${t.patient_name}"/></td>
                                    <td><c:out value="${t.title}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${t.status == 'PENDING'}"><span class="badge bg-warning-subtle text-warning-emphasis">PENDING</span></c:when>
                                            <c:when test="${t.status == 'IN_PROGRESS'}"><span class="badge bg-info-subtle text-info-emphasis">IN_PROGRESS</span></c:when>
                                            <c:when test="${t.status == 'DONE'}"><span class="badge bg-success-subtle text-success">DONE</span></c:when>
                                            <c:when test="${t.status == 'REFUSED' || t.status == 'MISSED'}"><span class="badge bg-danger-subtle text-danger">${t.status}</span></c:when>
                                            <c:otherwise><span class="badge bg-secondary-subtle text-secondary-emphasis">${t.status}</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${t.status == 'PENDING' || t.status == 'IN_PROGRESS'}">
                                                <form method="post" action="${ctx}/manager/task-assign" class="m-0">
                                                    <input type="hidden" name="taskId" value="${t.id}">
                                                    <input type="hidden" name="date" value="${date}">
                                                    <select name="staffId" class="form-select form-select-sm" onchange="this.form.submit()">
                                                        <c:forEach var="s" items="${staff}">
                                                            <option value="${s.id}" ${s.id == t.assigned_staff_id ? 'selected' : ''}><c:out value="${s.full_name}"/> (${s.role_name})</option>
                                                        </c:forEach>
                                                    </select>
                                                </form>
                                            </c:when>
                                            <c:otherwise><c:out value="${t.staff_name}"/></c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty tasks}">
                                <tr>
                                    <td colspan="5" class="text-center text-muted py-4">Không có nhiệm vụ.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <div class="card-medical mb-3">
            <div class="card-medical-header">
                <span><i class="bi bi-plus-circle-fill me-2"></i>GIAO NHIỆM VỤ MỚI</span>
            </div>
            <form method="post" action="${ctx}/manager/task-assign" class="p-3 row g-3 align-items-end">
                <input type="hidden" name="action" value="create">
                <input type="hidden" name="date" value="${date}">
                <div class="col-md-3">
                    <label class="form-label small fw-medium mb-1">Bệnh nhân</label>
                    <select name="patientId" id="assignPatientSelect" class="form-select" required>
                        <option value="">-- Bệnh nhân --</option>
                        <c:forEach var="p" items="${patients}">
                            <option value="${p.id}" data-staff-ids="${p.room_staff_ids}"
                                    <c:if test="${draft.patientId == p.id.toString()}">selected</c:if>>
                                <c:out value="${p.full_name}"/> (<c:out value="${p.patient_code}"/>)
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-medium mb-1">Tên nhiệm vụ</label>
                    <input type="text" name="title" maxlength="200" value="<c:out value='${draft.title}'/>" class="form-control" placeholder="Tên nhiệm vụ" required>
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-medium mb-1">Thời gian dự kiến</label>
                    <input type="datetime-local" name="scheduledAt" value="${not empty draft.scheduledAt ? draft.scheduledAt : defaultAt}" class="form-control" required>
                </div>
                <div class="col-md-2">
                    <label class="form-label small fw-medium mb-1">Người phụ trách</label>
                    <select name="staffId" id="assignStaffSelect" class="form-select" required>
                    <option value="">-- Người chăm sóc --</option>
                        <c:forEach var="s" items="${staff}"><option value="${s.id}"><c:out value="${s.full_name}"/> (${s.role_name})</option></c:forEach>
                    </select>
                </div>
                <div class="col-md-1 d-grid">
                    <button class="btn btn-bm-primary" type="submit">Giao</button>
                </div>
            </form>
        </div>
        <div class="card-medical mb-4">
          <div class="card-medical-header"><i class="bi bi-arrow-repeat me-2"></i>NHIỆM VỤ LẶP LẠI HẰNG NGÀY</div>

          <form method="post" action="${ctx}/manager/task-assign" class="p-3 row g-2 align-items-end">
            <input type="hidden" name="action" value="createTemplate"/>
            <input type="hidden" name="date" value="${date}"/>
            <div class="col-md-3">
              <label class="form-label small text-muted mb-1">Bệnh nhân</label>
              <select name="patientId" class="form-select" required>
                <c:forEach var="p" items="${patients}">
                  <option value="${p.id}"><c:out value="${p.full_name}"/> (<c:out value="${p.patient_code}"/>)</option>
                </c:forEach>
              </select>
            </div>
            <div class="col-md-2">
              <label class="form-label small text-muted mb-1">Loại</label>
              <select name="taskType" class="form-select">
                <option value="MONITORING">Theo dõi (đo HA, mạch...)</option>
                <option value="MOBILITY">Vận động (đi dạo...)</option>
                <option value="MEDICATION">Phát thuốc</option>
                <option value="MEAL">Ăn uống</option>
                <option value="HYGIENE">Vệ sinh</option>
                <option value="REST">Nghỉ ngơi</option>
                <option value="COGNITIVE">Nhận thức</option>
                <option value="INJECTION">Tiêm</option>
                <option value="BLOOD_SAMPLE">Lấy máu</option>
                <option value="OTHER">Khác</option>
              </select>
            </div>
            <div class="col-md-3">
              <label class="form-label small text-muted mb-1">Tên nhiệm vụ</label>
              <input type="text" name="title" class="form-control" maxlength="200" placeholder="Đo huyết áp buổi sáng" required/>
            </div>
            <div class="col-md-1">
              <label class="form-label small text-muted mb-1">Giờ</label>
              <input type="time" name="timeOfDay" value="08:00" class="form-control" required/>
            </div>
            <div class="col-md-3">
              <label class="form-label small text-muted mb-1">Người phụ trách</label>
              <select name="staffId" class="form-select" required>
                <c:forEach var="s" items="${staff}">
                  <option value="${s.id}"><c:out value="${s.full_name}"/> (${s.role_name})</option>
                </c:forEach>
              </select>
            </div>
            <div class="col-md-5">
              <label class="form-label small text-muted mb-1 d-block">Lặp vào các ngày</label>
              <c:forEach var="n" begin="1" end="7">
                <div class="form-check form-check-inline">
                  <input class="form-check-input" type="checkbox" name="days" value="${n}" id="d${n}" checked/>
                  <label class="form-check-label" for="d${n}">${n == 7 ? 'CN' : 'T'.concat(n + 1)}</label>
                </div>
              </c:forEach>
            </div>
            <div class="col-md-2">
              <label class="form-label small text-muted mb-1">Từ ngày</label>
              <input type="date" name="startDate" value="${date}" class="form-control" required/>
            </div>
            <div class="col-md-2">
              <label class="form-label small text-muted mb-1">Đến ngày (tùy chọn)</label>
              <input type="date" name="endDate" class="form-control"/>
            </div>
            <div class="col-md-3">
              <button type="submit" class="btn btn-bm-primary w-100"><i class="bi bi-plus-circle me-1"></i>Tạo nhiệm vụ lặp lại</button>
            </div>
          </form>

          <div class="table-responsive">
            <table class="table table-sm table-bordered align-middle mb-0">
              <thead class="table-light">
                <tr><th class="ps-3">Giờ</th><th>Bệnh nhân</th><th>Nhiệm vụ</th><th>Ngày lặp</th><th>Người phụ trách</th><th>Thời hạn</th><th style="width:90px"></th></tr>
              </thead>
              <tbody>
                <c:forEach var="t" items="${templates}">
                  <tr>
                    <td class="ps-3"><fmt:formatDate value="${t.time_of_day}" pattern="HH:mm"/></td>
                    <td><c:out value="${t.patient_name}"/></td>
                    <td><c:out value="${t.title}"/></td>
                    <td>${t.days_of_week == '1,2,3,4,5,6,7' ? 'Hằng ngày' : t.days_of_week}</td>
                    <td><c:out value="${t.staff_name}"/></td>
                    <td>
                      <fmt:formatDate value="${t.start_date}" pattern="dd/MM/yyyy"/> →
                      <c:choose>
                        <c:when test="${empty t.end_date}">không giới hạn</c:when>
                        <c:otherwise><fmt:formatDate value="${t.end_date}" pattern="dd/MM/yyyy"/></c:otherwise>
                      </c:choose>
                    </td>
                    <td class="text-center">
                      <form method="post" action="${ctx}/manager/task-assign" onsubmit="return confirm('Dừng nhiệm vụ lặp lại này?');">
                        <input type="hidden" name="action" value="stopTemplate"/>
                        <input type="hidden" name="templateId" value="${t.id}"/>
                        <input type="hidden" name="date" value="${date}"/>
                        <button class="btn btn-sm btn-outline-danger">Dừng</button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
                <c:if test="${empty templates}">
                  <tr><td colspan="7" class="text-center text-muted py-3">Chưa có nhiệm vụ lặp lại.</td></tr>
                </c:if>
              </tbody>
            </table>
          </div>
        </div>
    </main>
</div>
<script>
    (function () {
        var patientSel = document.getElementById('assignPatientSelect');
        var staffSel = document.getElementById('assignStaffSelect');
        if (!patientSel || !staffSel) return;
        var allStaffOptions = Array.prototype.slice.call(staffSel.options).map(function (o) {
            return { value: o.value, text: o.text };
        });
        patientSel.addEventListener('change', function () {
            var opt = patientSel.options[patientSel.selectedIndex];
            var raw = opt ? (opt.getAttribute('data-staff-ids') || '') : '';
            var allowed = raw ? raw.split(',').filter(Boolean) : [];
            staffSel.innerHTML = '';
            if (!patientSel.value) {
                allStaffOptions.forEach(function (s) {
                    var o = document.createElement('option');
                    o.value = s.value;
                    o.textContent = s.text;
                    staffSel.appendChild(o);
                });
                return;
            }
            var list = allStaffOptions.filter(function (s) { return allowed.indexOf(s.value) !== -1; });
            if (list.length === 0) {
                var emptyOpt = document.createElement('option');
                emptyOpt.value = '';
                emptyOpt.textContent = 'None';
                staffSel.appendChild(emptyOpt);
                return;
            }
            list.forEach(function (s) {
                var o = document.createElement('option');
                o.value = s.value;
                o.textContent = s.text;
                staffSel.appendChild(o);
            });
        });
        if (patientSel.value) {
            patientSel.dispatchEvent(new Event('change'));
            var draftStaffId = '<c:out value="${draft.staffId}"/>';
            if (draftStaffId) staffSel.value = draftStaffId;
        }
    })();
</script>
<jsp:include page="/views/common/footer.jsp"/>