package model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import jakarta.persistence.*;

@Entity
@Table(name = "tu_vung")
public class TuVung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chu_de_id", nullable = false)
    private ChuDe chuDe;

    @Column(name = "tu_khoa", nullable = false, length = 100)
    private String tuKhoa;

    @Column(name = "y_nghia", nullable = false, length = 255)
    private String yNghia;

    @Column(name = "vi_du", columnDefinition = "TEXT")
    private String viDu;

    public TuVung() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public ChuDe getChuDe() { return chuDe; }
    public void setChuDe(ChuDe chuDe) { this.chuDe = chuDe; }

    public String getTuKhoa() { return tuKhoa; }
    public void setTuKhoa(String tuKhoa) { this.tuKhoa = tuKhoa; }

    public String getYNghia() { return yNghia; }
    public void setYNghia(String yNghia) { this.yNghia = yNghia; }

    public String getViDu() { return viDu; }
    public void setViDu(String viDu) { this.viDu = viDu; }
}