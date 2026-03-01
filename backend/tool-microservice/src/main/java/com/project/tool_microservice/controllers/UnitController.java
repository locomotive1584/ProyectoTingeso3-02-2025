package com.project.tool_microservice.controllers;

import com.project.tool_microservice.entities.UnitEntity;
import com.project.tool_microservice.services.UnitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/units")
public class UnitController {
    @Autowired
    UnitService unitService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/")
    public ResponseEntity<List<UnitEntity>> getAllUnits() {
        List<UnitEntity> units = unitService.getAllUnits();
        return ResponseEntity.ok(units);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UnitEntity> getUnitById(@PathVariable("id") long id) {
        UnitEntity unitEntity = unitService.getUnitById(id);
        return ResponseEntity.ok(unitEntity);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
	@GetMapping("/tool/{toolId}/available")
    public ResponseEntity<List<UnitEntity>> getAvailableUnitsByToolId(@PathVariable("toolId") long toolId) {
        List<UnitEntity> units = unitService.getUnitsByToolIdAndState(toolId, "disponible");
        return ResponseEntity.ok(units);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
	@GetMapping("/tool/{toolId}/first-available")
    public ResponseEntity<UnitEntity> getFirstAvailableUnitByToolId(@PathVariable("toolId") long toolId) throws Exception {
        UnitEntity unit = unitService.getAvaliableUnit(toolId);
        if (unit != null) {
            return ResponseEntity.ok(unit);
        } else {
            return ResponseEntity.noContent().build();
        }
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
	@PostMapping("/")
    public ResponseEntity<UnitEntity> createUnit(@RequestBody UnitEntity unitEntity) throws Exception {
        UnitEntity unitEntitySaved = unitService.saveUnit(unitEntity);
        return ResponseEntity.ok(unitEntitySaved);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
	@PostMapping("/{toolId}/{quantity}/{state}")
    public ResponseEntity<UnitEntity> createQuantityUnits(@PathVariable("toolId") long toolId, @PathVariable("quantity") int quantity, @PathVariable("state") String state) throws Exception {
        UnitEntity unitEntity = unitService.saveQuantity(toolId, quantity, state);
        return ResponseEntity.ok(unitEntity);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
	@DeleteMapping("/{id}")
    public ResponseEntity<UnitEntity> deleteUnit(@PathVariable("id") long id) throws Exception{
        var unitEntity = unitService.deleteUnit(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
	@PutMapping("/")
    public ResponseEntity<UnitEntity> updateUnit(@RequestBody UnitEntity unitEntity) throws Exception {
        UnitEntity unit = unitService.updateUnit(unitEntity);
        return ResponseEntity.ok(unit);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
	@DeleteMapping("/del/all")
    public ResponseEntity<UnitEntity> deleteAllUnits() throws Exception {
        unitService.deleteAll();
        return ResponseEntity.noContent().build();
    }
}
