package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;

@Controller
@RequestMapping("/registration")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping
    public String register(@RequestParam(required = false) String workshopTitle,
                           @RequestParam(required = false) String participantName,
                           @RequestParam(required = false) String participantEmail,
                           @RequestParam(required = false, defaultValue = "0") Integer numSeats,
                           @RequestHeader(value = "User-Agent", required = false) String userAgent,
                           HttpServletRequest request,
                           Principal principal,
                           Model model) {
        try {
            // username се зема од најавениот корисник, не од формата
            Registration registration = registrationService.register(
                    workshopTitle, participantName, participantEmail, numSeats, principal.getName());
            model.addAttribute("registration", registration);
            model.addAttribute("ipAddress", request.getRemoteAddr());
            model.addAttribute("browser", userAgent);
            return "registrationConfirmation";
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }
}
