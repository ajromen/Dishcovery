package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.DishType;
import rs.ac.uns.ftn.dishcovery.repositories.DishTypeRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class DishTypeService {

    private final DishTypeRepository dishTypeRepository;

    public DishTypeService(DishTypeRepository dishTypeRepository) {
        this.dishTypeRepository = dishTypeRepository;
    }

    public List<DishType> getAllDishTypes() {
        return dishTypeRepository.findAll();
    }

    public DishType getDishTypeById(Long id) {
        if (id == null) throw new IllegalArgumentException("Id can't be null.");
        return dishTypeRepository.findById(id).orElse(null);
    }

    public DishType createDishType(DishType dishType) {
        if (dishType == null) throw new IllegalArgumentException("DishType cannot be null.");
        if (dishType.getId() != null) throw new IllegalArgumentException("Id must be null when creating.");
        return dishTypeRepository.save(dishType);
    }

    public DishType updateDishType(Long id, DishType dishType) {
        if (id == null || dishType == null) throw new IllegalArgumentException("Parameters can't be null.");
        DishType existing = dishTypeRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Requested entity was not found.");
        }
        existing.setName(dishType.getName());
        return dishTypeRepository.save(existing);
    }

    public void deleteDishType(Long id) {
        if (id == null) throw new IllegalArgumentException("Id can't be null.");
        DishType entity = dishTypeRepository.findById(id).orElse(null);
        if (entity == null) {
            throw new NoSuchElementException("Requested entity was not found.");
        }
        dishTypeRepository.deleteById(id);
    }
}
