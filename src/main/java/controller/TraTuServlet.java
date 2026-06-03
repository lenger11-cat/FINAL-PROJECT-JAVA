package controller;

import dao.TuVungDAO;
import model.TuVung;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "TraTuServlet", urlPatterns = {"/TraTuServlet"})
public class TraTuServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json; charset=UTF-8");

        String keyword = request.getParameter("keyword");
        TuVungDAO dao = new TuVungDAO();
        TuVung tv = dao.timKiemTuKhoa(keyword);

        PrintWriter out = response.getWriter();

        if (tv != null) {
            out.print("{\"status\":\"success\", \"tuKhoa\":\"" + tv.getTuKhoa() + "\", \"yNghia\":\"" + tv.getYNghia() + "\", \"viDu\":\"" + tv.getViDu() + "\"}");
        } else {
            out.print("{\"status\":\"error\"}");
        }
        out.flush();
    }
}