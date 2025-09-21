package coms309.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.jdi.request.EventRequest;
import coms309.clubs.Club;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;

import static org.springframework.web.bind.annotation.RequestMethod.PATCH;

/**
 * Author - Aryan Saxena
 */
@RestController
public class EventsController {
    private HashMap<Integer, Event> events = new HashMap<>();


    @GetMapping("/events")
    public HashMap<Integer, Event> getEvents(){
        return events;
    }

    @PostMapping("/events")
    public void createEvents(@RequestBody Event event){
        events.put(event.getId(), event);

        RestTemplate restTemplate = new RestTemplate();
        String url = "http://localhost:8080/clubs/event";  // your ClubsController endpoint
        restTemplate.postForObject(url, event, Event.class);
    }

    @PatchMapping("/events")
    public void editEvent(@RequestBody Event event) throws IOException {
        this.events.replace(event.getId(), event);

//        RestTemplate temp = new RestTemplate();
//        String url = "http://localhost:8080/clubs/event";
//        temp.patchForObject(url, event, Event.class);

        URL url = new URL("http://localhost:8080/clubs/event");
        HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();

        httpURLConnection.setRequestMethod("POST");
        httpURLConnection.setRequestProperty("X-HTTP-Method-Override", "PATCH");

        httpURLConnection.setRequestProperty("Content-Type", "application/json; utf-8");
        httpURLConnection.setDoOutput(true);

        ObjectMapper mapper = new ObjectMapper();
        String jsonInputString = mapper.writeValueAsString(event);

        try(OutputStream os = httpURLConnection.getOutputStream()) {
            byte[] input = jsonInputString.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        // Trigger request
        int responseCode = httpURLConnection.getResponseCode();
        System.out.println("PATCH Response Code: " + responseCode);
    }
}
