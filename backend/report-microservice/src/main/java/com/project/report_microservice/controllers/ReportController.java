package com.project.report_microservice.controllers;

import com.project.report_microservice.entities.PopularityDto;
import com.project.report_microservice.entities.ValidityDto;
import com.project.report_microservice.models.Client;
import com.project.report_microservice.services.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reports")
public class ReportController {
    @Autowired
    ReportService reportService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getValidity")
    public ResponseEntity<List<ValidityDto>> getValidity() {
        return ResponseEntity.ok(reportService.getValidityOfLoans());
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getValidity/Between/{date1}/{date2}")
    public ResponseEntity<List<ValidityDto>> getValidityBetween(@PathVariable("date1") LocalDate date1,@PathVariable("date2") LocalDate date2) {
        return ResponseEntity.ok(reportService.getValidityOfLoans(date1,date2));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getValidity/Before/{date}")
    public ResponseEntity<List<ValidityDto>> getValidityBefore(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(reportService.getValidityOfLoansBefore(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getValidity/After/{date}")
    public ResponseEntity<List<ValidityDto>> getValidityAfter(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(reportService.getValidityOfLoansAfter(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getClientsWithDelays")
    public ResponseEntity<List<Client>> getClientsWithDelays() {
        return ResponseEntity.ok(reportService.getClientsWithDelays());
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getPopularTools")
    public ResponseEntity<List<PopularityDto>> getPopularTools() {
        return ResponseEntity.ok(reportService.toolRanking());
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getPopularTools/Between/{date1}/{date2}")
    public ResponseEntity<List<PopularityDto>> getPopularToolsBetween(@PathVariable("date1") LocalDate date1,@PathVariable("date2") LocalDate date2) {
        return ResponseEntity.ok(reportService.toolRanking(date1,date2));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getPopularTools/Before/{date}")
    public ResponseEntity<List<PopularityDto>> getPopularToolsBefore(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(reportService.toolRankingBefore(date));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getPopularTools/After/{date}")
    public ResponseEntity<List<PopularityDto>> getPopularToolsAfter(@PathVariable("date") LocalDate date) {
        return ResponseEntity.ok(reportService.toolRankingAfter(date));
    }
}
