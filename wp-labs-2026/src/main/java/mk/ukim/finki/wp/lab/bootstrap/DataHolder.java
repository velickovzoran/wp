package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataHolder {

    private final InstructorRepository instructorRepository;
    private final WorkshopRepository workshopRepository;

    public DataHolder(InstructorRepository instructorRepository, WorkshopRepository workshopRepository) {
        this.instructorRepository = instructorRepository;
        this.workshopRepository = workshopRepository;
    }

    @PostConstruct
    public void init() {
        if (instructorRepository.count() == 0) {
            // username е во формат ime.prezime, исто како во UserDetailsService
            instructorRepository.saveAll(List.of(
                    new Instructor("Ana", "Petrovska", "ana@finki.mk", "Programming", "ana.petrovska"),
                    new Instructor("Marko", "Stojanov", "marko@finki.mk", "DevOps", "marko.stojanov"),
                    new Instructor("Elena", "Ristova", "elena@finki.mk", "Design", "elena.ristova")
            ));
        }

        // Postgres (prod) ги чува инструкторите од Lab 3 без username, па тука им се доделува
        instructorRepository.findAll().forEach(i -> {
            if (i.getUsername() == null) {
                i.setUsername((i.getName() + "." + i.getSurname()).toLowerCase());
                instructorRepository.save(i);
            }
        });

        if (workshopRepository.count() == 0) {
            List<Instructor> instructors = instructorRepository.findAll(Sort.by("id"));
            Instructor i1 = instructors.get(0);
            Instructor i2 = instructors.get(1);
            Instructor i3 = instructors.get(2);

            workshopRepository.saveAll(List.of(
                    new Workshop("Spring Boot Basics", "Programming", 1500, 20, i1),
                    new Workshop("Intro to Docker", "DevOps", 1200, 15, i2),
                    new Workshop("UI/UX Fundamentals", "Design", 1000, 10, i3),
                    new Workshop("Machine Learning 101", "AI", 2500, 0, i1),
                    new Workshop("Git & GitHub", "Programming", 500, 30, i2),
                    new Workshop("Photography for Beginners", "Media", 800, 12, i3),
                    new Workshop("Video Editing", "Media", 1300, 8, i3),
                    new Workshop("Public Speaking", "Soft Skills", 600, 25, i1),
                    new Workshop("SQL for Everyone", "Databases", 900, 18, i2),
                    new Workshop("Cybersecurity Essentials", "Security", 2000, 5, i2)
            ));
        }
    }
}
