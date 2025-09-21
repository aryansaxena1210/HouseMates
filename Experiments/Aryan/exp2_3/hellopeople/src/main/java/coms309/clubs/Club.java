package coms309.clubs;


import coms309.events.Event;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

/**
 * Provides the Definition/Structure for the club row
 *
 * @author Aryan Saxena
 */
@Getter // Lombok Shortcut for generating getter methods (Matches variable names set ie firstName -> getFirstName)
@Setter // Similarly for setters as well
@NoArgsConstructor // Default constructor
public class Club {

    private String name;

    private int id;

    private String president;

    private int rating;

    private ArrayList<Event> events = new ArrayList<>() ;


    public Club(String name, int id, String president, int rating) {
        this.name = name;
        this.id = id;
        this.president = president;
        this.rating = rating;
    }

    public void addEvent(Event event){
        this.events.add(event);
    }

    @Override
    public String toString() {
        return "---"+name + " "
                + id + " "
                + events.toString() + " "
                + president + " "
                + rating + "---";
    }
    public void removeEvent(int id){
        this.events.remove(id);
    }
}
