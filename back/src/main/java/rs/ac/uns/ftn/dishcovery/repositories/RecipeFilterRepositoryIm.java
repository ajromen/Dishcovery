package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;

import javax.swing.text.html.parser.Entity;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;

import jakarta.persistence.EntityManager;
import rs.ac.uns.ftn.dishcovery.models.Allergen;
import rs.ac.uns.ftn.dishcovery.models.Diet;
import rs.ac.uns.ftn.dishcovery.models.DishType;
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.models.MeasuringUnit;
import rs.ac.uns.ftn.dishcovery.models.PreparationType;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

@Repository 
public class RecipeFilterRepositoryIm implements RecipeFilterRepository {
    
    private final EntityManager entityManager;

    public RecipeFilterRepositoryIm(EntityManager entityManager){
        this.entityManager=entityManager;
    }
    @Override 
    public List<DishType>findAllDishType(){

        return entityManager.createQuery("""
                select d
                from DishType d
                order by d.name
                """,DishType.class).getResultList();
    }

    @Override 
    public List<Diet>findAllDiets(){
        return entityManager.createQuery("""
            select d
            from Diet d
            order by d.name
        """,Diet.class).getResultList();
    }

    @Override 
    public List<MealType>findAllMeals(){
        return entityManager.createQuery("""
            select m
            from MealType m
            order by m.name
        """,MealType.class).getResultList();
    }

    @Override
    public List<PreparationType> findAllPreparationTypes(){
        return entityManager.createQuery("""
            select pt
            from PreparationType pt
            order by pt.name
        """,PreparationType.class).getResultList();
    }

    @Override 
    public List<Allergen>findAllAllergens(){
        return entityManager.createQuery("""
            select a
            from Allergen a
            order by a.name
        """,Allergen.class).getResultList();
    }

    @Override
    public List<MeasuringUnit> findAllMeasuringUnits() {
        return entityManager.createQuery("""
            select u
            from MeasuringUnit u
            order by u.name
        """, MeasuringUnit.class).getResultList();
    }

}
