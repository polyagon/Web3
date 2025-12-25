package org.example.db;

import org.example.enity.Point;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;
import java.util.List;
import java.util.logging.Logger;

@Named
@ApplicationScoped
public class DataBaseController {
    private static Logger log = Logger.getLogger(DataBaseController.class.getName());
    private SessionFactory factory;
    private Session session;

    public DataBaseController() {
        try {
            this.factory = new Configuration()
                    .configure("hibernate.cfg.xml")
                    .addAnnotatedClass(Point.class)
                    .buildSessionFactory();

            this.getUserSession();
        } catch (Exception e) {
            System.out.println("Exception during session factory init: " + e.getMessage());
        }
    }

    private void getUserSession() {
        this.session = factory.getCurrentSession();
    }

    public void addPoint(Point point) {
        if (point == null) throw new IllegalArgumentException("Невозможно сохранить точку null");
        getUserSession();

        this.session.beginTransaction();
        this.session.save(point);
        this.session.getTransaction().commit();
    }

    public List<Point> getPointsBySession(String sessionId) {
        if (sessionId == null) return null;
        getUserSession();

        this.session.beginTransaction();

        String sqlRequest = "SELECT p FROM Point p WHERE p.sessionId = :sessionId";

        List<Point> results = this.session.createQuery(sqlRequest, Point.class)
                .setParameter("sessionId", sessionId)
                .getResultList();

        this.session.getTransaction().commit();

        return results;
    }

    public void deleteAllPointsBySession(String sessionId) {
        if (sessionId == null) throw new IllegalArgumentException("Невозможно удалить точки: sessionId = null");
        getUserSession();

        this.session.beginTransaction();
        log.info("User " + sessionId + " removed all his points");
        this.session.createQuery("DELETE Point WHERE sessionId = :sessionId")
                .setParameter("sessionId", sessionId)
                .executeUpdate();

        this.session.getTransaction().commit();
    }


}