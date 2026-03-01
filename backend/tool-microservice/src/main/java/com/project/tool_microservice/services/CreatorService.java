package com.project.tool_microservice.services;

import com.project.tool_microservice.entities.ToolEntity;
import com.project.tool_microservice.entities.UnitEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CreatorService {
    @Autowired
    UnitService unitService;

    @Autowired
    ToolService toolService;

    public void saveToolWithUnits(ToolEntity tool) throws Exception{
        ToolEntity toolCreated = toolService.saveTool(tool);
        UnitEntity unitCreated = unitService.saveNormalQuantity(tool.getId(), tool.getStock());
    }
}
