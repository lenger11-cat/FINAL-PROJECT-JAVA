<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="model.ChuDe" %>
<%@ page import="model.NguoiDung" %>
<%@ page import="java.util.Map" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    <title>Admin Dashboard</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="dashboard-wrapper">
    <div class="sidebar">
        <h2 style="text-align: center; margin-bottom: 30px;">
            <img src="images/lo.jpg" alt="Logo" style="width: 45px; height: 45px; border-radius: 50%; object-fit: cover; vertical-align: middle; margin-right: 8px;">
            <span class="brand-title">Vocab Learn</span>
        </h2>
        <button class="sidebar-btn ${empty selectedVocabChuDeId && activeTab != 'users' ? 'active' : ''}" onclick="switchTab('admin-stats', this)"><i class="bi bi-bar-chart-fill"></i> Thống kê chung</button>
        <button class="sidebar-btn ${activeTab == 'users' ? 'active' : ''}" onclick="switchTab('admin-users', this)"><i class="bi bi-people-fill"></i> Quản lý User</button>
        <button class="sidebar-btn" onclick="switchTab('admin-topics', this)"><i class="bi bi-collection-fill"></i> Quản lý Chủ đề</button>
        <button class="sidebar-btn ${not empty selectedVocabChuDeId ? 'active' : ''}" onclick="switchTab('admin-vocab', this)"><i class="bi bi-spellcheck"></i> Quản lý Từ Vựng</button>
        <div style="margin-top: auto;">
            <a href="LogoutServlet" class="btn" style="background: #ff7675; color: white; display: block; text-align: center; text-decoration: none;">Đăng xuất</a>
        </div>
    </div>

    <div class="main-content">

        <div id="admin-stats" class="content-section ${empty selectedVocabChuDeId && activeTab != 'users' ? 'active' : ''}">

            <!-- THANH PROFILE TOP-RIGHT -->
            <div class="top-header">
                <div class="user-profile">
                    <div class="profile-info">
                        <%
                            NguoiDung currentUser = (NguoiDung) session.getAttribute("currentUser");
                            String name = (currentUser != null) ? currentUser.getUsername() : "Admin";
                            String role = (currentUser != null) ? currentUser.getRole() : "ADMIN";
                            String avatarUrl = "https://api.dicebear.com/7.x/adventurer/svg?seed=" + name;
                        %>
                        <span class="user-name">Xin chào, <%= name %>! 👋</span>
                        <span class="user-role"><%= role %></span>
                    </div>
                    <img src="<%= avatarUrl %>" alt="Avatar">
                </div>
            </div>

            <h1>Tổng quan hệ thống</h1>

            <!-- CÁC THẺ SỐ LIỆU THẬT -->
            <div class="grid-layout" style="margin-top: 20px;">
                <div class="card">
                    <h3>Tổng User</h3>
                    <h2 style="color: var(--primary-hover); font-size: 36px;">${totalUsers}</h2>
                </div>
                <div class="card">
                    <h3>Từ vựng hệ thống</h3>
                    <h2 style="color: #00b894; font-size: 36px;">${totalVocab}</h2>
                </div>
                <div class="card">
                    <h3>Lượt thi đố</h3>
                    <h2 style="color: #d63031; font-size: 36px;">${totalQuizzes}</h2>
                </div>
            </div>

            <!-- PHẦN BIỂU ĐỒ (CHART.JS) -->
            <div class="grid-layout" style="margin-top: 30px;">
                <div class="card" style="grid-column: span 2;">
                    <h3>Thống kê Từ vựng theo Chủ đề</h3>
                    <canvas id="vocabChart" style="max-height: 300px; margin-top: 20px;"></canvas>
                </div>
            </div>
        </div>

        <div id="admin-users" class="content-section ${activeTab == 'users' ? 'active' : ''}">
            <h1>Quản lý người dùng</h1>
            <div class="card" style="margin-top: 20px;">

                <div class="search-dict">
                    <input type="text" id="searchInput" onkeyup="filterUsers()" placeholder="Nhập tên đăng nhập để tìm nhanh...">

                    <button type="button" class="btn" onclick="document.getElementById('add-user-form').style.display='block'" style="width: auto; background: #55efc4;">+ Thêm Mới</button>
                </div>

                <table style="width: 100%; border-collapse: collapse; margin-top: 20px; text-align: left;">
                    <thead>
                    <tr style="background-color: var(--primary-pastel); color: var(--text-dark);">
                        <th style="padding: 12px; border-radius: 8px 0 0 8px;">ID</th>
                        <th style="padding: 12px;">Tên đăng nhập</th>
                        <th style="padding: 12px;">Quyền</th>
                        <th style="padding: 12px; border-radius: 0 8px 8px 0; text-align: center;">Hành động</th>
                    </tr>
                    </thead>
                    <tbody id="userTableBody">
                    <%
                        List<NguoiDung> dsUser = (List<NguoiDung>) request.getAttribute("danhSachNguoiDung");
                        if (dsUser != null && !dsUser.isEmpty()) {
                            for (NguoiDung user : dsUser) {
                    %>
                    <tr style="border-bottom: 1px solid #eee;">
                        <td style="padding: 12px;"><%= user.getId() %></td>
                        <td style="padding: 12px; font-weight: bold;"><%= user.getUsername() %></td>
                        <td style="padding: 12px;"><span style="background: #e0f7fa; color: #00acc1; padding: 4px 10px; border-radius: 20px; font-size: 12px;"><%= user.getRole() %></span></td>
                        <td style="padding: 12px; text-align: center;">
                            <button onclick="openEditForm('<%= user.getId() %>', '<%= user.getUsername() %>')" class="btn" style="background: #74b9ff; color: white; padding: 6px 12px; display: inline-block; width: auto; font-size: 14px; margin-right: 5px; border: none; cursor: pointer;">Sửa</button>
                            <a href="QuanLyUserServlet?action=delete&id=<%= user.getId() %>" onclick="return confirm('Bạn có chắc chắn muốn xóa user này không?');" class="btn" style="background: #ff7675; color: white; padding: 6px 12px; text-decoration: none; display: inline-block; width: auto; font-size: 14px;">Xóa</a>
                        </td>
                    </tr>
                    <%
                        }
                    } else {
                    %>
                    <tr><td colspan="4" style="text-align: center; padding: 20px; color: var(--text-muted);">Không có dữ liệu người dùng</td></tr>
                    <% } %>
                    </tbody>
                </table>

                <div id="add-user-form" style="display: none; margin-top: 30px; border-top: 2px dashed #E0E7FF; padding-top: 20px;">
                    <h3 style="margin-bottom: 15px; color: var(--primary-hover);">Thêm Tài Khoản Mới</h3>
                    <form action="QuanLyUserServlet?action=add" method="POST">
                        <div class="input-group">
                            <label>Tên đăng nhập</label>
                            <input type="text" name="username" required>
                        </div>
                        <div class="input-group">
                            <label>Mật khẩu</label>
                            <input type="password" name="password" required>
                        </div>
                        <button type="submit" class="btn" style="width: 150px;">Lưu</button>
                        <button type="button" onclick="document.getElementById('add-user-form').style.display='none'" class="btn" style="width: 150px; background: #dfe6e9; color: #2d3436;">Hủy</button>
                    </form>
                </div>

                <div id="edit-user-form" style="display: none; margin-top: 30px; border-top: 2px dashed #E0E7FF; padding-top: 20px;">
                    <h3 style="margin-bottom: 15px; color: #0984e3;">Sửa Thông Tin Tài Khoản</h3>
                    <form action="QuanLyUserServlet?action=edit" method="POST">
                        <input type="hidden" name="id" id="edit-user-id">

                        <div class="input-group">
                            <label>Tên đăng nhập mới</label>
                            <input type="text" name="username" id="edit-username" required>
                        </div>
                        <div class="input-group">
                            <label>Mật khẩu mới (Để trống nếu không muốn đổi)</label>
                            <input type="password" name="password" placeholder="Nhập mật khẩu mới...">
                        </div>
                        <button type="submit" class="btn" style="width: 150px; background: #0984e3; color: white;">Cập nhật</button>
                        <button type="button" onclick="document.getElementById('edit-user-form').style.display='none'" class="btn" style="width: 150px; background: #dfe6e9; color: #2d3436;">Đóng</button>
                    </form>
                </div>

            </div>
        </div>

        <div id="admin-topics" class="content-section">
            <h1>Quản lý Chủ đề</h1>
            <div class="card" style="margin-top: 20px;">

                <div style="text-align: right; margin-bottom: 20px;">
                    <button type="button" class="btn" onclick="document.getElementById('add-topic-form').style.display='block'" style="width: auto; background: #55efc4;"><i class="bi bi-plus-circle-fill"></i> Thêm Chủ Đề Mới</button>
                </div>

                <table style="width: 100%; border-collapse: collapse; text-align: left;">
                    <thead>
                    <tr style="background-color: var(--primary-pastel); color: var(--text-dark);">
                        <th style="padding: 12px; border-radius: 8px 0 0 8px;">ID</th>
                        <th style="padding: 12px;">Tên Chủ Đề</th>
                        <th style="padding: 12px;">Mô tả</th>
                        <th style="padding: 12px; text-align: center;">Số lượng từ</th>
                        <th style="padding: 12px; border-radius: 0 8px 8px 0; text-align: center;">Hành động</th>
                    </tr>
                    </thead>
                    <tbody>
                    <%
                        List<ChuDe> dsChuDeAdmin = (List<ChuDe>) request.getAttribute("danhSachChuDe");
                        Map<Integer, Long> slMap = (Map<Integer, Long>) request.getAttribute("soLuongTuVungMap");

                        if (dsChuDeAdmin != null && !dsChuDeAdmin.isEmpty()) {
                            for (ChuDe cd : dsChuDeAdmin) {
                                Long soLuong = (slMap != null && slMap.get(cd.getId()) != null) ? slMap.get(cd.getId()) : 0;
                    %>
                    <tr style="border-bottom: 1px solid #eee;">
                        <td style="padding: 12px;"><%= cd.getId() %></td>
                        <td style="padding: 12px; font-weight: bold; color: #0984e3;"><%= cd.getTenChuDe() %></td>
                        <td style="padding: 12px; color: var(--text-muted);"><%= cd.getMoTa() != null ? cd.getMoTa() : "" %></td>
                        <td style="padding: 12px; text-align: center; font-weight: bold; color: #00b894;"><%= soLuong %></td>
                        <td style="padding: 12px; text-align: center;">
                            <button onclick="openEditTopicForm('<%= cd.getId() %>', '<%= cd.getTenChuDe().replace("'", "\\'") %>', '<%= cd.getMoTa() != null ? cd.getMoTa().replace("'", "\\'") : "" %>')" class="btn" style="background: #74b9ff; color: white; padding: 6px 12px; display: inline-block; width: auto; font-size: 14px; margin-right: 5px; border: none; cursor: pointer;"><i class="bi bi-pencil-square"></i> Sửa</button>

                            <a href="ChuDeServlet?action=delete&id=<%= cd.getId() %>" onclick="return confirm('Cảnh báo: Nếu bạn xóa chủ đề này, các từ vựng thuộc về nó có thể bị ảnh hưởng. Bạn có chắc chắn xóa?');" class="btn" style="background: #ff7675; color: white; padding: 6px 12px; text-decoration: none; display: inline-block; width: auto; font-size: 14px;"><i class="bi bi-trash-fill"></i> Xóa</a>
                        </td>
                    </tr>
                    <%
                        }
                    } else {
                    %>
                    <tr><td colspan="5" style="text-align: center; padding: 20px; color: var(--text-muted);">Chưa có chủ đề nào. Hãy tạo mới ngay!</td></tr>
                    <% } %>
                    </tbody>
                </table>


                <div id="edit-topic-form" style="display: none; margin-top: 30px; border-top: 2px dashed #E0E7FF; padding-top: 20px;">
                    <h3 style="margin-bottom: 15px; color: #0984e3;">Sửa Thông Tin Chủ Đề</h3>
                    <form action="ChuDeServlet?action=edit" method="POST">
                        <input type="hidden" name="id" id="edit-topic-id">
                        <div class="input-group">
                            <label>Tên Chủ đề mới</label>
                            <input type="text" name="tenChuDe" id="edit-topic-name" required>
                        </div>
                        <div class="input-group">
                            <label>Mô tả chi tiết</label>
                            <input type="text" name="moTa" id="edit-topic-desc">
                        </div>
                        <button type="submit" class="btn" style="width: 150px; background: #0984e3; color: white;"><i class="bi bi-save-fill"></i> Cập nhật</button>
                        <button type="button" onclick="document.getElementById('edit-topic-form').style.display='none'" class="btn" style="width: 150px; background: #dfe6e9; color: #2d3436;">Đóng</button>
                    </form>
                </div>

                <div id="add-topic-form" style="display: none; margin-top: 30px; border-top: 2px dashed #E0E7FF; padding-top: 20px;">
                    <h3 style="margin-bottom: 15px; color: var(--primary-hover);">Thêm Chủ Đề Mới</h3>
                    <form action="ChuDeServlet?action=add" method="POST">
                        <div class="input-group">
                            <label>Tên Chủ đề</label>
                            <input type="text" name="tenChuDe" placeholder="Ví dụ: Unit 1: My School, Động vật..." required>
                        </div>
                        <div class="input-group">
                            <label>Mô tả chi tiết</label>
                            <input type="text" name="moTa" placeholder="Nhập mô tả ngắn cho chủ đề...">
                        </div>
                        <button type="submit" class="btn" style="width: 150px; background: #0984e3; color: white;"><i class="bi bi-save-fill"></i> Lưu Chủ Đề</button>
                        <button type="button" onclick="document.getElementById('add-topic-form').style.display='none'" class="btn" style="width: 150px; background: #dfe6e9; color: #2d3436;">Hủy</button>
                    </form>
                </div>

            </div>
        </div>

        <div id="admin-vocab" class="content-section ${not empty selectedVocabChuDeId ? 'active' : ''}">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
                <h1>Quản lý Từ Vựng</h1>
                <button type="button" class="btn" onclick="document.getElementById('import-form-container').style.display='block'" style="width: auto; background: #55efc4;"><i class="bi bi-cloud-arrow-up-fill"></i> Import File (.txt)</button>
            </div>

            <div id="import-form-container" class="card" style="display: none; margin-bottom: 20px; border: 2px dashed #0984e3;">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px;">
                    <h3 style="color: #0984e3;"><i class="bi bi-file-earmark-text"></i> Tải lên danh sách hàng loạt</h3>
                    <button type="button" onclick="document.getElementById('import-form-container').style.display='none'" style="background: none; border: none; font-size: 20px; cursor: pointer; color: #d63031;"><i class="bi bi-x-circle-fill"></i></button>
                </div>
                <p style="color: var(--text-muted); margin-bottom: 15px;">Định dạng file: tu_khoa|y_nghia|vi_du (Ví dụ: Hello|Xin chào|Hello everyone)</p>
                <form action="ImportServlet" method="post" enctype="multipart/form-data" style="display: flex; gap: 15px; align-items: center;">
                    <select name="chuDeId" style="padding: 10px; border-radius: 8px; border: 2px solid #E0E7FF; width: 250px;" required>
                        <option value="">-- Chọn Chủ đề Import --</option>
                        <% if (dsChuDeAdmin != null) { for (ChuDe cd : dsChuDeAdmin) { %>
                        <option value="<%= cd.getId() %>"><%= cd.getTenChuDe() %></option>
                        <% } } %>
                    </select>
                    <input type="file" name="fileTxt" accept=".txt" required>
                    <button type="submit" class="btn" style="width: 150px; background: #0984e3; color: white;">Tiến hành Upload</button>
                </form>
            </div>

            <form action="AdminHomeServlet" method="GET">
                <div class="search-dict" style="margin-bottom: 20px;">
                    <select name="vocabChuDeId" style="flex: 1; padding: 12px 20px; border: 2px solid #E0E7FF; border-radius: 10px; font-size: 16px; outline: none;" onchange="this.form.submit()">
                        <option value="">-- Chọn chủ đề để xem danh sách từ vựng --</option>
                        <%
                            Integer selVocabId = (Integer) request.getAttribute("selectedVocabChuDeId");
                            if (dsChuDeAdmin != null) {
                                for (ChuDe cd : dsChuDeAdmin) {
                                    String selected = (selVocabId != null && selVocabId == cd.getId()) ? "selected" : "";
                        %>
                        <option value="<%= cd.getId() %>" <%= selected %>><%= cd.getTenChuDe() %></option>
                        <% } } %>
                    </select>
                </div>
            </form>

            <% if (selVocabId != null) { %>
            <div class="card">
                <div class="search-dict" style="margin-bottom: 20px;">
                    <input type="text" id="searchVocabInput" onkeyup="filterVocab()" placeholder="Tra cứu nhanh tiếng Anh hoặc Việt...">
                </div>

                <table style="width: 100%; border-collapse: collapse; text-align: left;">
                    <thead>
                    <tr style="background-color: var(--primary-pastel); color: var(--text-dark);">
                        <th style="padding: 12px; border-radius: 8px 0 0 8px;">Từ vựng (EN)</th>
                        <th style="padding: 12px;">Ý nghĩa (VN)</th>
                        <th style="padding: 12px;">Ví dụ</th>
                        <th style="padding: 12px; border-radius: 0 8px 8px 0; text-align: center;">Hành động</th>
                    </tr>
                    </thead>
                    <tbody id="vocabTableBody">
                    <%
                        List<model.TuVung> dsTuVungAdmin = (List<model.TuVung>) request.getAttribute("danhSachTuVungAdmin");
                        if (dsTuVungAdmin != null && !dsTuVungAdmin.isEmpty()) {
                            for (model.TuVung tv : dsTuVungAdmin) {
                    %>
                    <tr style="border-bottom: 1px solid #eee;">
                        <td style="padding: 12px; font-weight: bold; color: #0984e3;"><%= tv.getTuKhoa() %></td>
                        <td style="padding: 12px; font-weight: 500;"><%= tv.getYNghia() %></td>
                        <td style="padding: 12px; font-style: italic; color: var(--text-muted);"><%= tv.getViDu() %></td>
                        <td style="padding: 12px; text-align: center;">
                            <button onclick="openEditVocabForm('<%= tv.getId() %>', '<%= tv.getTuKhoa().replace("'", "\\'") %>', '<%= tv.getYNghia().replace("'", "\\'") %>', '<%= tv.getViDu().replace("'", "\\'") %>')" class="btn" style="background: #74b9ff; color: white; padding: 6px 12px; display: inline-block; width: auto; font-size: 14px; margin-right: 5px; border: none; cursor: pointer;"><i class="bi bi-pencil-square"></i></button>

                            <a href="QuanLyTuVungServlet?action=delete&id=<%= tv.getId() %>&chuDeId=<%= selVocabId %>" onclick="return confirm('Bạn có chắc chắn muốn xóa từ vựng này không?');" class="btn" style="background: #ff7675; color: white; padding: 6px 12px; text-decoration: none; display: inline-block; width: auto; font-size: 14px;"><i class="bi bi-trash-fill"></i></a>
                        </td>
                    </tr>
                    <% } } else { %>
                    <tr><td colspan=\"4\" style="text-align: center; padding: 20px; color: var(--text-muted);">Chủ đề này chưa có từ vựng nào.</td></tr>
                    <% } %>
                    </tbody>
                </table>

                <div id="edit-vocab-form" style="display: none; margin-top: 30px; border-top: 2px dashed #E0E7FF; padding-top: 20px;">
                    <h3 style="margin-bottom: 15px; color: #0984e3;">Sửa Từ Vựng</h3>
                    <form action="QuanLyTuVungServlet?action=edit" method="POST">
                        <input type="hidden" name="id" id="edit-vocab-id">
                        <input type="hidden" name="chuDeId" value="<%= selVocabId %>">
                        <div style="display: flex; gap: 15px;">
                            <div class="input-group" style="flex: 1;">
                                <label>Từ vựng (EN)</label>
                                <input type="text" name="tuKhoa" id="edit-vocab-en" required>
                            </div>
                            <div class="input-group" style="flex: 1;">
                                <label>Ý nghĩa (VN)</label>
                                <input type="text" name="yNghia" id="edit-vocab-vn" required>
                            </div>
                        </div>
                        <div class="input-group">
                            <label>Câu ví dụ (Không bắt buộc)</label>
                            <input type="text" name="viDu" id="edit-vocab-ex">
                        </div>
                        <button type="submit" class="btn" style="width: 150px; background: #0984e3; color: white;"><i class="bi bi-save-fill"></i> Cập nhật</button>
                        <button type="button" onclick="document.getElementById('edit-vocab-form').style.display='none'" class="btn" style="width: 150px; background: #dfe6e9; color: #2d3436;">Đóng</button>
                    </form>
                </div>
            </div>
            <% } %>
        </div>



    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<script>
    // === XỬ LÝ VẼ BIỂU ĐỒ ===
    <%
        List<Object[]> chartData = (List<Object[]>) request.getAttribute("chartData");
        StringBuilder labels = new StringBuilder();
        StringBuilder data = new StringBuilder();

        if(chartData != null) {
            for(Object[] row : chartData) {
                labels.append("'").append(row[0]).append("',");
                data.append(row[1]).append(",");
            }
        }
    %>

    const ctx = document.getElementById('vocabChart').getContext('2d');
    new Chart(ctx, {
        type: 'bar',
        data: {
            labels: [<%= labels.toString() %>],
            datasets: [{
                label: 'Số lượng từ vựng',
                data: [<%= data.toString() %>],
                backgroundColor: 'rgba(9, 132, 227, 0.6)',
                borderColor: 'rgba(9, 132, 227, 1)',
                borderWidth: 1,
                borderRadius: 5
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false
        }
    });
</script>

<script>
    function switchTab(tabId, btnElement) {
        // Ẩn tất cả nội dung
        document.querySelectorAll('.content-section').forEach(sec => sec.classList.remove('active'));
        // Bỏ highlight tất cả nút
        document.querySelectorAll('.sidebar-btn').forEach(btn => btn.classList.remove('active'));

        // Hiển thị nội dung được chọn
        document.getElementById(tabId).classList.add('active');
        btnElement.classList.add('active');
    }

    function filterUsers() {
        // Lấy từ khóa người dùng vừa nhập và chuyển thành chữ thường
        let input = document.getElementById("searchInput").value.toLowerCase();

        // Lấy tất cả các thẻ <tr> trong bảng dữ liệu
        let rows = document.querySelectorAll("#userTableBody tr");

        // Duyệt qua từng hàng
        rows.forEach(row => {
            // Cột Tên đăng nhập nằm ở vị trí số 2 (index 1)
            let usernameCell = row.getElementsByTagName("td")[1];

            if (usernameCell) {
                let usernameText = usernameCell.textContent || usernameCell.innerText;

                // Nếu Tên đăng nhập có chứa từ khóa thì hiển thị hàng đó ra, ngược lại thì ẩn đi
                if (usernameText.toLowerCase().indexOf(input) > -1) {
                    row.style.display = "";
                } else {
                    row.style.display = "none";
                }
            }
        });
    }

    function openEditForm(id, username) {
        document.getElementById('add-user-form').style.display = 'none';
        document.getElementById('edit-user-form').style.display = 'block';

        document.getElementById('edit-user-id').value = id;
        document.getElementById('edit-username').value = username;

        document.getElementById('edit-user-form').scrollIntoView({behavior: 'smooth'});
    }

    function openEditTopicForm(id, ten, moTa) {
        document.getElementById('add-topic-form').style.display = 'none'; // Ẩn form thêm
        document.getElementById('edit-topic-form').style.display = 'block'; // Hiện form sửa

        document.getElementById('edit-topic-id').value = id;
        document.getElementById('edit-topic-name').value = ten;
        document.getElementById('edit-topic-desc').value = moTa;

        document.getElementById('edit-topic-form').scrollIntoView({ behavior: 'smooth' });
    }

    //Search dành cho Từ vựng trong quản lý từ vựng
    function filterVocab() {
        let input = document.getElementById("searchVocabInput").value.toLowerCase();
        let rows = document.querySelectorAll("#vocabTableBody tr");
        rows.forEach(row => {
            let cellEN = row.getElementsByTagName("td")[0];
            let cellVN = row.getElementsByTagName("td")[1];
            if (cellEN && cellVN) {
                let textEN = cellEN.textContent || cellEN.innerText;
                let textVN = cellVN.textContent || cellVN.innerText;
                if (textEN.toLowerCase().indexOf(input) > -1 || textVN.toLowerCase().indexOf(input) > -1) {
                    row.style.display = "";
                } else {
                    row.style.display = "none";
                }
            }
        });
    }

    // Đẩy dữ liệu xuống form sửa từ vựng
    function openEditVocabForm(id, en, vn, ex) {
        document.getElementById('edit-vocab-form').style.display = 'block';
        document.getElementById('edit-vocab-id').value = id;
        document.getElementById('edit-vocab-en').value = en;
        document.getElementById('edit-vocab-vn').value = vn;
        document.getElementById('edit-vocab-ex').value = ex;
        document.getElementById('edit-vocab-form').scrollIntoView({ behavior: 'smooth' });
    }
</script>
</body>
</html>