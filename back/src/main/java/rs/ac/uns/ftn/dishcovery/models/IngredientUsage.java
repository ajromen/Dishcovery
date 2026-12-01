package rs.ac.uns.ftn.dishcovery.models;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import rs.ac.uns.ftn.dishcovery.enums.UnitType;


@MappedSuperclass
@Getter
@Setter
public abstract class IngredientUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column(name = "quantity") // if == null => to taste
    private Double quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "measuring_unit_id")
    private MeasuringUnit unit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;
}

