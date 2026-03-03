package com.project.client_microservice.controllers;

import com.project.client_microservice.entities.ClientEntity;
import com.project.client_microservice.services.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/clients")
public class ClientController {
    @Autowired
    ClientService clientService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/")
    public ResponseEntity<List<ClientEntity>> getAllClients() {
        List<ClientEntity> clients = clientService.getClients();
        return ResponseEntity.ok(clients);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ClientEntity> getClientById(@PathVariable("id") long id) {
        ClientEntity clientEntity = clientService.getClientById(id);
        return ResponseEntity.ok(clientEntity);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/isActive/{id}")
    public ResponseEntity<Boolean> isClientActive(@PathVariable("id") long id) throws Exception {
        boolean answer = clientService.isActive(id);
        return ResponseEntity.ok(answer);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/isAllowed/{id}/{toolId}")
    public ResponseEntity<Boolean> isClientAllowed(@PathVariable("id") long id, @PathVariable("toolId") long toolId) throws Exception {
        return ResponseEntity.ok(clientService.isAllowed(id, toolId));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/clientExist/{id}")
    public ResponseEntity<Boolean> clientExist(@PathVariable("id") long id) throws Exception {
        return ResponseEntity.ok(clientService.clientExists(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/")
    public ResponseEntity<ClientEntity> saveClient(@RequestBody ClientEntity clientEntity) throws Exception{
        ClientEntity clientEntitySaved = clientService.saveClient(clientEntity);
        return ResponseEntity.ok(clientEntitySaved);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ClientEntity> deleteClient(@PathVariable("id") long id) throws Exception {
        var clientEntity = clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PutMapping("/")
    public ResponseEntity<ClientEntity> updateClient(@RequestBody ClientEntity clientEntity) throws Exception {
        ClientEntity client = clientService.updateClient(clientEntity);
        return ResponseEntity.ok(client);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/del/all")
    public ResponseEntity<Boolean> deleteAllClients() throws Exception {
        clientService.deleteAll();
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/changeActiveState/{id}/{active}")
    public ResponseEntity<ClientEntity> changeActiveState(@PathVariable("id") long id, @PathVariable("active") boolean active) throws Exception {
        clientService.changeActiveState(id, active);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/isActiveQuery/{id}")
    public ResponseEntity<Boolean> isActiveQuery(@PathVariable("id") long id) throws Exception {
        return ResponseEntity.ok(clientService.isActiveQuery(id));
    }
}
