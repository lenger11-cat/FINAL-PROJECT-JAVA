package controller;

import dao.TuVungDAO;
import dao.LichSuLamBaiDAO;
import model.ChuDe;
import model.LichSuLamBai;
import model.NguoiDung;
import model.CauHoiQuiz;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "SubmitQuizServlet", urlPatterns = {"/SubmitQuizServlet"})
public class SubmitQuizServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html; charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession();
        model.NguoiDung user = (model.NguoiDung) session.getAttribute("currentUser");
        Boolean isSubmitted = (Boolean) session.getAttribute("quizSubmitted");

        // Nếu bị hết giờ chốt 0 điểm
        if (isSubmitted != null && isSubmitted) {
            request.setAttribute("isTimeOut", true);
            request.setAttribute("score", 0);
            request.getRequestDispatcher("/quiz_result.jsp").forward(request, response);
            return;
        }

        session.setAttribute("quizSubmitted", true);

        // Chấm điểm
        List<model.CauHoiQuiz> questions = (List<model.CauHoiQuiz>) session.getAttribute("quizQuestions");
        int chuDeId = (Integer) session.getAttribute("quizChuDeId");
        int score = 0;
        dao.TuVungDAO tuVungDAO = new dao.TuVungDAO();

        for (model.CauHoiQuiz q : questions) {
            int correctId = q.getTuDung().getId();
            String userAnswerStr = request.getParameter("ans_" + correctId);

            boolean isCorrect = false;
            if (userAnswerStr != null) {
                int userAnsId = Integer.parseInt(userAnswerStr);
                if (userAnsId == correctId) {
                    score++;
                    isCorrect = true;
                }
            }
            // ĐỒNG BỘ trạng thái Đã học / Chưa học
            tuVungDAO.dongBoTrangThaiTuVung(user.getId(), correctId, isCorrect);
        }

        // Lưu lịch sử làm bài
        model.LichSuLamBai history = new model.LichSuLamBai();
        history.setNguoiDung(user);
        model.ChuDe cd = new model.ChuDe(); cd.setId(chuDeId);
        history.setChuDe(cd);
        history.setDiemSo(score);
        history.setTongSoCau(questions.size());

        new dao.LichSuLamBaiDAO().luuKetQua(history);

        // Chuyển tiếp điểm số sang trang JSP để hiện thị
        request.setAttribute("isTimeOut", false);
        request.setAttribute("score", score);
        request.setAttribute("total", questions.size());
        request.getRequestDispatcher("/quiz_result.jsp").forward(request, response);
    }
}