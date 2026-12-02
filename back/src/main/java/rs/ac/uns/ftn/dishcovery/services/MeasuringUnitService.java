package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.enums.UnitType;
import rs.ac.uns.ftn.dishcovery.models.MeasuringUnit;
import rs.ac.uns.ftn.dishcovery.repositories.MeasuringUnitRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MeasuringUnitService {

    private final MeasuringUnitRepository measuringUnitRepository;

    public List<MeasuringUnit> getAllMeasuringUnits() {
        return measuringUnitRepository.findAllByOrderByNameAsc();
    }

    @Transactional
    public MeasuringUnit createMeasuringUnit(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Measuring unit name is required.");
        }
        if (trimmed.length() > 50) {
            throw new IllegalArgumentException("Measuring unit name can have at most 50 characters.");
        }
        if (measuringUnitRepository.existsByNameIgnoreCase(trimmed)) {
            throw new IllegalArgumentException("That measuring unit already exists.");
        }

        String abbreviation = uniqueAbbreviation(trimmed);
        return measuringUnitRepository.save(
                new MeasuringUnit(trimmed, abbreviation, UnitType.OTHER, null)
        );
    }

    private String uniqueAbbreviation(String name) {
        String base = name.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (base.isEmpty()) {
            base = "UNIT";
        }
        base = base.substring(0, Math.min(base.length(), 16));

        String candidate = base;
        int suffix = 2;
        while (measuringUnitRepository.existsByAbbreviationIgnoreCase(candidate)) {
            String suffixText = String.valueOf(suffix++);
            int keep = Math.min(base.length(), 16 - suffixText.length());
            candidate = base.substring(0, keep) + suffixText;
        }
        return candidate;
    }
}
