package controller;

import dao.NguoiDungDAO;
import model.NguoiDung;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "QuanLyUserServlet", urlPatterns = {"/QuanLyUserServlet"})
public class QuanLyUserServlet extends HttpServlet {

    // Xóa user
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            NguoiDungDAO dao = new NguoiDungDAO();
            dao.xoaNguoiDung(id);
        }

        response.sendRedirect("AdminHomeServlet?activeTab=users");
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        NguoiDungDAO dao = new NguoiDungDAO();
        // Thêm user
        if ("add".equals(action)) {
            String user = request.getParameter("username");
            String pass = request.getParameter("password");

            NguoiDung newUser = new NguoiDung();
            newUser.setUsername(user);
            newUser.setPassword(pass);
            newUser.setRole("USER");

            dao.dangKy(newUser);
        }
        // Sửa user
        else if ("edit".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            String user = request.getParameter("username");
            String pass = request.getParameter("password");

            dao.capNhatNguoiDung(id, user, pass);
        }
        response.sendRedirect("AdminHomeServlet?activeTab=users");
    }
}