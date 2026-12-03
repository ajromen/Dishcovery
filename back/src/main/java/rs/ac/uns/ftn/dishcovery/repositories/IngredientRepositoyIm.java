package rs.ac.uns.ftn.dishcovery.repositories;

import javax.swing.text.html.parser.Entity;

import jakarta.persistence.EntityManager;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import java.util.List;
@org.springframework.stereotype.Repository
public class IngredientRepositoyIm implements IngredientRepository {
    private final EntityManager entityManager;

    public IngredientRepositoyIm(EntityManager entityManager){
        this.entityManager=entityManager;
    }

    @Override 
    public List<Ingredient> getAllIngredients(){
        return entityManager.createQuery("""
            Select i
            from Ingredient i
            order by i.name
        """,Ingredient.class).getResultList();
    }

    @Override 
    public List<Ingredient>findByName(String name){
        return entityManager.createQuery("""
            select i
            from Ingredient i
            where LOWER(i.name) like :name ESCAPE '!'
            order by i.name
        """,Ingredient.class)
        .setParameter("name", "%" + (name == null ? "" : name.trim().toLowerCase(java.util.Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_")) + "%")
        .getResultList();
    }

    @Override
    public List<Ingredient> searchByName(String name, int limit) {
        return entityManager.createQuery("""
            select i
            from Ingredient i
            left join fetch i.category
            where LOWER(i.name) like :name ESCAPE '!'
            order by i.name
        """, Ingredient.class)
                .setParameter("name", "%" + (name == null ? "" : name.trim().toLowerCase(java.util.Locale.ROOT)
                        .replace("!", "!!").replace("%", "!%").replace("_", "!_")) + "%")
                .setMaxResults(limit)
                .getResultList();
    }
}
