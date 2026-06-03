package controller;

import dao.TuVungDAO;
import model.ChuDe;
import model.TuVung;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;

@WebServlet(name = "ImportServlet", urlPatterns = {"/ImportServlet"})
// CẤU HÌNH BẮT BUỘC ĐỂ NHẬN FILE UPLOAD
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 1, // Bộ nhớ đệm 1MB
        maxFileSize = 1024 * 1024 * 10,      // Giới hạn file tối đa 10MB
        maxRequestSize = 1024 * 1024 * 100   // Tổng dung lượng request tối đa 100MB
)
public class ImportServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Chọn chủ đề để import từ vựng
        String chuDeIdStr = request.getParameter("chuDeId");
        if (chuDeIdStr == null || chuDeIdStr.isEmpty()) {
            response.sendRedirect("AdminHomeServlet");
            return;
        }
        int chuDeId = Integer.parseInt(chuDeIdStr);
        ChuDe cd = new ChuDe();
        cd.setId(chuDeId);

        // Lấy File .txt đã chọn
        Part filePart = request.getPart("fileTxt");
        TuVungDAO dao = new TuVungDAO();

        if (filePart != null && filePart.getSize() > 0) {

            // đọc nội dung File
            // InputStream lấy luồng dữ liệu thô, InputStreamReader ép kiểu về UTF-8, BufferedReader đọc từng dòng
            try (InputStream fileContent = filePart.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(fileContent, "UTF-8"))) {

                String line;
                while ((line = reader.readLine()) != null) {

                    if (line.trim().isEmpty()) continue; // Bỏ qua dòng trống

                    // Cắt chuỗi theo dấu gạch đứng (|)
                    String[] parts = line.split("\\|");

                    if (parts.length >= 2) {
                        TuVung tv = new TuVung();
                        tv.setTuKhoa(parts[0].trim());
                        tv.setYNghia(parts[1].trim());

                        // Nếu file có phần Ví dụ
                        if (parts.length >= 3) {
                            tv.setViDu(parts[2].trim());
                        } else {
                            tv.setViDu("");
                        }

                        tv.setChuDe(cd); // Gắn từ vựng vào chủ đề được chọn

                        // Lưu xuống Database
                        dao.themTuVung(tv);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        response.sendRedirect("AdminHomeServlet?vocabChuDeId=" + chuDeId);
    }
}