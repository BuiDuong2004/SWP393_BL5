<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${not empty param.pageTitle ? param.pageTitle : 'DSCC Care Center'}" /> - DSCC System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/dscc-theme.css" rel="stylesheet">
    <c:if test="${param.pageTitle == 'Security & Audit'}">
        <link href="${pageContext.request.contextPath}/assets/css/security-audit.css" rel="stylesheet">
    </c:if>
    <c:if test="${param.bodyClass == 'dscc-auth-body dscc-login-body'}">
        <link href="${pageContext.request.contextPath}/assets/css/auth-pages.css" rel="stylesheet">
    </c:if>
    <c:if test="${param.bodyClass == 'dscc-public-home'}">
        <link href="${pageContext.request.contextPath}/assets/css/home-public.css" rel="stylesheet">
    </c:if>
    <c:if test="${param.pageTitle == 'Chia sẻ Tin tức' or param.pageTitle == 'Duyệt Tin tức' or param.pageTitle == 'Quản lý Tin tức'}">
        <link href="${pageContext.request.contextPath}/assets/css/news.css" rel="stylesheet">
    </c:if>
</head>
<body class="${param.bodyClass}">
<c:if test="${param.hideTopbar ne 'true'}">
    <header class="dscc-topbar px-3 px-lg-4 d-flex align-items-center justify-content-between">
        <div class="d-flex align-items-center gap-2">
            <c:if test="${param.hideMenu ne 'true'}">
                <button class="btn btn-sm btn-outline-light d-lg-none" type="button"
                        data-bs-toggle="offcanvas" data-bs-target="#dsccSidebar" aria-controls="dsccSidebar"
                        aria-label="Mở menu điều hướng">
                    <i class="bi bi-list fs-5"></i>
                </button>
            </c:if>
            <a href="${pageContext.request.contextPath}${empty sessionScope.currentUser ? '/' : '/home'}" class="dscc-brand">
                <span class="dscc-brand-icon"><i class="bi bi-hospital-fill"></i></span>
                <span>
                    DSCC CARE CENTER
                    <span class="dscc-brand-sub d-none d-sm-block">Hệ thống Quản lý Chăm sóc Sa sút Trí tuệ</span>
                </span>
            </a>
        </div>
        <div class="dscc-header-contact d-none d-lg-block me-auto ms-4 small text-white-50 text-nowrap">
            Liên hệ quản lý: <span class="text-white">Zalo 0972 757 184 · Gmail duongbdh2004vk@gmail.com</span>
        </div>
        <c:choose>
            <c:when test="${not empty sessionScope.currentUser}">
                <div class="d-flex align-items-center gap-2 gap-md-3">
                    <c:if test="${param.bodyClass == 'dscc-public-home' and (sessionScope.currentUser.roleName == 'DOCTOR' or sessionScope.currentUser.roleName == 'NURSE' or sessionScope.currentUser.roleName == 'CAREGIVER')}">
                        <a href="${pageContext.request.contextPath}/staff/schedule" class="btn btn-sm btn-light text-success fw-semibold text-nowrap" aria-label="Lịch trực và xin đổi ca">
                            <i class="bi bi-calendar-week me-1"></i>Lịch trực<span class="d-none d-md-inline"> &amp; Xin đổi ca</span>
                        </a>
                    </c:if>
                    <c:if test="${(sessionScope.currentUser.roleName == 'NURSE' or sessionScope.currentUser.roleName == 'CAREGIVER') and param.bodyClass ne 'dscc-public-home'}">
                        <a href="${pageContext.request.contextPath}/staff/news" class="btn btn-sm btn-light text-success fw-semibold d-inline-flex align-items-center gap-1">
                            <i class="bi bi-pencil-square"></i><span>Đăng tin</span>
                        </a>
                    </c:if>
                    <a href="${pageContext.request.contextPath}/profile" class="dscc-user-pill text-decoration-none" title="Cập nhật thông tin cá nhân">
                        <i class="bi bi-person-circle fs-6 text-white"></i>
                        <div class="d-none d-md-flex align-items-center gap-2">
                            <span class="badge bg-white bg-opacity-25 text-white border border-white border-opacity-25"><c:out value="${sessionScope.currentUser.fullName}" /></span>
                            <span class="badge bg-white text-success fw-semibold"><c:out value="${sessionScope.currentUser.roleName}" /></span>
                        </div>
                    </a>
                    <form action="${pageContext.request.contextPath}/logout" method="post" class="m-0">
                        <button type="submit" class="btn btn-sm btn-outline-light d-inline-flex align-items-center gap-1">
                            <i class="bi bi-box-arrow-right"></i>
                            <span class="d-none d-sm-inline">Đăng xuất</span>
                        </button>
                    </form>
                </div>
            </c:when>
            <c:otherwise>
                <div class="d-flex align-items-center gap-2">
                    <a class="btn btn-sm btn-outline-light" href="${pageContext.request.contextPath}/login"><i class="bi bi-box-arrow-in-right me-1"></i>Đăng nhập</a>
                    <a class="btn btn-sm btn-light text-success fw-semibold" href="${pageContext.request.contextPath}/register"><i class="bi bi-person-plus me-1"></i>Đăng ký</a>
                </div>
            </c:otherwise>
        </c:choose>
    </header>
</c:if>
