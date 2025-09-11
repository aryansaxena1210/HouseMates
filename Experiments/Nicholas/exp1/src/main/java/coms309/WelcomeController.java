package coms309;

import org.springframework.web.bind.annotation.*;

@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Hello, I'm glad you were able to figure out how this runs given the complicated instructions that were given.";
    }
    
    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        return "Hello, " + name + " I'm sorry that you were made aware of this program's existence, you will forget, worry not.";
    }

    @GetMapping("/{name}"+"/{address}")
    public String welcome(@PathVariable String name, @PathVariable String address) {
        return "Hello, "+name+"I know where you live.... "+address;
    }



}
