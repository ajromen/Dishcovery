package rs.ac.uns.ftn.dishcovery.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import rs.ac.uns.ftn.dishcovery.enums.UnitType;

import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "measuring_unit")
public class MeasuringUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = "abbreviation", nullable = false, unique = true, length = 16)
    private String abbreviation;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit_type", nullable = false, length = 16)
    private UnitType unitType;

    @Column(name = "factor_to_base")
    private Double factorToBase;

    public MeasuringUnit(String name, String abbreviation, UnitType unitType, Double factorToBase) {
        this.name = name;
        this.abbreviation = abbreviation;
        this.unitType = unitType;
        this.factorToBase = factorToBase;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MeasuringUnit other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}