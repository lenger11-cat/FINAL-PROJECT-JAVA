package model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "chu_de")
public class ChuDe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "ten_chu_de", nullable = false, unique = true, length = 100)
    private String tenChuDe;

    @Column(name = "mo_ta", columnDefinition = "TEXT")
    private String moTa;

    @OneToMany(mappedBy = "chuDe", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<TuVung> dsTuVung;

    @OneToMany(mappedBy = "chuDe", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<LichSuLamBai> dsLichSu;

    public ChuDe() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTenChuDe() { return tenChuDe; }
    public void setTenChuDe(String tenChuDe) { this.tenChuDe = tenChuDe; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public List<TuVung> getDsTuVung() { return dsTuVung; }
    public void setDsTuVung(List<TuVung> dsTuVung) { this.dsTuVung = dsTuVung; }

    public List<LichSuLamBai> getDsLichSu() { return dsLichSu; }
    public void setDsLichSu(List<LichSuLamBai> dsLichSu) { this.dsLichSu = dsLichSu; }
}