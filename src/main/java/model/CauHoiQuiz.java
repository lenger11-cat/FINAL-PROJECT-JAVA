package model;

import java.util.List;

public class CauHoiQuiz {
    private TuVung tuDung;
    private List<TuVung> danhSachDapAn;

    // Thêm cờ để xác định chiều hỏi: true (Anh -> Việt), false (Việt -> Anh)
    private boolean isEngToVie;

    public CauHoiQuiz(TuVung tuDung, List<TuVung> danhSachDapAn, boolean isEngToVie) {
        this.tuDung = tuDung;
        this.danhSachDapAn = danhSachDapAn;
        this.isEngToVie = isEngToVie;
    }

    public TuVung getTuDung() { return tuDung; }
    public List<TuVung> getDanhSachDapAn() { return danhSachDapAn; }
    public boolean isEngToVie() { return isEngToVie; }
}