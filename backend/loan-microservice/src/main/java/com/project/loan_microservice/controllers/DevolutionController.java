package com.project.loan_microservice.controllers;

import com.project.loan_microservice.entities.DevolutionEntity;
import com.project.loan_microservice.services.DevolutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/devolutions")
public class DevolutionController {
    @Autowired
    DevolutionService devolutionService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/")
    public ResponseEntity<List<DevolutionEntity>> getAllDevolutions() {
        return ResponseEntity.ok(devolutionService.getAllDevolutions());
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/cost/{id}")
    public ResponseEntity<Long> getDevolutionCost(@PathVariable("id") long id) {
        return ResponseEntity.ok(devolutionService.calculateCost(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<DevolutionEntity> getDevolutionById(@PathVariable("id") long id) {
        return ResponseEntity.ok(devolutionService.getDevolutionById(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/")
    public ResponseEntity<DevolutionEntity> createDevolution(@RequestBody Map<String, Long> payload) {
        Long loanId = payload.get("loanId");
        if (loanId == null) {
            return ResponseEntity.badRequest().build();
        }
        DevolutionEntity devolution = devolutionService.createDevolution(loanId);
        return ResponseEntity.ok(devolution);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/del/all")
    public ResponseEntity<String> deleteAllDevolutions() {
        devolutionService.deleteAll();
        return ResponseEntity.noContent().build();
    }
}