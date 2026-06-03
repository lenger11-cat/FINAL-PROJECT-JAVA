package model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "lich_su_lam_bai")
public class LichSuLamBai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_dung_id", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chu_de_id", nullable = false)
    private ChuDe chuDe;

    @Column(name = "diem_so", nullable = false)
    private int diemSo;

    @Column(name = "tong_so_cau", nullable = false)
    private int tongSoCau;

    @Column(name = "ngay_lam", insertable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date ngayLam;

    public LichSuLamBai() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }

    public ChuDe getChuDe() { return chuDe; }
    public void setChuDe(ChuDe chuDe) { this.chuDe = chuDe; }

    public int getDiemSo() { return diemSo; }
    public void setDiemSo(int diemSo) { this.diemSo = diemSo; }

    public int getTongSoCau() { return tongSoCau; }
    public void setTongSoCau(int tongSoCau) { this.tongSoCau = tongSoCau; }

    public Date getNgayLam() { return ngayLam; }
    public void setNgayLam(Date ngayLam) { this.ngayLam = ngayLam; }
}