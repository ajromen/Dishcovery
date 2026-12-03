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
        return dishTypeRepository.findById(id).orElse(null);
    }

    public DishType createDishType(DishType dishType) {
        if (dishType == null) throw new IllegalArgumentException("DishType ne sme biti null.");
        if (dishType.getId() != null) throw new IllegalArgumentException("Id mora biti null pri kreiranju.");
        return dishTypeRepository.save(dishType);
    }

    public DishType updateDishType(Long id, DishType dishType) {
        if (dishType == null) throw new IllegalArgumentException("DishType ne sme biti null.");
        DishType existing = dishTypeRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Trazeni entitet nije pronadjen.");
        }
        existing.setName(dishType.getName());
        return dishTypeRepository.save(existing);
    }

    public void deleteDishType(Long id) {
        DishType entity = dishTypeRepository.findById(id).orElse(null);
        if (entity == null) {
            throw new NoSuchElementException("Trazeni entitet nije pronadjen.");
        }
        dishTypeRepository.deleteById(id);
    }
}
