package Tourmate.accompany.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "my_tour_favorite", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "tour_id"})
})
public class MyTourFavorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tour_id")
    private MyTour tour;

    public MyTourFavorite() {}

    public MyTourFavorite(User user, MyTour tour) {
        this.user = user;
        this.tour = tour;

        tour.getFavorites().add(this);
    }
}