package mk.ukim.finki.wp.lab.service;

import mk.ukim.finki.wp.lab.model.Registration;

import java.util.List;

public interface RegistrationService {
    Registration register(String workshopTitle, String participantName,
                          String participantEmail, int numberOfSeats, String username);

    List<Registration> findAllByUsername(String username);

    List<Registration> findAllByWorkshopId(Long workshopId);

    void cancel(Long registrationId, String username);
}
