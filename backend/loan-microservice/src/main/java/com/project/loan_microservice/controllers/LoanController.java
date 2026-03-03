package com.project.loan_microservice.controllers;

import com.project.loan_microservice.entities.LoanEntity;
import com.project.loan_microservice.services.LoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {
    @Autowired
    LoanService loanService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/")
    public ResponseEntity<List<LoanEntity>> getAllLoans() {
        return ResponseEntity.ok(loanService.getLoans());
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<LoanEntity> getLoanById(@PathVariable("id") int id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getByClientId/{id}")
    public ResponseEntity<List<LoanEntity>> getLoanByClientId(@PathVariable("id") int id) {
        return ResponseEntity.ok(loanService.getLoanByClientId(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getByUnitId/{id}")
    public ResponseEntity<List<LoanEntity>> getLoanByUnitId(@PathVariable("id") int id) {
        return ResponseEntity.ok(loanService.getLoanByUnitId(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/tool/{id}")
    public ResponseEntity<List<LoanEntity>> getLoanByToolId(@PathVariable("id") int id) {
        return ResponseEntity.ok(loanService.getLoanByToolId(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/Between/{date1}/{date2}")
    public ResponseEntity<List<LoanEntity>> getLoanByDate(@PathVariable("date1") LocalDate date1, @PathVariable("date2") LocalDate date2) {
        return ResponseEntity.ok(loanService.getLoanByInitialDateBetween(date1, date2));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/Before/{date}")
    public ResponseEntity<List<LoanEntity>> getBeforeLoanByDate(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(loanService.getLoanByInitialDateBefore(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/After/{date}")
    public ResponseEntity<List<LoanEntity>> getAfterLoanByDate(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(loanService.getLoanByInitialDateAfter(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/")
    public ResponseEntity<?> createLoan(@RequestBody LoanEntity loan) throws Exception {
        try {
            LoanEntity loanSaved = loanService.addLoan(loan);
            return ResponseEntity.ok(loanSaved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/del/all")
    public ResponseEntity<LoanEntity> deleteAllLoans() {
        loanService.deleteAll();
        return ResponseEntity.ok(new LoanEntity());
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/active")
    public ResponseEntity<List<LoanEntity>> getActiveLoans() {
        return ResponseEntity.ok(loanService.getActiveLoans());
    }
}
