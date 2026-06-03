package dao;

import model.TuVung;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;

import java.util.List;

public class TuVungDAO {

    // Hàm lấy danh sách từ vựng dựa vào ID của chủ đề
    public List<TuVung> layTuVungTheoChuDe(int idChuDe) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            String hql = "FROM TuVung tv WHERE tv.chuDe.id = :chuDeId";

            Query<TuVung> query = session.createQuery(hql, TuVung.class);
            query.setParameter("chuDeId", idChuDe);

            return query.getResultList();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    // Lấy danh sách ID của các từ vựng mà User này ĐÃ THUỘC
    public List<Integer> layDanhSachIdTuVungDaHoc(int userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT nt.tuVung.id FROM NguoiDungTuVung nt WHERE nt.nguoiDung.id = :uid";
            Query<Integer> query = session.createQuery(hql, Integer.class);
            query.setParameter("uid", userId);

            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Lấy thông tin 1 từ vựng dựa vào từ khóa (tra từ điển Anh-Việt)
    public TuVung timKiemTuKhoa(String tuKhoa) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            String hql = "FROM TuVung WHERE lower(tuKhoa) LIKE lower(:word) OR lower(yNghia) LIKE lower(:word)";

            Query<TuVung> query = session.createQuery(hql, TuVung.class);
            query.setParameter("word", "%" + tuKhoa.trim() + "%");

            query.setMaxResults(1);
            return query.uniqueResult();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Lấy nguyên list danh sách các TỪ VỰNG mà người dùng ĐÃ THUỘC (Dùng cho xuất XML)
    public List<TuVung> layTuVungDaHocCuaUser(int userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT nt.tuVung FROM NguoiDungTuVung nt WHERE nt.nguoiDung.id = :uid";
            Query<TuVung> query = session.createQuery(hql, TuVung.class);
            query.setParameter("uid", userId);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Đồng bộ trạng thái từ vựng sau khi làm Quiz
    public void dongBoTrangThaiTuVung(int userId, int tuVungId, boolean isCorrect) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            String hql = "FROM NguoiDungTuVung nt WHERE nt.nguoiDung.id = :uid AND nt.tuVung.id = :tid";
            Query<model.NguoiDungTuVung> query = session.createQuery(hql, model.NguoiDungTuVung.class);
            query.setParameter("uid", userId);
            query.setParameter("tid", tuVungId);
            model.NguoiDungTuVung record = query.uniqueResult();

            if (isCorrect) {
                // Trả lời ĐÚNG: Đánh dấu đã thuộc
                if (record == null) {
                    model.NguoiDungTuVung newRecord = new model.NguoiDungTuVung();
                    newRecord.setNguoiDung(session.get(model.NguoiDung.class, userId));
                    newRecord.setTuVung(session.get(model.TuVung.class, tuVungId));
                    session.persist(newRecord);
                }
            } else {
                // Trả lời SAI:Đánh dấu chưa học
                if (record != null) {
                    session.remove(record);
                }
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Thêm từ vựng mới vào Database (Dùng cho tính năng Import)
    public boolean themTuVung(TuVung tuVung) {
        org.hibernate.Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(tuVung);
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return false;
        }
    }

    // Xóa từ vựng
    public boolean xoaTuVung(int id) {
        org.hibernate.Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            TuVung tv = session.get(TuVung.class, id);
            if (tv != null) {
                session.remove(tv);
            }
            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return false;
        }
    }

    // Cập nhật thông tin từ vựng
    public boolean capNhatTuVung(int id, String tuKhoa, String yNghia, String viDu) {
        org.hibernate.Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            TuVung tv = session.get(TuVung.class, id);
            if (tv != null) {
                tv.setTuKhoa(tuKhoa);
                tv.setYNghia(yNghia);
                tv.setViDu(viDu);
                session.merge(tv);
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