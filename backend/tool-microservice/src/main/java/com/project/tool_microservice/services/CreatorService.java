package com.project.tool_microservice.services;

import com.project.tool_microservice.entities.ToolEntity;
import com.project.tool_microservice.entities.UnitEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.project.tool_microservice.config.AppConfig;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.http.*;

import java.time.LocalDate;

@Service
public class CreatorService {

    @Autowired
    RestTemplate restTemplate = new RestTemplate();

    String kardexUrl = "http://KARDEX-MS/kardex/";

    @Autowired
    UnitService unitService;

    @Autowired
    ToolService toolService;

    public void saveToolWithUnits(ToolEntity tool) throws Exception{
        ToolEntity toolCreated = toolService.saveTool(tool);
        long toolId = toolCreated.getId();
        int toolStock = toolCreated.getStock();

        if (toolStock > 0) {
            UnitEntity unitCreated = unitService.saveNormalQuantity(toolId, toolStock);
        }

        String url = kardexUrl + "newKardex/" + toolId + "/" + toolStock;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken) {
            Jwt jwt = ((JwtAuthenticationToken) auth).getToken();
            String token = jwt.getTokenValue();

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            restTemplate.exchange(url, HttpMethod.POST, entity, Void.class);
        } else {
            // Si no hay token, igual puede que el endpoint sea público, pero en tu caso no
            restTemplate.postForObject(url, null, Void.class);
        }

    }
}
