package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Controller
public class WorkshopController {

    private final WorkshopService workshopService;
    private final InstructorService instructorService;

    public WorkshopController(WorkshopService workshopService, InstructorService instructorService) {
        this.workshopService = workshopService;
        this.instructorService = instructorService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/workshops";
    }

    @GetMapping("/workshops")
    public String getWorkshopsPage(@RequestParam(required = false) String text,
                                   @RequestParam(required = false) Double maxPrice,
                                   @RequestParam(required = false) Long instructorId,
                                   @RequestParam(required = false) String errorMessage,
                                   HttpServletRequest request,
                                   Model model) {
        if (text != null && text.isBlank()) text = null;

        List<Workshop> workshops;
        if (instructorId != null) {
            workshops = workshopService.findAllByInstructor(instructorId);
        } else if (text != null || maxPrice != null) {
            workshops = workshopService.search(text, maxPrice);
        } else {
            workshops = workshopService.listAll();
        }

        if (errorMessage != null && !errorMessage.isBlank()) {
            model.addAttribute("errorMessage", errorMessage);
        }
        model.addAttribute("workshops", workshops);
        model.addAttribute("text", text);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("selectedInstructorId", instructorId);
        // null за ненајавен корисник
        model.addAttribute("currentUsername", request.getRemoteUser());
        return "listWorkshops";
    }

    @GetMapping("/workshops/workshop-form")
    public String getAddWorkshopPage(HttpServletRequest request, Model model) {
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("currentInstructor", loggedInInstructor(request).orElse(null));
        return "workshop-form";
    }

    @GetMapping("/workshops/workshop-form/{id}")
    public String getEditWorkshopForm(@PathVariable Long id, HttpServletRequest request, Model model) {
        // инструкторот не смее ни да ја отвори формата за туѓа работилница
        if (!workshopService.canEdit(id, request.getRemoteUser(), request.isUserInRole("ADMIN"))) {
            throw new AccessDeniedException("You are not allowed to edit this workshop");
        }

        Optional<Workshop> workshop = workshopService.findById(id);
        if (workshop.isEmpty()) {
            return "redirect:/workshops?errorMessage=WorkshopNotFound";
        }
        model.addAttribute("workshop", workshop.get());
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("currentInstructor", loggedInInstructor(request).orElse(null));
        return "workshop-form";
    }

    @PostMapping("/workshops/add")
    public String saveWorkshop(@RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam(required = false) Long instructorId,
                               HttpServletRequest request) {
        try {
            workshopService.create(title, category, price, capacity,
                    resolveInstructorId(request, instructorId));
            return "redirect:/workshops";
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/workshops/edit/{workshopId}")
    public String editWorkshop(@PathVariable Long workshopId,
                               @RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam(required = false) Long instructorId,
                               HttpServletRequest request) {
        // надвор од try-от, за да не биде фатен од catch-от и да стигне до Spring Security
        if (!workshopService.canEdit(workshopId, request.getRemoteUser(), request.isUserInRole("ADMIN"))) {
            throw new AccessDeniedException("You are not allowed to edit this workshop");
        }

        try {
            workshopService.update(workshopId, title, category, price, capacity,
                    resolveInstructorId(request, instructorId));
            return "redirect:/workshops";
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/workshops/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id) {
        workshopService.deleteById(id);
        return "redirect:/workshops";
    }

    /**
     * INSTRUCTOR секогаш го добива својот id, без оглед на тоа што е испратено од формата -
     * не смее да ја префрли работилницата на друг инструктор. ADMIN го избира од листата.
     */
    private Long resolveInstructorId(HttpServletRequest request, Long instructorIdFromForm) {
        if (request.isUserInRole("INSTRUCTOR")) {
            return loggedInInstructor(request)
                    .map(Instructor::getId)
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
        }
        if (instructorIdFromForm == null) {
            throw new IllegalArgumentException("Instructor is required");
        }
        return instructorIdFromForm;
    }

    private Optional<Instructor> loggedInInstructor(HttpServletRequest request) {
        if (!request.isUserInRole("INSTRUCTOR") || request.getRemoteUser() == null) {
            return Optional.empty();
        }
        return instructorService.findByUsername(request.getRemoteUser());
    }
}
