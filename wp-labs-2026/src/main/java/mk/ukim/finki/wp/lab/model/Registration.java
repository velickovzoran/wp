package mk.ukim.finki.wp.lab.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Workshop workshop;

    private String participantName;
    private String participantEmail;
    private int numberOfSeats;

    // корисникот што ја креирал регистрацијата (најавениот USER)
    private String username;

    public Registration(Workshop workshop, String participantName, String participantEmail,
                        int numberOfSeats, String username) {
        this.workshop = workshop;
        this.participantName = participantName;
        this.participantEmail = participantEmail;
        this.numberOfSeats = numberOfSeats;
        this.username = username;
    }

    public double getTotalPrice() {
        return workshop == null ? 0 : workshop.getPrice() * numberOfSeats;
    }
}
