package rs.ac.uns.ftn.dishcovery.models;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "shopping_list")
public class ShoppingList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "creation_time", nullable = false, updatable = false)
    private Instant creationTime;

    @PrePersist
    private void onCreate() { creationTime = Instant.now(); }

    @Column(name = "shopping_date")
    private LocalDate shoppingDate;

    @Column(name = "shopping_time")
    private LocalTime shoppingTime;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "archived")
    private Boolean archived = false;

    @org.hibernate.annotations.ColumnDefault("false")
    @Column(name = "permanently_active", nullable = false)
    private boolean permanentlyActive = false;

    @org.hibernate.annotations.ColumnDefault("false")
    @Column(name = "reminder_sent", nullable = false)
    private boolean reminderSent = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "shoppingList", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ShoppingListItem> items = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ShoppingList other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}
