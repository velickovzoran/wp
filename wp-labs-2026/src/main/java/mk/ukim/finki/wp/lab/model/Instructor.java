package mk.ukim.finki.wp.lab.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import jakarta.persistence.Column;
import java.util.List;

@Data
@NoArgsConstructor
@Entity
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String surname;
    private String email;
    private String expertise;

    @OneToMany(mappedBy = "instructor")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Workshop> workshops;

    @Column(unique = true)
    private String username;

    public Instructor(String name, String surname, String email, String expertise, String username) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.expertise = expertise;
        this.username = username;
    }
}