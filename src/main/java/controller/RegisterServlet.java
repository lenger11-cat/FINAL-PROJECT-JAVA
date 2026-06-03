package controller;

import dao.NguoiDungDAO;
import model.NguoiDung;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/RegisterServlet"})
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String user = request.getParameter("username");
        String pass = request.getParameter("password");
        String confirmPass = request.getParameter("confirm_password");

        if (!pass.equals(confirmPass)) {
            response.sendRedirect("register.jsp?error=password_mismatch");
            return;
        }

        NguoiDung newAccount = new NguoiDung();
        newAccount.setUsername(user);
        newAccount.setPassword(pass);
        newAccount.setRole("USER");

        NguoiDungDAO dao = new NguoiDungDAO();
        boolean isSuccess = dao.dangKy(newAccount);

        if (isSuccess) {
            response.sendRedirect("index.jsp?success=true");
        } else {
            response.sendRedirect("register.jsp?error=username_exists");
        }
    }
}