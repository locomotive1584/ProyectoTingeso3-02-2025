package com.project.kardex_microservice.controllers;

import com.project.kardex_microservice.entities.MovementEntity;
import com.project.kardex_microservice.services.MovementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/movements")
public class MovementController {
    @Autowired
    MovementService movementService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/")
    public ResponseEntity<List<MovementEntity>> getAllMovements() {
        return ResponseEntity.ok(movementService.getAllMovements());
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<MovementEntity> getMovementById(@PathVariable("id") long id) {
        return ResponseEntity.ok(movementService.getMovementById(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/clientId/{id}")
    public ResponseEntity<List<MovementEntity>> getMovementByClientId(@PathVariable("id") long id) {
        return ResponseEntity.ok(movementService.getMovementByClientId(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/byDate/{date}")
    public ResponseEntity<List<MovementEntity>> getMovementByDate(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(movementService.getMovementByDate(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/byDatesBetween/{date1}/{date2}")
    public ResponseEntity<List<MovementEntity>> getMovementByDateBetween(@PathVariable("date1") LocalDate date1, @PathVariable("date2") LocalDate date2) {
        return ResponseEntity.ok(movementService.getMovementByDatesBetween(date1, date2));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/byDatesBefore/{date}")
    public ResponseEntity<List<MovementEntity>> getMovementByDatesBefore(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(movementService.getMovementByDatesBefore(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/byDatesAfter/{date}")
    public ResponseEntity<List<MovementEntity>> getMovementByDatesAfter(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(movementService.getMovementByDatesAfter(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/unitId/{id}")
    public ResponseEntity<List<MovementEntity>> getMovementByUnitId(@PathVariable("id") long id) {
        return ResponseEntity.ok(movementService.getMovementByUnitId(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/")
    public ResponseEntity<MovementEntity> addMovement(@RequestBody MovementEntity movement) {
        return ResponseEntity.ok(movementService.saveMovement(movement));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<MovementEntity> deleteMovement(@PathVariable("id") long id) {
        movementService.deleteMovement(movementService.getMovementById(id));
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/del/all")
    public ResponseEntity<List<MovementEntity>> deleteAllMovements() {
        movementService.deleteAll();
        return ResponseEntity.noContent().build();
    }
}