package kz.iitu.springlab;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecurityController {

    @GetMapping("/user")
    public String userPage() {
        return "USER PAGE - Access granted!";
    }

    @GetMapping("/admin")
    public String adminPage() {
        return "ADMIN PAGE - Access granted!";
    }
}