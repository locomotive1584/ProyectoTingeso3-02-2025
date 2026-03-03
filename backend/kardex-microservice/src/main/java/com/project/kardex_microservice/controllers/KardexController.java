package com.project.kardex_microservice.controllers;

import com.project.kardex_microservice.entities.KardexEntity;
import com.project.kardex_microservice.services.KardexService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/kardex")
public class KardexController {
    @Autowired
    KardexService kardexService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/")
    public ResponseEntity<List<KardexEntity>> getKardex() {
        return ResponseEntity.ok(kardexService.getAllKardex());
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<KardexEntity> getKardexById(@PathVariable("id") long id) {
        return ResponseEntity.ok(kardexService.getKardexById(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("toolId/{id}")
    public ResponseEntity<List<KardexEntity>> getKardexByToolId(@PathVariable("id") long id) {
        return ResponseEntity.ok(kardexService.getKardexByToolId(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("byDate/{date}")
    public ResponseEntity<List<KardexEntity>> getKardexByDate(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(kardexService.getKardexByDate(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/byDatesBetween/{date1}/{date2}")
    public ResponseEntity<List<KardexEntity>> getKardexByDateBetween(@PathVariable("date1") LocalDate date1, @PathVariable("date2") LocalDate date2) {
        return ResponseEntity.ok(kardexService.getKardexByDatesBetween(date1, date2));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/byDatesBefore/{date}")
    public ResponseEntity<List<KardexEntity>> getKardexByDatesBefore(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(kardexService.getKardexByDatesBefore(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/byDatesAfter/{date}")
    public ResponseEntity<List<KardexEntity>> getKardexByDatesAfter(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(kardexService.getKardexByDatesAfter(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/toolId/{id}/byDate/{date}")
    public ResponseEntity<List<KardexEntity>> getKardexByToolIdAndDate(@PathVariable("id") long id, @PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(kardexService.getKardexByToolIdAndDate(id, date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/toolId/{id}/byDatesBetween/{date1}/{date2}")
    public ResponseEntity<List<KardexEntity>> getKardexByToolIdAndDateBetween(@PathVariable("id") long id, @PathVariable("date1") LocalDate date1, @PathVariable("date2") LocalDate date2) {
        return ResponseEntity.ok(kardexService.getKardexByToolIdAndDatesBetween(id, date1, date2));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/toolId/{id}/byDatesBefore/{date}")
    public ResponseEntity<List<KardexEntity>> getKardexByToolIdAndDatesBefore(@PathVariable("id") long id, @PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(kardexService.getKardexByToolIdAndDatesBefore(id, date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/toolId/{id}/byDatesAfter/{date}")
    public ResponseEntity<List<KardexEntity>> getKardexByToolIdAndDatesAfter(@PathVariable("id") long id, @PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(kardexService.getKardexByToolIdAndDatesAfter(id, date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/")
    public ResponseEntity<KardexEntity> addKardex(@RequestBody KardexEntity kardex) {
        return ResponseEntity.ok(kardexService.saveKardex(kardex));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PutMapping("/")
    public ResponseEntity<KardexEntity> updateKardex(@RequestBody KardexEntity kardex) {
        return ResponseEntity.ok(kardexService.updateKardex(kardex));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<KardexEntity> deleteKardex(@PathVariable("id") long id) {
        kardexService.deleteKardex(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/del/all")
    public ResponseEntity<List<KardexEntity>> deleteAllKardex() {
        kardexService.deleteAll();
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/newKardex/{toolId}/{stock}")
    public ResponseEntity<KardexEntity> newKardex(@PathVariable("toolId") long toolId, @PathVariable("stock") int stock) {
        kardexService.createNewKardex(toolId, stock);
        return ResponseEntity.noContent().build();
    }


    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/oneLoan/{toolId}/{date}")
    public ResponseEntity<KardexEntity> oneLoan(@PathVariable("toolId") long toolId, @PathVariable("date") LocalDate date) {
        KardexEntity kardex = kardexService.oneLoan(toolId, date);
        return ResponseEntity.ok(kardex);
    }
}
