package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.repositories.MealTypeRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class MealTypeService {

    private final MealTypeRepository mealTypeRepository;

    public MealTypeService(MealTypeRepository mealTypeRepository) {
        this.mealTypeRepository = mealTypeRepository;
    }

    public List<MealType> getAllMealTypes() {
        return mealTypeRepository.findAll();
    }

    public MealType getMealTypeById(Long id) {
        return mealTypeRepository.findById(id).orElse(null);
    }

    public MealType createMealType(MealType mealType) {
        if (mealType == null) throw new IllegalArgumentException("MealType ne sme biti null.");
        if (mealType.getId() != null) throw new IllegalArgumentException("Id mora biti null pri kreiranju.");
        return mealTypeRepository.save(mealType);
    }

    public MealType updateMealType(Long id, MealType mealType) {
        if (mealType == null) throw new IllegalArgumentException("MealType ne sme biti null.");
        MealType existing = mealTypeRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Trazeni entitet nije pronadjen.");
        }
        existing.setName(mealType.getName());
        return mealTypeRepository.save(existing);
    }

    public void deleteMealType(Long id) {
        MealType entity = mealTypeRepository.findById(id).orElse(null);
        if (entity == null) {
            throw new NoSuchElementException("Trazeni entitet nije pronadjen.");
        }
        mealTypeRepository.deleteById(id);
    }
}
