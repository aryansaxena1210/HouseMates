package coms309.clubs;

import coms309.events.Event;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre, Aryan Saxena
 */

@RestController
public class ClubsController {

    public HashMap<Integer, Club> clubs = new HashMap<>();

    @GetMapping("/clubs")
    public HashMap<Integer, Club> getClubs() {
        return this.clubs;
    }

    @PostMapping("/clubs")
    public void newClub(@RequestBody Club club) {
        this.clubs.put(club.getId(), club);
    }

    @PutMapping("/clubs/{id}")
    public void updateClub(@PathVariable int id, @RequestBody Club club) {
        clubs.replace(id, club);
    }

    @DeleteMapping("/clubs/{id}")
    public boolean deleteClub(@PathVariable int id) {
        if (clubs.containsKey(id)) {
            clubs.remove(id);
            return true;
        }
        return false;
    }

    @GetMapping("/clubs/{id}")
    public Club getClubById(@PathVariable int id) {
        if (clubs.containsKey(id)) {
            return clubs.get(id);
        }
        throw new RuntimeException("Club with id " + id + " not found");
    }

    @PostMapping("/clubs/event")
    public void addEvent(@RequestBody Event event){
        Club club = this.clubs.get(event.getClubId());
        System.out.println("club is " + club.toString());
        club.addEvent(event);
    }

    @PatchMapping("/clubs/event")
    public void editEvent(@RequestBody Event event){
        Club club = this.clubs.get(event.getClubId()-1);
        club.removeEvent(event.getId() -1);
        club.addEvent(event);
    }
    /*
     * TEST CASES:
     *
     * 1. post with no or invalid body
     * status:400, error : "BAD REQUEST"
     *
     * 2. reaching endpoint/patterns that is not defined
     * client - status:405, error : METHOD NOT ALLOWED
     * server - Resolved [org.springframework.web.HttpRequestMethodNotSupportedException: Request method 'GET' is not supported]
     *
     * 3. HTTPS requests are not allowed (invalid ssl signature)
     *
     * 4. adding Patch is not straightforward. java does not recogonise patch as a valid http method (who knows why)
     */

}