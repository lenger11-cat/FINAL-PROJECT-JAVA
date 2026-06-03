package controller;

import dao.TuVungDAO;
import model.NguoiDung;
import model.TuVung;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet(name = "ExportXMLServlet", urlPatterns = {"/ExportXMLServlet"})
public class ExportXMLServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        NguoiDung user = (NguoiDung) session.getAttribute("currentUser");

        if (user == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        TuVungDAO dao = new TuVungDAO();
        List<TuVung> dsDaHoc = dao.layTuVungDaHocCuaUser(user.getId());

        // TẢI FILE XML
        response.setContentType("application/xml; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=MyFlashcards_" + user.getUsername() + ".xml");

        PrintWriter out = response.getWriter();

        // in cấu trúc XML
        out.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        out.println("<flashcards>");

        if (dsDaHoc != null) {
            for (TuVung tv : dsDaHoc) {
                out.println("  <card>");
                out.println("    <word>" + tv.getTuKhoa() + "</word>");
                out.println("    <meaning>" + tv.getYNghia() + "</meaning>");
                out.println("    <example>" + tv.getViDu() + "</example>");
                out.println("  </card>");
            }
        }

        out.println("</flashcards>");
        out.flush();
    }
}