package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/my-registrations")
public class MyRegistrationsController {

    private final RegistrationService registrationService;

    public MyRegistrationsController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public String getMyRegistrations(Principal principal, Model model) {
        List<Registration> registrations = registrationService.findAllByUsername(principal.getName());
        model.addAttribute("registrations", registrations);
        model.addAttribute("username", principal.getName());
        return "myRegistrations";
    }

    @PostMapping("/{id}/cancel")
    public String cancelRegistration(@PathVariable Long id, Principal principal) {
        // AccessDeniedException намерно не се фаќа - Spring Security ја прикажува /access-denied
        try {
            registrationService.cancel(id, principal.getName());
            return "redirect:/my-registrations";
        } catch (IllegalArgumentException e) {
            return "redirect:/my-registrations?errorMessage="
                    + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }
}
