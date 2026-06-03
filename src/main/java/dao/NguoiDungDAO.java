package dao;

import model.NguoiDung;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;

import java.util.List;

public class NguoiDungDAO {

    // Kiểm tra đăng nhập
    public NguoiDung kiemTraDangNhap(String username, String password) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Dùng HQL để tìm User có username và password khớp
            String hql = "FROM NguoiDung n WHERE n.username = :user AND n.password = :pass";
            Query<NguoiDung> query = session.createQuery(hql, NguoiDung.class);
            query.setParameter("user", username);
            query.setParameter("pass", password);

            // uniqueResult() trả về 1 object nếu tìm thấy, hoặc null nếu sai tài khoản
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Đăng ký tài khoản mới
    public boolean dangKy(NguoiDung nguoiDung) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            String hql = "SELECT count(n) FROM NguoiDung n WHERE n.username = :user";
            Long count = session.createQuery(hql, Long.class)
                    .setParameter("user", nguoiDung.getUsername())
                    .uniqueResult();

            if (count != null && count > 0) {
                return false;
            }

            transaction = session.beginTransaction();
            session.persist(nguoiDung);
            transaction.commit();
            return true;

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                try {
                    transaction.rollback();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        }
    }

    // Lấy danh sách người dùng và tìm kiếm
    public List<NguoiDung> layDanhSachNguoiDung(String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM NguoiDung WHERE role = 'USER'";
            if (keyword != null && !keyword.trim().isEmpty()) {
                hql += " AND username LIKE :kw";
            }
            Query<NguoiDung> query = session.createQuery(hql, NguoiDung.class);
            if (keyword != null && !keyword.trim().isEmpty()) {
                query.setParameter("kw", "%" + keyword + "%");
            }
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 4. Xóa user
    public boolean xoaNguoiDung(int id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            NguoiDung nd = session.get(NguoiDung.class, id);
            if (nd != null) {
                session.remove(nd);
            }
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return false;
        }
    }

    // Sửa thông tin user
    public boolean capNhatNguoiDung(int id, String newUsername, String newPassword) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            NguoiDung nd = session.get(NguoiDung.class, id);
            if (nd != null) {
                nd.setUsername(newUsername);

                if (newPassword != null && !newPassword.trim().isEmpty()) {
                    nd.setPassword(newPassword);
                }
                session.merge(nd);
            }

            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return false;
        }
    }
}