package rs.ac.uns.ftn.dishcovery.models;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Objects;


@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "ingredient_user")
public class Pantry extends IngredientUsage {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "brand", length = 200)
    private String brand;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pantry other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}