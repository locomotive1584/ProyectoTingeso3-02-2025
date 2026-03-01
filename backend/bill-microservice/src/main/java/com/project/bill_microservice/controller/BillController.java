package com.project.bill_microservice.controller;

import com.project.bill_microservice.services.BillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bills")
public class BillController {
    @Autowired
    BillService billService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PutMapping("/DC/{id}/{cost}")
    public void setDailyCost(@PathVariable("id") long id, @PathVariable("cost") int cost) throws Exception{
        billService.setDailyCost(id, cost);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PutMapping("/DF/{id}/{cost}")
    public void setDailyFine(@PathVariable("id") long id, @PathVariable("cost") int cost) throws Exception{
        billService.setDailyFine(id, cost);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PutMapping("/RC/{id}/{cost}")
    public void setRepositionCost(@PathVariable("id") long id, @PathVariable("cost") int cost) throws Exception{
        billService.setRepositionCost(id, cost);
    }
}
