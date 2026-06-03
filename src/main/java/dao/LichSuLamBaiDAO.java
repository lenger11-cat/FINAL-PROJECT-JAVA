package dao;

import model.LichSuLamBai;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

public class LichSuLamBaiDAO {

    public boolean luuKetQua(LichSuLamBai ketQua) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            session.persist(ketQua);

            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
            return false;
        }
    }
}