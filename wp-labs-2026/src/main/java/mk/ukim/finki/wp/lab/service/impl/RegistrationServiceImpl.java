package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final WorkshopRepository workshopRepository;

    public RegistrationServiceImpl(RegistrationRepository registrationRepository,
                                   WorkshopRepository workshopRepository) {
        this.registrationRepository = registrationRepository;
        this.workshopRepository = workshopRepository;
    }

    @Override
    @Transactional
    public Registration register(String workshopTitle, String participantName,
                                 String participantEmail, int numberOfSeats, String username) {

        if (isEmpty(workshopTitle) || isEmpty(participantName)
                || isEmpty(participantEmail) || numberOfSeats < 1) {
            throw new IllegalArgumentException("Please fill in all fields correctly");
        }

        Workshop workshop = workshopRepository.findByTitle(workshopTitle)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        if (username != null && registrationRepository.existsByUsernameAndWorkshop_Id(username, workshop.getId())) {
            throw new IllegalArgumentException("Already registered for this workshop");
        }

        if (numberOfSeats > workshop.getCapacity()) {
            throw new IllegalArgumentException("Not enough free seats");
        }

        workshop.setCapacity(workshop.getCapacity() - numberOfSeats);
        workshopRepository.save(workshop);

        Registration registration = new Registration(workshop, participantName,
                participantEmail, numberOfSeats, username);
        return registrationRepository.save(registration);
    }

    @Override
    public List<Registration> findAllByUsername(String username) {
        return registrationRepository.findAllByUsername(username);
    }

    @Override
    public List<Registration> findAllByWorkshopId(Long workshopId) {
        return registrationRepository.findAllByWorkshop_Id(workshopId);
    }

    @Override
    @Transactional
    public void cancel(Long registrationId, String username) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));

        if (registration.getUsername() == null || !registration.getUsername().equals(username)) {
            throw new AccessDeniedException("You can cancel only your own registrations");
        }

        Workshop workshop = registration.getWorkshop();
        if (workshop != null) {
            workshop.setCapacity(workshop.getCapacity() + registration.getNumberOfSeats());
            workshopRepository.save(workshop);
        }

        registrationRepository.delete(registration);
    }

    private boolean isEmpty(String s) {
        return s == null || s.isBlank();
    }
}
