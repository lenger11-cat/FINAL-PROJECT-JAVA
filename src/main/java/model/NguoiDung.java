package model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "nguoi_dung")
public class NguoiDung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "role", nullable = false, length = 20)
    private String role = "USER"; // Mặc định quyền USER khi đăng ký

    @OneToMany(mappedBy = "nguoiDung", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<LichSuLamBai> dsLichSu;

    @OneToMany(mappedBy = "nguoiDung", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<NguoiDungTuVung> dsTuVungDaHoc;

    public NguoiDung() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public List<LichSuLamBai> getDsLichSu() { return dsLichSu; }
    public void setDsLichSu(List<LichSuLamBai> dsLichSu) { this.dsLichSu = dsLichSu; }

    public List<NguoiDungTuVung> getDsTuVungDaHoc() { return dsTuVungDaHoc; }
    public void setDsTuVungDaHoc(List<NguoiDungTuVung> dsTuVungDaHoc) { this.dsTuVungDaHoc = dsTuVungDaHoc; }
}