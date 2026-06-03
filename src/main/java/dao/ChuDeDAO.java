package dao;

import model.ChuDe;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;

import java.util.List;

public class ChuDeDAO {

    // Lấy toàn bộ danh sách chủ đề để hiển thị ra màn hình
    public List<ChuDe> layTatCaChuDe() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM ChuDe";
            Query<ChuDe> query = session.createQuery(hql, ChuDe.class);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Thêm chủ đề
    public boolean themChuDe(ChuDe chuDe) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(chuDe);
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return false;
        }
    }

    // Xóa chủ đề
    public boolean xoaChuDe(int id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            ChuDe cd = session.get(ChuDe.class, id);
            if (cd != null) {
                session.remove(cd);
            }

            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return false;
        }
    }

    // Cập nhật thông tin chủ đề
    public boolean capNhatChuDe(int id, String tenMoi, String moTaMoi) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            ChuDe cd = session.get(ChuDe.class, id);
            if (cd != null) {
                cd.setTenChuDe(tenMoi);
                cd.setMoTa(moTaMoi);
                session.merge(cd);
            }
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return false;
        }
    }

    // Đếm số lượng từ vựng của từng chủ đề
    public java.util.Map<Integer, Long> laySoLuongTuVungCuaCacChuDe() {
        java.util.Map<Integer, Long> map = new java.util.HashMap<>();
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Dùng HQL đếm gom nhóm (GROUP BY) theo ID chủ đề
            String hql = "SELECT t.chuDe.id, COUNT(t.id) FROM TuVung t GROUP BY t.chuDe.id";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            List<Object[]> results = query.getResultList();

            for (Object[] row : results) {
                map.put((Integer) row[0], (Long) row[1]);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }
}