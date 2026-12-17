package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/my-workshops")
public class InstructorDashboardController {

    private final WorkshopService workshopService;
    private final RegistrationService registrationService;

    public InstructorDashboardController(WorkshopService workshopService,
                                         RegistrationService registrationService) {
        this.workshopService = workshopService;
        this.registrationService = registrationService;
    }

    @GetMapping
    public String getMyWorkshops(Principal principal, Model model) {
        List<Workshop> workshops = workshopService.findAllByInstructorUsername(principal.getName());

        Map<Long, Integer> registrationCount = new HashMap<>();
        Map<Long, Integer> bookedSeats = new HashMap<>();
        for (Workshop w : workshops) {
            List<Registration> registrations = registrationService.findAllByWorkshopId(w.getId());
            registrationCount.put(w.getId(), registrations.size());
            bookedSeats.put(w.getId(), registrations.stream().mapToInt(Registration::getNumberOfSeats).sum());
        }

        model.addAttribute("workshops", workshops);
        model.addAttribute("registrationCount", registrationCount);
        model.addAttribute("bookedSeats", bookedSeats);
        return "myWorkshops";
    }

    @GetMapping("/{id}/participants")
    public String getParticipants(@PathVariable Long id, HttpServletRequest request, Model model) {
        if (!workshopService.canEdit(id, request.getRemoteUser(), request.isUserInRole("ADMIN"))) {
            throw new AccessDeniedException("This workshop is not yours");
        }

        model.addAttribute("workshop", workshopService.findById(id).orElse(null));
        model.addAttribute("registrations", registrationService.findAllByWorkshopId(id));
        return "participants";
    }
}
