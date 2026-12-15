package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import rs.ac.uns.ftn.dishcovery.models.Pantry;

@Repository
public class PantryRepositoryImpl implements PantryRepository {
    private final EntityManager entityManager;

    public PantryRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public List<Pantry> findByUserId(UUID userId) {
        return entityManager.createQuery("""
                SELECT p FROM Pantry p
                JOIN FETCH p.ingredient
                LEFT JOIN FETCH p.unit
                WHERE p.user.id = :userId
                ORDER BY p.ingredient.name, p.id
                """, Pantry.class).setParameter("userId", userId).getResultList();
    }

    public Optional<Pantry> findByIdAndUserId(Long id, UUID userId) {
        return entityManager.createQuery("""
                SELECT p FROM Pantry p
                WHERE p.id = :id AND p.user.id = :userId
                """, Pantry.class).setParameter("id", id)
                .setParameter("userId", userId).getResultStream().findFirst();
    }

    public void save(Pantry entry) {
        entityManager.persist(entry);
    }

    public void delete(Pantry entry) {
        entityManager.remove(entry);
    }

    @Override 
    public List<Long>findAvailableIngredientsIds(UUID userId){
        return entityManager.createQuery("""
            SELECT DISTINCT p.ingredient.id
            from Pantry p
            WHERE p.user.id=:userId
            AND (p.quantity IS NULL OR p.quantity > 0)
        """,Long.class).setParameter("userId", userId).getResultList();
    }

    @Override
    public long countAvailableIngredients(UUID userId) {
        return entityManager.createQuery("""
                SELECT COUNT(DISTINCT p.ingredient.id)
                FROM Pantry p
                WHERE p.user.id = :userId
                AND (p.quantity IS NULL OR p.quantity > 0)
                """, Long.class)
            .setParameter("userId", userId)
            .getSingleResult();
}
}
