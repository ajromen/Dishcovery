package rs.ac.uns.ftn.dishcovery.models;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "location")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id")
    private Region region;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id")
    private City city;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    public Location(Country country, Region region, City city) {
        this.country = country;
        this.region = region;
        this.city = city;
    }


    @PrePersist
    @PreUpdate
    private void validateHierarchy() {
        if (region != null && !region.getCountry().getId().equals(country.getId())) {
            throw new IllegalStateException("Region does not belong to the selected country");
        }
        if (city != null) {
            if (region == null) {
                throw new IllegalStateException("City requires a region");
            }
            if (!city.getRegion().getId().equals(region.getId())) {
                throw new IllegalStateException("City does not belong to the selected region");
            }
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Location other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
