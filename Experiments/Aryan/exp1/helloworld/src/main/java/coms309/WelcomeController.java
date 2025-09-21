package coms309;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 309";
    }
    
    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        return "Hello and welcome to COMS 309: " + name;
    }

    @GetMapping("/1/{echo}")
    public String echo(@PathVariable String echo, @RequestParam(required = false) String id) {
        return "echo message: " + echo + " \n and id IF query param mentioned is: " + id;
    }

//    //testing on how would the application fail if i have 2 paths of the same patterns
//    //"/{name}" and "{/notName}" have the same mapping. will it fail during compilation stage?
//    // if not what response do I get?
//    @GetMapping("/{notName}")
//    public String echo2(@PathVariable String notName) {
//        return "if you see this, then the notNameCode is running";
//    }
//    //update - did NOT fail during compilation stage
//    //error - "no explicit mapping" to this url, 500 status

    @PostMapping("/test-post")
    ResponseEntity<?> funcName(@RequestBody PostRequest variName) {
        return ResponseEntity.ok(variName);
        /*
        * LEARNING ERRORS:
        *
        * 1. no reqeust body is provided:
        * "org.springframework.http.converter.HttpMessageNotReadableException: Required request body is missing:"
        *
        * 2. when all correct:
        *  log is seen in server and response is there
        *
        * 3. when we pass post-body withOUT a key "variable" (again, i want to see how it fails):
        * defaults "variable"=null if nothing is passed
        *
        *
        *
        * */
    }
}

class PostRequest {
    private final String variable;

    @JsonCreator
    public PostRequest(@JsonProperty("variable") String variable) {
        this.variable = variable;
        System.out.println("you should see this on the server: " + variable);
    }
    public String getVariable() {
        return variable;
    }
}

