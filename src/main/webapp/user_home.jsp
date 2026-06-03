<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.NguoiDung" %>
<%@ page import="model.TuVung" %>
<%@ page import="java.util.List" %>
<%@ page import="model.ChuDe" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Trang Chủ - Học Tập</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>
<div class="dashboard-wrapper">
    <div class="sidebar">
        <h2 style="text-align: center; margin-bottom: 30px;">
            <img src="images/lo.jpg" alt="Logo" style="width: 45px; height: 45px; border-radius: 50%; object-fit: cover; vertical-align: middle; margin-right: 8px;">
            <span class="brand-title">Vocab Learn</span>
        </h2>

        <button class="sidebar-btn ${empty selectedChuDeId ? 'active' : ''}" onclick="switchTab('user-stats', this)"><i class="bi bi-house-door-fill"></i> Tổng quan học tập</button>
        <button class="sidebar-btn ${not empty selectedChuDeId ? 'active' : ''}" onclick="switchTab('user-learn', this)"><i class="bi bi-journal-bookmark-fill"></i> Học & Flashcard</button>
        <button class="sidebar-btn" onclick="switchTab('user-quiz', this)"><i class="bi bi-stopwatch-fill"></i> Thi đố (Quiz)</button>

        <div style="margin-top: auto;">
            <a href="LogoutServlet" class="btn" style="background: #ff7675; color: white; display: block; text-align: center; text-decoration: none;">Đăng xuất</a>
        </div>
    </div>

    <div class="main-content">

        <div class="search-dict card" style="padding: 15px; margin-bottom: 25px;">
            <input type="text" id="dictInput" placeholder="Tra nhanh từ điển (Ví dụ: Multithreading, Database...)">
            <button class="btn" onclick="traTuDienAjax()" style="width: 120px;"><i class="bi bi-search"></i> Tra từ</button>
        </div>

        <div id="dictModal" class="modal-overlay">
            <div class="modal-content">
                <h2 id="modalTuKhoa" style="font-size: 32px; color: #0984e3; margin-bottom: 10px;"></h2>
                <p style="font-size: 20px; font-weight: 600; color: #d63031;" id="modalYNghia"></p>
                <p style="font-style: italic; color: var(--text-muted); margin: 20px 0; background: #f8f9fa; padding: 15px; border-radius: 10px;" id="modalViDu"></p>
                <button class="btn" onclick="document.getElementById('dictModal').style.display='none'" style="width: 150px; background: #dfe6e9; color: #2d3436;">Đóng lại</button>
            </div>
        </div>

        <div id="user-stats" class="content-section ${empty selectedChuDeId ? 'active' : ''}">

            <div class="top-header">
                <div class="user-profile">
                    <div class="profile-info">
                        <%
                            NguoiDung currentUser = (NguoiDung) session.getAttribute("currentUser");
                            String name = (currentUser != null) ? currentUser.getUsername() : "Học viên";
                            String avatarUrl = "https://api.dicebear.com/7.x/adventurer/svg?seed=" + name;
                        %>
                        <span class="user-name" style="font-weight: bold; color: var(--text-dark);">Xin chào, <%= name %>! 👋</span>
                        <span class="user-role" style="font-size: 12px; color: var(--text-muted);">USER</span>
                    </div>
                    <img src="<%= avatarUrl %>" alt="Avatar">
                </div>
            </div>

            <h1>Tiến độ của bạn</h1>

            <div class="grid-layout" style="margin-top: 20px;">
                <div class="card">
                    <h3>Từ vựng đã thuộc</h3>
                    <h2 style="color: #00b894; font-size: 36px;">${learnedWords}</h2>
                </div>
                <div class="card">
                    <h3>Từ vựng chưa học</h3>
                    <h2 style="color: #d63031; font-size: 36px;">${unlearnedWords}</h2>
                </div>
                <div class="card">
                    <h3>Điểm trung bình</h3>
                    <h2 style="color: var(--primary-hover); font-size: 36px;">
                        ${avgScore}<span style="font-size: 20px; color: var(--text-muted);">/100</span>
                    </h2>
                </div>
            </div>

            <div class="grid-layout" style="margin-top: 30px;">
                <div class="card" style="text-align: center;">
                    <h3>Tỷ lệ hoàn thành</h3>
                    <div style="position: relative; height: 250px; width: 100%; display: flex; justify-content: center; margin-top: 15px;">
                        <canvas id="progressChart"></canvas>
                    </div>
                </div>
            </div>
        </div>

        <div id="user-learn" class="content-section ${not empty selectedChuDeId ? 'active' : ''}">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
                <h1>Thư viện từ vựng</h1>
                <form action="ExportXMLServlet" method="GET">
                    <button type="submit" class="btn" style="background: #ffeaa7; color: #d35400;"><i class="bi bi-download"></i> Tải Flashcard (.XML)</button>
                </form>
            </div>

            <form action="UserHomeServlet" method="GET" style="margin-bottom: 20px;">
                <div class="search-dict">
                    <select name="chuDeId" style="flex: 1; padding: 12px 20px; border: 2px solid #E0E7FF; border-radius: 10px; font-size: 16px; outline: none; cursor: pointer;" onchange="this.form.submit()">
                        <option value="">-- Click để chọn chủ đề bạn muốn học --</option>
                        <%
                            List<ChuDe> dsChuDe = (List<ChuDe>) request.getAttribute("danhSachChuDe");
                            Integer selectedId = (Integer) request.getAttribute("selectedChuDeId");
                            if (dsChuDe != null) {
                                for (ChuDe cd : dsChuDe) {
                                    String selected = (selectedId != null && selectedId == cd.getId()) ? "selected" : "";
                        %>
                        <option value="<%= cd.getId() %>" <%= selected %>><%= cd.getTenChuDe() %></option>
                        <%      }
                        } %>
                    </select>
                </div>
            </form>

            <div class="card">
                <%
                    List<TuVung> dsTuVung = (List<TuVung>) request.getAttribute("danhSachTuVung");
                    if (dsTuVung != null && !dsTuVung.isEmpty()) {
                        // Lấy danh sách ID các từ đã học mà Servlet gửi sang
                        List<Integer> dsDaHoc = (List<Integer>) request.getAttribute("danhSachDaHoc");
                %>
                <table style="width: 100%; border-collapse: collapse; text-align: left;">
                    <thead>
                    <tr style="background-color: var(--primary-pastel); color: var(--text-dark);">
                        <th style="padding: 15px; border-radius: 8px 0 0 8px;">Từ vựng (EN)</th>
                        <th style="padding: 15px;">Ý nghĩa (VN)</th>
                        <th style="padding: 15px;">Ví dụ</th>
                        <th style="padding: 15px; border-radius: 0 8px 8px 0; text-align: center;">Trạng thái</th>
                    </tr>
                    </thead>
                    <tbody>
                    <%
                        for (TuVung tv : dsTuVung) {
                            // Kiểm tra xem từ vựng hiện tại có nằm trong list đã học chưa
                            boolean isLearned = (dsDaHoc != null && dsDaHoc.contains(tv.getId()));
                    %>
                    <tr style="border-bottom: 1px solid #eee;">
                        <td style="padding: 15px; font-weight: bold; color: #0984e3; font-size: 18px;"><%= tv.getTuKhoa() %></td>
                        <td style="padding: 15px; font-weight: 500;"><%= tv.getYNghia() %></td>
                        <td style="padding: 15px; font-style: italic; color: var(--text-muted);"><%= tv.getViDu() %></td>
                        <td style="padding: 15px; text-align: center;">
                            <% if (isLearned) { %>
                            <span style="background: #e8f8f5; color: #00b894; padding: 8px 15px; border-radius: 20px; font-size: 13px; font-weight: 600;"><i class="bi bi-check-circle-fill"></i> Đã thuộc</span>
                            <% } else { %>
                            <span style="background: #ffefef; color: #d63031; padding: 8px 15px; border-radius: 20px; font-size: 13px; font-weight: 600;"><i class="bi bi-x-circle-fill"></i> Chưa học</span>
                            <% } %>
                        </td>
                    </tr>
                    <% } %>
                    </tbody>
                </table>
                <% } else if (request.getParameter("chuDeId") != null) { %>
                <p style="text-align: center; color: var(--text-muted); padding: 30px;">Chủ đề này hiện chưa có từ vựng nào.</p>
                <% } else { %>
                <div style="text-align: center; padding: 40px;">
                    <i class="bi bi-journal-text" style="font-size: 50px; color: #dfe6e9;"></i>
                    <p style="color: var(--text-muted); margin-top: 15px;">Vui lòng chọn một chủ đề ở trên để bắt đầu học.</p>
                </div>
                <% } %>
            </div>
        </div>

        <div id="user-quiz" class="content-section">
            <h1>Time-Attack Quiz</h1>
            <div class="card" style="margin-top: 20px; text-align: center; padding: 50px 20px;">
                <h2 style="color: #d63031; margin-bottom: 15px;"><i class="bi bi-stopwatch"></i> 60 Giây Thử Thách</h2>
                <p style="color: var(--text-muted); margin-bottom: 30px;">Chọn một chủ đề để bắt đầu. Trả lời đúng để thuộc từ, trả lời sai sẽ bị mất trạng thái "Đã thuộc"!</p>

                <% String quizError = request.getParameter("error"); %>
                <% if ("not_enough_words".equals(quizError)) { %>
                <div class="alert alert-danger" style="max-width: 500px; margin: 0 auto 20px auto; text-align: center;">
                    <i class="bi bi-exclamation-triangle-fill"></i> Chủ đề này chưa đủ 4 từ vựng để tạo bài thi trắc nghiệm. Vui lòng chọn chủ đề khác!
                </div>

                <script>
                    document.addEventListener("DOMContentLoaded", function() {
                        switchTab('user-quiz', document.querySelectorAll('.sidebar-btn')[2]);
                    });
                </script>
                <% } %>
                <form action="StartQuizServlet" method="POST">
                    <select name="chuDeId" style="padding: 12px 20px; border: 2px solid #E0E7FF; border-radius: 10px; width: 300px; margin-bottom: 20px;" required>
                        <option value="">-- Chọn chủ đề thi --</option>
                        <%
                            List<ChuDe> dsChuDeQuiz = (List<ChuDe>) request.getAttribute("danhSachChuDe");
                            if (dsChuDeQuiz != null) {
                                for (ChuDe cd : dsChuDeQuiz) {
                        %>
                        <option value="<%= cd.getId() %>"><%= cd.getTenChuDe() %></option>
                        <%      }
                        } %>
                    </select>
                    <br>
                    <button type="submit" class="btn" style="width: 250px; font-size: 18px; background: #0984e3; color: white;">Bắt đầu bài thi</button>
                </form>
            </div>
        </div>

    </div>
