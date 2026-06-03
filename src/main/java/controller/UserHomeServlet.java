package controller;

import model.NguoiDung;
import org.hibernate.Session;
import util.HibernateUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "UserHomeServlet", urlPatterns = {"/UserHomeServlet"})
public class UserHomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        NguoiDung currentUser = (NguoiDung) session.getAttribute("currentUser");

        if (currentUser == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        try (Session hbSession = HibernateUtil.getSessionFactory().openSession()) {
            int userId = currentUser.getId();

            // Đếm số từ đã thuộc
            Long learnedWords = hbSession.createQuery("SELECT COUNT(nt) FROM NguoiDungTuVung nt WHERE nt.nguoiDung.id = :uid", Long.class)
                    .setParameter("uid", userId)
                    .uniqueResult();

            // Đếm tổng số từ vựng
            Long totalWords = hbSession.createQuery("SELECT COUNT(t) FROM TuVung t", Long.class).uniqueResult();

            // Lấy điểm thi trung bình cao nhất
            Double avgScoreRaw = hbSession.createQuery(
                            "SELECT AVG((l.diemSo * 100.0) / l.tongSoCau) FROM LichSuLamBai l WHERE l.nguoiDung.id = :uid AND l.tongSoCau > 0", Double.class)
                    .setParameter("uid", userId)
                    .uniqueResult();
            long avgScore = avgScoreRaw != null ? Math.round(avgScoreRaw) : 0;

            // Tính số từ chưa học
            long unlearnedWords = (totalWords != null ? totalWords : 0) - (learnedWords != null ? learnedWords : 0);
            if (unlearnedWords < 0) unlearnedWords = 0;

            // Gửi dữ liệu sang JSP
            request.setAttribute("learnedWords", learnedWords != null ? learnedWords : 0);
            request.setAttribute("unlearnedWords", unlearnedWords);
            request.setAttribute("avgScore", avgScore);

            // XỬ LÝ CHỌN CHỦ ĐỀ VÀ LOAD TỪ VỰNG
            // A. Load danh sách Chủ đề cho Dropdown
            dao.ChuDeDAO chuDeDAO = new dao.ChuDeDAO();
            request.setAttribute("danhSachChuDe", chuDeDAO.layTatCaChuDe());

            // B. Nếu người dùng chọn 1 chủ đề, load từ vựng của chủ đề đó
            String chuDeIdStr = request.getParameter("chuDeId");
            if (chuDeIdStr != null && !chuDeIdStr.isEmpty()) {
                int chuDeId = Integer.parseInt(chuDeIdStr);
                dao.TuVungDAO tuVungDAO = new dao.TuVungDAO();

                // Gửi danh sách từ vựng & danh sách các ID từ đã thuộc sang JSP
                request.setAttribute("danhSachTuVung", tuVungDAO.layTuVungTheoChuDe(chuDeId));
                request.setAttribute("danhSachDaHoc", tuVungDAO.layDanhSachIdTuVungDaHoc(userId));
                request.setAttribute("selectedChuDeId", chuDeId); // Lưu lại ID đang chọn để giữ Tab
            }
        }

        request.getRequestDispatcher("/user_home.jsp").forward(request, response);
    }
}