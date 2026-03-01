package com.project.tool_microservice.controllers;

import com.project.tool_microservice.entities.ToolEntity;
import com.project.tool_microservice.services.CreatorService;
import com.project.tool_microservice.services.ToolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tools")
public class ToolController {
    @Autowired
    ToolService toolService;

    @Autowired
    CreatorService creatorService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/")
    public ResponseEntity<List<ToolEntity>> getAllTools() {
        List<ToolEntity> tools = toolService.getTools();
        return ResponseEntity.ok(tools);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ToolEntity> getToolById(@PathVariable("id") long id) {
        ToolEntity toolEntity = toolService.getToolById(id);
        return ResponseEntity.ok(toolEntity);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/toolExist/{id}")
    public ResponseEntity<Boolean> toolExist(@PathVariable("id") long id) {
        return ResponseEntity.ok(toolService.toolExist(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/hasStock/{id}")
    public ResponseEntity<Boolean> hasStock(@PathVariable("id") long id) throws Exception {
        return ResponseEntity.ok(toolService.toolHasStock(id));
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/")
    public ResponseEntity<ToolEntity> addTool(@RequestBody ToolEntity toolEntity) throws Exception {
        creatorService.saveToolWithUnits(toolEntity);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTool(@PathVariable("id") long id) throws Exception {
        var toolEntity = toolService.deleteTool(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PutMapping("/")
    public ResponseEntity<ToolEntity> updateTool(@RequestBody ToolEntity toolEntity) throws Exception {
        ToolEntity tool = toolService.updateTool(toolEntity);
        return ResponseEntity.ok(tool);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/del/all")
    public ResponseEntity<String> deleteAllTools() throws Exception {
        toolService.deleteAll();
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PutMapping("/{id}/updateStock/{stock}")
    public ResponseEntity<ToolEntity> updateStock(@PathVariable("id") long id, @PathVariable("stock") int stock) throws Exception {
        ToolEntity tool = toolService.updateToolStock(id, stock);
        return ResponseEntity.ok(tool);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PutMapping("/{id}/addOneStock")
    public ResponseEntity<ToolEntity> addOneStock(@PathVariable("id") long id) throws Exception {
        ToolEntity tool = toolService.plusOneStock(id);
        return ResponseEntity.ok(tool);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PutMapping("/{id}/minusOneStock")
    public ResponseEntity<ToolEntity> minusOneStock(@PathVariable("id") long id) throws Exception {
        ToolEntity tool = toolService.minusOneStock(id);
        return ResponseEntity.ok(tool);
    }
}
