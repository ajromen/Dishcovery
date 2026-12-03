package rs.ac.uns.ftn.dishcovery.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import rs.ac.uns.ftn.dishcovery.enums.UserRole;

import java.util.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "biography", length = 1000)
    private String biography;

    @Column(name = "number_of_recipes", nullable = false)
    private Integer numberOfRecipes = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 16)
    private UserRole role = UserRole.USER;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_picture_id")
    private Image profilePicture;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "recently_viewed", columnDefinition = "uuid[]")
    private List<UUID> recentlyViewed = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "user_liked_recipe", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "recipe_id")
    private Set<UUID> likedRecipes = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}