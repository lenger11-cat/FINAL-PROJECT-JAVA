package model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "nguoi_dung_tu_vung", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"nguoi_dung_id", "tu_vung_id"})
})
public class NguoiDungTuVung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_dung_id", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tu_vung_id", nullable = false)
    private TuVung tuVung;

    @Column(name = "ngay_hoc", insertable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date ngayHoc;

    public NguoiDungTuVung() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }

    public TuVung getTuVung() { return tuVung; }
    public void setTuVung(TuVung tuVung) { this.tuVung = tuVung; }

    public Date getNgayHoc() { return ngayHoc; }
    public void setNgayHoc(Date ngayHoc) { this.ngayHoc = ngayHoc; }
}