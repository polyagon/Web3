package org.example;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.example.db.DataBaseController;
import org.example.enity.Coordinates;
import org.example.enity.Point;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;

@Getter
@Setter
@ToString
@SessionScoped
@Named("service")
public class Service implements Serializable {
    private final DataBaseController dbController;

    public Service() {
        dbController = new DataBaseController();
    }

    public LinkedList<Point> getAllUserPoints(String sessionId) {
        if (sessionId == null) return new LinkedList<>();
        List<Point> points = dbController.getPointsBySession(sessionId);
        return points != null ? new LinkedList<>(points) : new LinkedList<>();
    }

    public Point addNewPoint(String sessionId, Coordinates coord) {
        if (!validatePoint(coord))
            throw new IllegalArgumentException("Entered coordinate is invalid: out of bounds");

        Point point = new Point(sessionId, coord, getCurrentDate(), checkArea(coord));
        dbController.addPoint(point);

        return point;
    }

    public void clearUserPoints(String sessionId) {
        dbController.deleteAllPointsBySession(sessionId);
    }

    private boolean checkArea(Coordinates coord) {
        if (coord.getX() >= 0 && coord.getY() >= 0)
            return coord.getY() <= -2 * coord.getX() + coord.getR();
        if (coord.getX() >= 0 && coord.getY() <= 0)
            return coord.getX() <= coord.getR() / 2 && coord.getY() >= -1 * coord.getR();
        if (coord.getX() <= 0 && coord.getY() <= 0)
            return Math.pow(coord.getX(), 2) + Math.pow(coord.getY(), 2) <= Math.pow(coord.getR(), 2);
        return false;
    }

    private boolean validatePoint(Coordinates coord) {
        return coord.getX() >= -5 && coord.getX() <= 5
                && coord.getY() >= -5 && coord.getY() <= 5
                && coord.getR() > 0 && coord.getR() <= 4;
    }

    private String getCurrentDate() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss  dd.MM.yyyy"));
    }
}