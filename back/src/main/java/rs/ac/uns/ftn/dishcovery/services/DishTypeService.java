package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.DishType;
import rs.ac.uns.ftn.dishcovery.repositories.DishTypeRepository;

import java.util.List;
import java.util.Optional;

@Service
public class DishTypeService {

    private final DishTypeRepository dishTypeRepository;

    public DishTypeService(DishTypeRepository dishTypeRepository) {
        this.dishTypeRepository = dishTypeRepository;
    }

    public List<DishType> getAllDishTypes() {
        return dishTypeRepository.findAll();
    }

    public Optional<DishType> getDishTypeById(Long id) {
        return dishTypeRepository.findById(id);
    }

    public DishType createDishType(DishType dishType) {
        return dishTypeRepository.save(dishType);
    }

    public Optional<DishType> updateDishType(Long id, DishType dishType) {
        return dishTypeRepository.findById(id).map(existingDishType -> {
            existingDishType.setName(dishType.getName());
            return dishTypeRepository.save(existingDishType);
        });
    }

    public void deleteDishType(Long id) {
        dishTypeRepository.deleteById(id);
    }
}
