package rs.ac.uns.ftn.dishcovery.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@org.hibernate.annotations.Check(constraints = "rating_value BETWEEN 1 AND 5")
@Getter
@Setter
@NoArgsConstructor
@Table(name = "recipe_rating", uniqueConstraints =
        @UniqueConstraint(name = "uk_recipe_rating_user", columnNames = {"recipe_id", "user_id"}))
public class RecipeRating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "rating_value", nullable = false)
    private Integer value;
}
