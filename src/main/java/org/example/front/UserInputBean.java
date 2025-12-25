package org.example.front;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.example.Service;
import org.example.enity.Coordinates;
import org.example.enity.Point;

import javax.enterprise.context.SessionScoped;
import javax.faces.annotation.ManagedProperty;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import java.io.Serializable;
import java.util.LinkedList;
import java.util.function.Function;

@Getter
@Setter
@ToString
@Named("client")
@SessionScoped
public class UserInputBean implements Serializable {
    private final String sessionId;
    private final LinkedList<Point> points;

    @ManagedProperty(value = "#{coordinates}")
    private Coordinates coordinates = new Coordinates();
    @ManagedProperty(value = "#{service}")
    private Service service = new Service();

    public UserInputBean() {
        this.sessionId = FacesContext.getCurrentInstance().getExternalContext().getSessionId(true);
        this.points = service.getAllUserPoints(sessionId);
    }

    public void makeUserRequest() {
        makeRequest(this.coordinates);
    }

    public void makeRequest(Coordinates coordinates) {
        System.out.println("Make request: " + coordinates.toString());
        Point result = service.addNewPoint(this.sessionId, coordinates);

        if (result != null)
            this.points.addFirst(result);
    }

    public void clear() {
        points.clear();
        service.clearUserPoints(this.sessionId);
    }

}

