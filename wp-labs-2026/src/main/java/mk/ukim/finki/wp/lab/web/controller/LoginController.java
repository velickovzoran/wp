package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String getLoginPage() {
        return "login";
    }

    // @RequestMapping (не @GetMapping): Spring прави forward со оригиналниот метод,
    // па кај одбиен POST (на пр. delete) со @GetMapping би добил 405
    @RequestMapping("/access-denied")
    public String getAccessDeniedPage(HttpServletRequest request, Model model) {
        model.addAttribute("username", request.getRemoteUser());
        return "access-denied";
    }
}