</div>

<script>
    function switchTab(tabId, btnElement) {
        document.querySelectorAll('.content-section').forEach(sec => sec.classList.remove('active'));
        document.querySelectorAll('.sidebar-btn').forEach(btn => btn.classList.remove('active'));
        document.getElementById(tabId).classList.add('active');
        btnElement.classList.add('active');
    }

    // Vẽ biểu đồ tiến độ học tập
    const ctxProgress = document.getElementById('progressChart').getContext('2d');
    new Chart(ctxProgress, {
        type: 'doughnut',
        data: {
            labels: ['Đã thuộc', 'Chưa học'],
            datasets: [{
                data: [${learnedWords}, ${unlearnedWords}],
                backgroundColor: ['#00b894', '#ff7675'],
                borderWidth: 0,
                hoverOffset: 4
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: '70%',
            plugins: {
                legend: { position: 'bottom' }
            }
        }
    });

    // XỬ LÝ TRA TỪ ĐIỂN BẰNG FETCH API (AJAX)
    function traTuDienAjax() {
        let word = document.getElementById('dictInput').value.trim();
        if(!word) return;

        // Gọi qua TraTuServlet
        fetch('TraTuServlet?keyword=' + encodeURIComponent(word))
            .then(response => response.json())
            .then(data => {
                if(data.status === 'success') {
                    // Đổ dữ liệu vào Modal và cho nó hiện lên
                    document.getElementById('modalTuKhoa').innerText = data.tuKhoa;
                    document.getElementById('modalYNghia').innerText = data.yNghia;
                    document.getElementById('modalViDu').innerText = "Ví dụ: " + data.viDu;
                    document.getElementById('dictModal').style.display = 'flex';

                    document.getElementById('dictInput').value = '';
                } else {
                    alert('Rất tiếc, hệ thống chưa có dữ liệu cho từ vựng này!');
                }
            })
            .catch(err => console.error(err));
    }
</script>
</body>
</html>