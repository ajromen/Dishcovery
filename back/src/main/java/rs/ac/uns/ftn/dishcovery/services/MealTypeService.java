package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.repositories.MealTypeRepository;

import java.util.List;
import java.util.Optional;

@Service
public class MealTypeService {

    private final MealTypeRepository mealTypeRepository;

    public MealTypeService(MealTypeRepository mealTypeRepository) {
        this.mealTypeRepository = mealTypeRepository;
    }

    public List<MealType> getAllMealTypes() {
        return mealTypeRepository.findAll();
    }

    public Optional<MealType> getMealTypeById(Long id) {
        return mealTypeRepository.findById(id);
    }

    public MealType createMealType(MealType mealType) {
        return mealTypeRepository.save(mealType);
    }

    public Optional<MealType> updateMealType(Long id, MealType mealType) {
        return mealTypeRepository.findById(id).map(existingMealType -> {
            existingMealType.setName(mealType.getName());
            return mealTypeRepository.save(existingMealType);
        });
    }

    public void deleteMealType(Long id) {
        mealTypeRepository.deleteById(id);
    }
}
