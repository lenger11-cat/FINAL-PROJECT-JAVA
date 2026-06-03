<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="model.CauHoiQuiz" %>
<%@ page import="model.TuVung" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Time-Attack Quiz</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        body {
            /* Áp dụng ảnh nền pic.jpg giống trang user_home */
            background-image: linear-gradient(rgba(244, 249, 249, 0.85), rgba(244, 249, 249, 0.9)), url('images/pic.jpg');
            background-size: cover;
            background-position: center;
            background-attachment: fixed;
        }
        .quiz-container { max-width: 800px; margin: 40px auto; position: relative; }
        .question-box { background: rgba(255, 255, 255, 0.95); padding: 25px; border-radius: 12px; margin-bottom: 20px; box-shadow: var(--shadow); }
        .option-label { display: block; padding: 12px 15px; border: 2px solid #E0E7FF; border-radius: 8px; margin-bottom: 10px; cursor: pointer; transition: 0.2s; background: white; }
        .option-label:hover { background: #f4f9f9; border-color: var(--primary-pastel); }
        input[type="radio"] { margin-right: 10px; transform: scale(1.2); }

        /* CSS LÀM ĐỒNG HỒ TRÔI NỔI (STICKY) */
        #timer {
            position: sticky;
            top: 20px; /* Luôn cách mép trên màn hình 20px khi cuộn */
            z-index: 1000;
            background: white;
            padding: 15px 30px;
            border-radius: 50px;
            box-shadow: 0 10px 25px rgba(214, 48, 49, 0.2);
            font-size: 24px;
            font-weight: bold;
            color: #d63031;
            text-align: center;
            margin-bottom: 30px;
            border: 2px solid #ff7675;
        }
    </style>
</head>
<body>
<div class="quiz-container">
    <h1 style="text-align: center; color: #0984e3; margin-bottom: 20px; font-weight: 800;"><i class="bi bi-controller"></i> Time-Attack Quiz</h1>

    <div id="timer"><i class="bi bi-alarm"></i> Thời gian còn lại: <span>60</span> giây</div>

    <form id="quizForm" action="SubmitQuizServlet" method="POST">
        <%
            List<CauHoiQuiz> questions = (List<CauHoiQuiz>) session.getAttribute("quizQuestions");
            if (questions != null) {
                for (int i = 0; i < questions.size(); i++) {
                    CauHoiQuiz q = questions.get(i);
                    boolean isEngToVie = q.isEngToVie(); // Lấy cờ để xem câu này hỏi tiếng gì
        %>
        <div class="question-box">
            <h3 style="margin-bottom: 15px;">
                <i class="bi bi-patch-question-fill" style="color: #00b894;"></i>
                Câu <%= i + 1 %>: Từ "<span style="color: #d35400;">
                        <%= isEngToVie ? q.getTuDung().getTuKhoa() : q.getTuDung().getYNghia() %>
                    </span>" có nghĩa là gì?
            </h3>

            <% for (TuVung option : q.getDanhSachDapAn()) { %>
            <label class="option-label">
                <input type="radio" name="ans_<%= q.getTuDung().getId() %>" value="<%= option.getId() %>">
                <%= isEngToVie ? option.getYNghia() : option.getTuKhoa() %>
            </label>
            <% } %>
        </div>
        <%      }
        } %>

        <button type="submit" class="btn" style="background: #00b894; color: white; font-size: 18px; padding: 15px; box-shadow: 0 5px 15px rgba(0, 184, 148, 0.4);"><i class="bi bi-send-check-fill"></i> Nộp Bài Ngay</button>
    </form>
</div>

<script>
    let timeLeft = 60;
    let timerDisplay = document.querySelector("#timer span");

    let countdown = setInterval(function() {
        timeLeft--;
        timerDisplay.innerText = timeLeft;

        if (timeLeft <= 0) {
            clearInterval(countdown);
            document.getElementById("quizForm").submit();
        }
    }, 1000);
</script>
</body>
</html>