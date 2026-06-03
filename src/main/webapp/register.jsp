<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Đăng Ký - Vocab Learn</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-wrapper">
    <div class="card auth-card">

        <div style="margin-bottom: 25px;">
            <img src="images/lo.jpg" alt="Logo" style="width: 70px; height: 70px; border-radius: 50%; object-fit: cover; margin-bottom: 10px; box-shadow: 0 4px 10px rgba(0,0,0,0.1);">
            <h1 class="brand-title" style="font-size: 30px; display: block; margin-bottom: 0;">Vocab Learn</h1>
        </div>

        <h2 style="color: var(--text-dark); font-size: 22px;">Tạo Tài Khoản Mới</h2>
        <p style="color: var(--text-muted); margin-bottom: 25px; font-size: 14px;">Bắt đầu hành trình chinh phục từ vựng</p>

        <% String error = request.getParameter("error"); %>

        <% if ("password_mismatch".equals(error)) { %>
        <div class="alert alert-danger"><i class="bi bi-x-circle-fill"></i> Mật khẩu xác nhận không khớp!</div>
        <% } else if ("username_exists".equals(error)) { %>
        <div class="alert alert-danger"><i class="bi bi-x-circle-fill"></i> Tên đăng nhập đã có người sử dụng. Vui lòng chọn tên khác!</div>
        <% } %>

        <form action="RegisterServlet" method="POST">
            <div class="input-group">
                <label>Tên đăng nhập</label>
                <input type="text" name="username" placeholder="Nhập username..." required>
            </div>
            <div class="input-group">
                <label>Mật khẩu</label>
                <input type="password" name="password" placeholder="Nhập mật khẩu..." required>
            </div>
            <div class="input-group">
                <label>Xác nhận mật khẩu</label>
                <input type="password" name="confirm_password" placeholder="Nhập lại mật khẩu..." required>
            </div>

            <button type="submit" class="btn" style="margin-top: 10px;">Đăng Ký Ngay</button>
        </form>

        <p style="margin-top: 25px; font-size: 14px;">
            Đã có tài khoản? <a href="index.jsp" style="color: #0984e3; text-decoration: none; font-weight: bold;">Đăng nhập</a>
        </p>
    </div>
</div>
</body>
</html>