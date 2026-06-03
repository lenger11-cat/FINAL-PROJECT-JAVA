package controller;

import dao.ChuDeDAO;
import model.ChuDe;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "AdminHomeServlet", urlPatterns = {"/AdminHomeServlet"})
public class AdminHomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        dao.NguoiDungDAO userDAO = new dao.NguoiDungDAO();
        dao.ChuDeDAO chuDeDAO = new dao.ChuDeDAO();

        // TẢI DANH SÁCH NGƯỜI DÙNG
        String keyword = request.getParameter("keyword");
        request.setAttribute("danhSachNguoiDung", userDAO.layDanhSachNguoiDung(keyword));
        request.setAttribute("keyword", keyword != null ? keyword : "");

        // TẢI DANH SÁCH CHỦ ĐỀ & SỐ LƯỢNG TỪ VỰNG
        request.setAttribute("danhSachChuDe", chuDeDAO.layTatCaChuDe());
        request.setAttribute("soLuongTuVungMap", chuDeDAO.laySoLuongTuVungCuaCacChuDe());

        // TẢI DANH SÁCH TỪ VỰNG
        String vocabChuDeIdStr = request.getParameter("vocabChuDeId");
        if (vocabChuDeIdStr != null && !vocabChuDeIdStr.isEmpty()) {
            int vocabChuDeId = Integer.parseInt(vocabChuDeIdStr);
            dao.TuVungDAO tvDAO = new dao.TuVungDAO();
            request.setAttribute("danhSachTuVungAdmin", tvDAO.layTuVungTheoChuDe(vocabChuDeId));
            request.setAttribute("selectedVocabChuDeId", vocabChuDeId);
        }

        // TẢI SỐ LIỆU THỐNG KÊ & BIỂU ĐỒ TRANG CHỦ
        try (org.hibernate.Session session = util.HibernateUtil.getSessionFactory().openSession()) {
            Long totalUsers = session.createQuery("SELECT COUNT(n) FROM NguoiDung n WHERE n.role='USER'", Long.class).uniqueResult();
            Long totalVocab = session.createQuery("SELECT COUNT(t) FROM TuVung t", Long.class).uniqueResult();
            Long totalQuizzes = session.createQuery("SELECT COUNT(l) FROM LichSuLamBai l", Long.class).uniqueResult();

            java.util.List<Object[]> chartData = session.createQuery(
                    "SELECT c.tenChuDe, COUNT(t.id) FROM ChuDe c LEFT JOIN c.dsTuVung t GROUP BY c.id, c.tenChuDe", Object[].class).getResultList();

            request.setAttribute("totalUsers", totalUsers != null ? totalUsers : 0);
            request.setAttribute("totalVocab", totalVocab != null ? totalVocab : 0);
            request.setAttribute("totalQuizzes", totalQuizzes != null ? totalQuizzes : 0);
            request.setAttribute("chartData", chartData);
        } catch (Exception e) {
            e.printStackTrace();
        }

        String activeTab = request.getParameter("activeTab");
        request.setAttribute("activeTab", activeTab);

        request.getRequestDispatcher("/admin_home.jsp").forward(request, response);
    }
}