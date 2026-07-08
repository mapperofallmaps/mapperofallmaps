package com.mapperofallmaps.agentinteractions.web;

import com.mapperofallmaps.agentinteractions.service.AgentService;
import com.mapperofallmaps.agentinteractions.web.dto.AgentRequest;
import com.mapperofallmaps.agentinteractions.web.dto.AgentResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping
    public ResponseEntity<AgentResponse> create(@Valid @RequestBody AgentRequest request) {
        AgentResponse response = AgentResponse.from(agentService.create(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<AgentResponse> getAll() {
        return agentService.getAll().stream().map(AgentResponse::from).toList();
    }

    @GetMapping("/{id}")
    public AgentResponse getById(@PathVariable Long id) {
        return AgentResponse.from(agentService.getById(id));
    }

    @PutMapping("/{id}")
    public AgentResponse update(@PathVariable Long id, @Valid @RequestBody AgentRequest request) {
        return AgentResponse.from(agentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        agentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
