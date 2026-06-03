<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Kết Quả Bài Thi</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        body {
            /* Ảnh nền mộng mơ giống các trang khác */
            background-image: linear-gradient(rgba(244, 249, 249, 0.85), rgba(244, 249, 249, 0.9)), url('images/pic.jpg');
            background-size: cover;
            background-position: center;
            background-attachment: fixed;

            /* Căn giữa popup kết quả */
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
        }

        .result-card {
            background: rgba(255, 255, 255, 0.98);
            padding: 50px 40px;
            border-radius: 20px;
            box-shadow: 0 15px 35px rgba(0,0,0,0.1);
            text-align: center;
            width: 450px;
            animation: popUp 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
        }

        @keyframes popUp {
            0% { transform: scale(0.5); opacity: 0; }
            100% { transform: scale(1); opacity: 1; }
        }

        .icon-large {
            font-size: 80px;
            margin-bottom: 20px;
        }
    </style>
</head>
<body>

<div class="result-card">
    <%
        // Lấy dữ liệu từ Servlet gửi sang
        Boolean isTimeOut = (Boolean) request.getAttribute("isTimeOut");
        Integer score = (Integer) request.getAttribute("score");
        Integer total = (Integer) request.getAttribute("total");

        if (isTimeOut != null && isTimeOut) {
    %>
    <div class="icon-large" style="color: #d63031;">
        <i class="bi bi-alarm-fill"></i>
    </div>
    <h1 style="color: #d63031; margin-bottom: 15px;">HẾT GIỜ!</h1>
    <p style="font-size: 18px; color: var(--text-muted); margin-bottom: 30px;">Hệ thống đã tự động thu bài. Tiếc quá, bạn đạt <strong>0 điểm</strong>.</p>
    <a href="UserHomeServlet" class="btn" style="background: #dfe6e9; color: #2d3436; text-decoration: none; display: inline-block; padding: 12px 30px;"><i class="bi bi-arrow-left-circle-fill"></i> Quay lại lớp học</a>

    <%
    } else {
        // Tính toán tỷ lệ đúng để đổi màu (Xanh lá nếu > 50%, Vàng nếu <= 50%)
        double percentage = (double) score / total;
        String color = percentage >= 0.5 ? "#00b894" : "#fdcb6e";
        String icon = percentage >= 0.5 ? "bi-trophy-fill" : "bi-emoji-frown-fill";
        String message = percentage >= 0.5 ? "Xuất sắc!" : "Cố gắng hơn nhé!";
    %>
    <div class="icon-large" style="color: <%= color %>;">
        <i class="bi <%= icon %>"></i>
    </div>
    <h2 style="color: <%= color %>; margin-bottom: 10px;"><%= message %></h2>
    <h1 style="font-size: 48px; color: var(--text-dark); margin: 20px 0;"><%= score %> <span style="font-size: 24px; color: var(--text-muted);">/ <%= total %></span></h1>

    <a href="UserHomeServlet" class="btn" style="background: #0984e3; color: white; text-decoration: none; display: inline-block; padding: 12px 40px; box-shadow: 0 5px 15px rgba(9, 132, 227, 0.3);"><i class="bi bi-house-door-fill"></i> Về Trang Chủ</a>
    <%
        }
    %>
</div>

</body>
</html>