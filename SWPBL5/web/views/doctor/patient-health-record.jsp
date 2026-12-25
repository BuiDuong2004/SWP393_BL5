<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Hồ sơ y tế của bệnh nhân" />
</jsp:include>

<div class="d-flex dscc-layout">
    <jsp:include page="/views/common/sidebar.jsp">
        <jsp:param name="activeMenu" value="doctor-patients" />
    </jsp:include>

    <main class="flex-grow-1 p-4 dscc-main">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <h4 class="fw-bold text-primary mb-0">HỒ SƠ Y TẾ CỦA BỆNH NHÂN</h4>
        </div>

        <c:if test="${not empty error}">
                          <div class="alert alert-danger mb-4"><c:out value="${error}"/></div>
                      </c:if>

                      <div class="card-medical mb-4">
                          <form method="get" action="${pageContext.request.contextPath}/doctor/patients" class="p-3 row g-3 align-items-end">
                              <div class="col-md-5">
                                  <label class="form-label fw-semibold small text-muted mb-1">Tìm kiếm</label>
                                  <div class="input-group">
                                      <span class="input-group-text bg-white"><i class="bi bi-search text-muted"></i></span>
                                      <input type="text" name="q" value="<c:out value='${param.q}'/>" class="form-control"
                                             placeholder="Tên bệnh nhân, mã BN, người gửi, tiêu đề...">
                                  </div>
                              </div>
                              <div class="col-md-2">
                                  <label class="form-label fw-semibold small text-muted mb-1">Gửi từ ngày</label>
                                  <input type="date" name="from" value="${param.from}" class="form-control">
                              </div>
                              <div class="col-md-2">
                                  <label class="form-label fw-semibold small text-muted mb-1">Đến ngày</label>
                                  <input type="date" name="to" value="${param.to}" class="form-control">
                              </div>
                              <div class="col-md-3 d-flex gap-2">
                                  <button class="btn btn-bm-primary flex-grow-1" type="submit">
                                      <i class="bi bi-funnel me-1"></i>Tìm
                                  </button>
                                  <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/doctor/patients" title="Xóa lọc">
                                      <i class="bi bi-arrow-counterclockwise"></i>
                                  </a>
                              </div>
                          </form>
                      </div>

                      <div class="card-medical mb-4">
                          <div class="card-medical-header d-flex justify-content-between align-items-center">
                              <span><i class="bi bi-folder2-open me-2"></i>HỒ SƠ NHẬP VIỆN</span>
                              <span class="badge bg-primary-subtle text-primary rounded-pill">${requestList.size()} hồ sơ</span>
                          </div>
                          <div class="table-responsive">
                              <table class="table table-sm table-hover align-middle mb-0">
                                  <thead class="table-light">
                                      <tr>
                                          <th class="ps-3" style="width:70px">#</th>
                                          <th>Bệnh nhân</th>
                                          <th>Người gửi</th>
                                          <th>Ngày gửi</th>
                                          <th class="text-end pe-3" style="width:100px"></th>
                                      </tr>
                                  </thead>
                                  <tbody>
                                      <c:forEach var="r" items="${requestList}">
                                          <c:url var="viewUrl" value="/doctor/patients">
                                              <c:param name="requestId" value="${r.id}"/>
                                              <c:param name="q" value="${param.q}"/>
                                              <c:param name="from" value="${param.from}"/>
                                              <c:param name="to" value="${param.to}"/>
                                          </c:url>
                                          <tr class="${r.id == param.requestId ? 'table-primary bg-opacity-10' : ''}">
                                              <td class="ps-3 text-muted fw-semibold">#${r.id}</td>
                                              <td>
                                                  <span class="fw-medium"><c:out value="${r.patientName}"/></span>
                                                  <span class="badge bg-light text-secondary border ms-1"><c:out value="${r.patientCode}"/></span>
                                              </td>
                                              <td><c:out value="${r.familyName}"/></td>
                                              <td><fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy"/></td>
                                              <td class="text-end pe-3">
                                                  <a class="btn btn-sm ${r.id == param.requestId ? 'btn-primary' : 'btn-outline-primary'}" href="${viewUrl}">
                                                      <i class="bi bi-eye me-1"></i>Xem
                                                  </a>
                                              </td>
                                          </tr>
                                      </c:forEach>
                                      <c:if test="${empty requestList}">
                                          <tr><td colspan="5" class="text-center text-muted py-4">Không có hồ sơ phù hợp.</td></tr>
                                      </c:if>
                                  </tbody>
                              </table>
                          </div>
                      </div>

        <c:choose>
            <c:when test="${empty req}">
                <div class="card-medical">
                    <div class="p-4 text-muted">Chọn một hồ sơ ở trên để xem thông tin nhập viện và hồ sơ bệnh án.</div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="card-medical mb-4">
                    <div class="card-medical-header">
                        <span><i class="bi bi-file-medical-fill me-2"></i>THÔNG TIN ĐĂNG KÝ NHẬP VIỆN</span>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-sm table-hover align-middle mb-0">
                            <tr><th class="ps-3 py-2 text-muted fw-semibold" style="width:240px">Bệnh nhân</th><td class="py-2 fw-medium"><c:out value="${req.patientName}"/></td></tr>
                            <tr><th class="ps-3 py-2 text-muted fw-semibold">Ngày sinh</th><td class="py-2"><fmt:formatDate value="${req.patientDob}" pattern="dd/MM/yyyy"/></td></tr>
                            <tr><th class="ps-3 py-2 text-muted fw-semibold">Giới tính</th><td class="py-2">
                                <c:choose><c:when test="${req.patientGender == 'M'}">Nam</c:when>
                                    <c:when test="${req.patientGender == 'F'}">Nữ</c:when><c:otherwise>Khác</c:otherwise></c:choose></td></tr>
                            <tr><th class="ps-3 py-2 text-muted fw-semibold">Ngày muốn nhập viện</th><td class="py-2"><fmt:formatDate value="${req.desiredAdmitDate}" pattern="dd/MM/yyyy"/></td></tr>
                            <tr><th class="ps-3 py-2 text-muted fw-semibold">Hình thức lưu trú</th><td class="py-2">
                                <span class="badge ${req.stayType == 'SHORT_TERM' ? 'bg-info-subtle text-info' : 'bg-primary-subtle text-primary'}">
                                    ${req.stayType == 'SHORT_TERM' ? 'Ngắn ngày' : 'Lâu dài'}
                                </span>
                            </td></tr>
                            <tr><th class="ps-3 py-2 text-muted fw-semibold">Dự kiến rời viện</th><td class="py-2"><fmt:formatDate value="${req.expectedDepartureDate}" pattern="dd/MM/yyyy"/></td></tr>
                            <tr><th class="ps-3 py-2 text-muted fw-semibold">Giường mong muốn</th><td class="py-2"><c:out value="${req.preferredBedLabel}"/></td></tr>
                            <tr><th class="ps-3 py-2 text-muted fw-semibold">Tiêu đề</th><td class="py-2 fw-medium"><c:out value="${req.title}"/></td></tr>
                            <tr><th class="ps-3 py-2 text-muted fw-semibold">Nội dung</th><td class="py-2" style="white-space:pre-wrap"><c:out value="${req.contentBody}"/></td></tr>
                            <tr><th class="ps-3 py-2 text-muted fw-semibold">Người gửi (gia đình)</th><td class="py-2"><c:out value="${req.familyName}"/> <span class="text-muted ms-2"><i class="bi bi-telephone me-1"></i><c:out value="${req.familyPhone}"/></span></td></tr>
                        </table>
                    </div>
                </div>

                <div class="card-medical mb-3">
                    <div class="card-medical-header d-flex justify-content-between align-items-center">
                        <span><i class="bi bi-clipboard2-pulse-fill me-2"></i>HỒ SƠ BỆNH ÁN (MẪU SỐ 03)</span>
                        <c:if test="${req.hasAttachment}">
                            <a class="btn btn-sm btn-outline-primary"
                               href="${pageContext.request.contextPath}/doctor/patient-health/file?requestId=${req.id}">
                                <i class="bi bi-file-earmark-word me-1"></i>Tải file Word gốc
                            </a>
                        </c:if>
                    </div>
                    <c:choose>
                        <c:when test="${empty exam}">
                            <div class="p-4 text-muted text-center">Gia đình chưa tải lên hồ sơ bệnh án.</div>
                        </c:when>
                                                <c:otherwise>
                                                    <c:if test="${not empty sessionScope.flashErr}">
                                                        <div class="alert alert-danger py-2 m-3"><c:out value="${sessionScope.flashErr}"/></div>
                                                        <c:remove var="flashErr" scope="session"/>
                                                    </c:if>
                                                    <c:if test="${not empty sessionScope.flashOk}">
                                                        <div class="alert alert-success py-2 m-3"><c:out value="${sessionScope.flashOk}"/></div>
                                                        <c:remove var="flashOk" scope="session"/>
                                                    </c:if>

                                                    <div class="table-responsive">
                                                        <table class="table table-sm table-bordered align-middle mb-0">
                                                            <c:set var="lastGroup" value=""/>
                                                            <c:forEach items="${fields}" var="f">
                                                                <c:if test="${f.group != lastGroup}">
                                                                    <tr class="table-light"><th colspan="3" class="ps-3"><c:out value="${f.group}"/></th></tr>
                                                                    <c:set var="lastGroup" value="${f.group}"/>
                                                                </c:if>
                                                                <tr>
                                                                    <td class="ps-3 py-2 text-muted fw-medium" style="width:240px"><c:out value="${f.label}"/></td>
                                                                    <td class="py-2">
                                                                        <span id="view-${f.key}" style="white-space:pre-wrap"><c:choose>
                                                                            <c:when test="${f.check}">
                                                                                <span class="badge ${exam[f.key] == '1' ? 'bg-success-subtle text-success' : 'bg-secondary-subtle text-secondary'}">
                                                                                    ${exam[f.key] == '1' ? '☑ Có' : '☐ Không'}
                                                                                </span>
                                                                            </c:when>
                                                                            <c:otherwise><c:out value="${exam[f.key]}"/></c:otherwise>
                                                                        </c:choose></span>

                                                                        <form id="edit-${f.key}" method="post" style="display:none"
                                                                              action="${pageContext.request.contextPath}/doctor/patient-health/update">
                                                                            <input type="hidden" name="requestId" value="${req.id}"/>
                                                                            <input type="hidden" name="key" value="${f.key}"/>
                                                                            <div class="input-group input-group-sm">
                                                                                <c:choose>
                                                                                    <c:when test="${f.check}">
                                                                                        <select name="value" class="form-select">
                                                                                            <option value="1" ${exam[f.key] == '1' ? 'selected' : ''}>Có</option>
                                                                                            <option value="0" ${exam[f.key] != '1' ? 'selected' : ''}>Không</option>
                                                                                        </select>
                                                                                    </c:when>
                                                                                                                                                <c:when test="${f.key == 'phan_loai_the_luc' || f.key == 'phan_loai_suc_khoe'}">
                                                                                                                                                    <select name="value" class="form-select">
                                                                                                                                                        <option value="">-- Chọn loại --</option>
                                                                                                                                                        <c:forEach begin="1" end="5" var="n">
                                                                                                                                                            <option value="Loại ${n}"
                                                                                                                                                                ${exam[f.key] == 'Loại '.concat(n) || exam[f.key] == n.toString() ? 'selected' : ''}>Loại ${n}</option>
                                                                                                                                                        </c:forEach>
                                                                                                                                                    </select>
                                                                                                                                                </c:when>
                                                                                    <c:when test="${f.max > 100}">
                                                                                        <textarea name="value" class="form-control" rows="3"
                                                                                                  maxlength="${f.max}"><c:out value="${exam[f.key]}"/></textarea>
                                                                                    </c:when>
                                                                                    <c:otherwise>
                                                                                        <input type="text" name="value" class="form-control"
                                                                                               maxlength="${f.max}" value="<c:out value='${exam[f.key]}'/>"/>
                                                                                    </c:otherwise>
                                                                                </c:choose>
                                                                                <button type="submit" class="btn btn-primary">Lưu</button>
                                                                                <button type="button" class="btn btn-outline-secondary"
                                                                                        onclick="toggleEdit('${f.key}', false)">Hủy</button>
                                                                            </div>
                                                                        </form>
                                                                    </td>
                                                                    <td class="text-end pe-3" style="width:80px">
                                                                        <button type="button" id="btn-${f.key}" class="btn btn-sm btn-outline-primary"
                                                                                onclick="toggleEdit('${f.key}', true)">Sửa</button>
                                                                    </td>
                                                                </tr>
                                                            </c:forEach>
                                                        </table>
                                                    </div>
                                                    <div class="px-3 py-2 border-top bg-light small text-muted">
                                                        <i class="bi bi-paperclip me-1"></i>File: <span class="fw-medium"><c:out value="${exam.original_file_name}"/></span> · tải lên lúc ${exam.uploaded_at}
                                                    </div>

                                                    <script>
                                                        function toggleEdit(key, on) {
                                                            document.getElementById('view-' + key).style.display = on ? 'none' : '';
                                                            document.getElementById('edit-' + key).style.display = on ? '' : 'none';
                                                            document.getElementById('btn-' + key).style.display = on ? 'none' : '';
                                                        }
                                                    </script>
                                                </c:otherwise>
                    </c:choose>
                </div>
            </c:otherwise>
        </c:choose>
    </main>
</div>

<jsp:include page="/views/common/footer.jsp" />