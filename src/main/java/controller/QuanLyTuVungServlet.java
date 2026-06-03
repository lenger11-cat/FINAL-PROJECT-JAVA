package controller;

import dao.TuVungDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "QuanLyTuVungServlet", urlPatterns = {"/QuanLyTuVungServlet"})
public class QuanLyTuVungServlet extends HttpServlet {

    // Xóa từ vựng
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        String chuDeId = request.getParameter("chuDeId");

        if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            new TuVungDAO().xoaTuVung(id);
        }
        response.sendRedirect("AdminHomeServlet?vocabChuDeId=" + (chuDeId != null ? chuDeId : ""));
    }

    // SỬa từ vựng
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String chuDeId = request.getParameter("chuDeId");

        if ("edit".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            String tuKhoa = request.getParameter("tuKhoa");
            String yNghia = request.getParameter("yNghia");
            String viDu = request.getParameter("viDu");

            new TuVungDAO().capNhatTuVung(id, tuKhoa, yNghia, viDu);
        }
        response.sendRedirect("AdminHomeServlet?vocabChuDeId=" + (chuDeId != null ? chuDeId : ""));
    }
}