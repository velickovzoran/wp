package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final InstructorRepository instructorRepository;
    private final RegistrationRepository registrationRepository;

    public WorkshopServiceImpl(WorkshopRepository workshopRepository,
                               InstructorRepository instructorRepository,
                               RegistrationRepository registrationRepository) {
        this.workshopRepository = workshopRepository;
        this.instructorRepository = instructorRepository;
        this.registrationRepository = registrationRepository;
    }

    @Override
    public List<Workshop> listAll() {
        return workshopRepository.findAll();
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {
        return workshopRepository.findAll().stream()
                .filter(w -> maxPrice == null || w.getPrice() <= maxPrice)
                .filter(w -> (text == null || text.isBlank())
                        || w.getTitle().toLowerCase().contains(text.toLowerCase())
                        || w.getCategory().toLowerCase().contains(text.toLowerCase()))
                .toList();
    }

    @Override
    public Optional<Workshop> findById(Long id) {
        return workshopRepository.findById(id);
    }

    @Override
    public Workshop create(String title, String category, Double price, Integer capacity, Long instructorId) {
        Instructor instructor = validate(title, category, price, capacity, instructorId);
        return workshopRepository.save(new Workshop(title, category, price, capacity, instructor));
    }

    @Override
    public Workshop update(Long id, String title, String category, Double price, Integer capacity, Long instructorId) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));
        Instructor instructor = validate(title, category, price, capacity, instructorId);
        workshop.setTitle(title);
        workshop.setCategory(category);
        workshop.setPrice(price);
        workshop.setCapacity(capacity);
        workshop.setInstructor(instructor);
        return workshopRepository.save(workshop);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        registrationRepository.deleteAll(registrationRepository.findAllByWorkshop_Id(id));
        workshopRepository.deleteById(id);
    }

    @Override
    public List<Workshop> findAllByInstructor(Long instructorId) {
        return workshopRepository.findAllByInstructor_Id(instructorId);
    }

    private Instructor validate(String title, String category, Double price, Integer capacity, Long instructorId) {
        if (title == null || title.isBlank() || category == null || category.isBlank()) {
            throw new IllegalArgumentException("Title and category are required");
        }
        if (price == null || price < 0 || capacity == null || capacity < 0) {
            throw new IllegalArgumentException("Price and capacity must be non-negative");
        }
        return instructorRepository.findById(instructorId)
                .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
    }

    @Override
    public boolean canEdit(Long workshopId, String username, boolean isAdmin) {
        if (isAdmin) return true;
        if (username == null) return false;
        return workshopRepository.findById(workshopId)
                .map(w -> w.getInstructor() != null && username.equals(w.getInstructor().getUsername()))
                .orElse(false);
    }

    @Override
    public List<Workshop> findAllByInstructorUsername(String username) {
        return workshopRepository.findAllByInstructor_Username(username);
    }
}