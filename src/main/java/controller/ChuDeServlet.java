package controller;

import dao.ChuDeDAO;
import model.ChuDe;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "ChuDeServlet", urlPatterns = {"/ChuDeServlet"})
public class ChuDeServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        ChuDeDAO dao = new ChuDeDAO();

        if ("add".equals(action) || action == null) {
            // Thêm chủ đề
            String ten = request.getParameter("tenChuDe");
            String moTa = request.getParameter("moTa");
            ChuDe chuDeMoi = new ChuDe();
            chuDeMoi.setTenChuDe(ten);
            chuDeMoi.setMoTa(moTa);
            dao.themChuDe(chuDeMoi);

        } else if ("edit".equals(action)) {
            // Sửa chủ đề
            int id = Integer.parseInt(request.getParameter("id"));
            String ten = request.getParameter("tenChuDe");
            String moTa = request.getParameter("moTa");
            dao.capNhatChuDe(id, ten, moTa);
        }


        response.sendRedirect("AdminHomeServlet");
    }

// xóa chủ đề
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            ChuDeDAO dao = new ChuDeDAO();
            dao.xoaChuDe(id);
        }

        response.sendRedirect("AdminHomeServlet");
    }
}