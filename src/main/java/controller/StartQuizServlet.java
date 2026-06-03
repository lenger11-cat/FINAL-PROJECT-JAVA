package controller;

import dao.TuVungDAO;
import dao.LichSuLamBaiDAO; // Đảm bảo bạn đã có DAO này từ các bước đầu tiên
import model.ChuDe;
import model.LichSuLamBai;
import model.NguoiDung;
import model.TuVung;
import model.CauHoiQuiz;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@WebServlet(name = "StartQuizServlet", urlPatterns = {"/StartQuizServlet"})
public class StartQuizServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        NguoiDung user = (NguoiDung) session.getAttribute("currentUser");
        int chuDeId = Integer.parseInt(request.getParameter("chuDeId"));

        TuVungDAO dao = new TuVungDAO();
        List<TuVung> tatCaTu = dao.layTuVungTheoChuDe(chuDeId);

        if (tatCaTu == null || tatCaTu.size() < 4) {
            response.sendRedirect("UserHomeServlet?error=not_enough_words");
            return;
        }

        // Xáo trộn thứ tự các từ sẽ thi
        Collections.shuffle(tatCaTu);
        List<CauHoiQuiz> danhSachCauHoi = new ArrayList<>();

        // Tạo 4 đáp án cho mỗi câu hỏi
        for (TuVung tuDung : tatCaTu) {
            List<TuVung> dapAn = new ArrayList<>(tatCaTu);
            dapAn.remove(tuDung);
            Collections.shuffle(dapAn);

            List<TuVung> bonDapAn = new ArrayList<>();
            bonDapAn.add(tuDung);
            bonDapAn.add(dapAn.get(0));
            bonDapAn.add(dapAn.get(1));
            bonDapAn.add(dapAn.get(2));
            Collections.shuffle(bonDapAn);

            // random 50% ra true, 50% ra false
            boolean isEngToVie = Math.random() < 0.5;

            // Truyền isEngToVie vào object
            danhSachCauHoi.add(new CauHoiQuiz(tuDung, bonDapAn, isEngToVie));
        }

        // Lưu dữ liệu bài thi vào Session
        session.setAttribute("quizQuestions", danhSachCauHoi);
        session.setAttribute("quizChuDeId", chuDeId);
        session.setAttribute("quizSubmitted", false);


        // BẬT LUỒNG ĐẾM NGƯỢC 60 GIÂY ĐỘC LẬP
        Thread timerThread = new Thread(() -> {
            try {
                Thread.sleep(60000);

                // sau khi hết 60s ktra người dùng đã nộp bài chưa
                Boolean isSubmitted = (Boolean) session.getAttribute("quizSubmitted");
                if (isSubmitted != null && !isSubmitted) {

                    // NẾU CHƯA NỘP: Server tự động chốt kết quả
                    session.setAttribute("quizSubmitted", true);

                    // Vì hết giờ không làm kịp, coi như điểm 0 và đánh dấu toàn bộ là CHƯA HỌC
                    for (CauHoiQuiz q : danhSachCauHoi) {
                        dao.dongBoTrangThaiTuVung(user.getId(), q.getTuDung().getId(), false);
                    }

                    // Lưu lịch sử 0 điểm
                    LichSuLamBai history = new LichSuLamBai();
                    history.setNguoiDung(user);
                    ChuDe cd = new ChuDe(); cd.setId(chuDeId);
                    history.setChuDe(cd);
                    history.setDiemSo(0);
                    history.setTongSoCau(danhSachCauHoi.size());

                    LichSuLamBaiDAO historyDao = new LichSuLamBaiDAO();
                    historyDao.luuKetQua(history);

                    System.out.println(">>> Luồng Server đã tự động thu bài của User: " + user.getUsername());
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        timerThread.start();

        response.sendRedirect("quiz.jsp");
    }
}