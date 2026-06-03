package controller;

import dao.NguoiDungDAO;
import model.NguoiDung;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "LoginServlet", urlPatterns = {"/LoginServlet"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String user = request.getParameter("username");
        String pass = request.getParameter("password");

        NguoiDungDAO dao = new NguoiDungDAO();
        NguoiDung account = dao.kiemTraDangNhap(user, pass);

        if (account != null) {
            HttpSession session = request.getSession();
            session.setAttribute("currentUser", account);

            if (account.getRole().equalsIgnoreCase("ADMIN")) {
                response.sendRedirect("AdminHomeServlet");
            } else {
                response.sendRedirect("UserHomeServlet");
            }
        } else {
            response.sendRedirect("index.jsp?error=invalid");
        }
    }
}