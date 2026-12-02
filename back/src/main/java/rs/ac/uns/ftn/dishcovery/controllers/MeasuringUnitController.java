package rs.ac.uns.ftn.dishcovery.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.dishcovery.models.MeasuringUnit;
import rs.ac.uns.ftn.dishcovery.services.MeasuringUnitService;

import java.util.List;

@RestController
@RequestMapping("/api/measuring-units")
@RequiredArgsConstructor
public class MeasuringUnitController {

    private final MeasuringUnitService measuringUnitService;

    @GetMapping
    public List<MeasuringUnit> getAllMeasuringUnits() {
        return measuringUnitService.getAllMeasuringUnits();
    }
}
