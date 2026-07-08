package com.mapperofallmaps.agentinteractions.web;

import com.mapperofallmaps.agentinteractions.domain.InteractionType;
import com.mapperofallmaps.agentinteractions.service.InteractionService;
import com.mapperofallmaps.agentinteractions.web.dto.EmailInteractionRequest;
import com.mapperofallmaps.agentinteractions.web.dto.InPersonInteractionRequest;
import com.mapperofallmaps.agentinteractions.web.dto.InteractionResponse;
import com.mapperofallmaps.agentinteractions.web.dto.PhoneInteractionRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    @PostMapping("/api/agents/{agentId}/interactions/email")
    public ResponseEntity<InteractionResponse> logEmail(@PathVariable Long agentId,
                                                          @Valid @RequestBody EmailInteractionRequest request) {
        InteractionResponse response = InteractionResponse.from(interactionService.logEmail(agentId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/api/agents/{agentId}/interactions/phone")
    public ResponseEntity<InteractionResponse> logPhone(@PathVariable Long agentId,
                                                          @Valid @RequestBody PhoneInteractionRequest request) {
        InteractionResponse response = InteractionResponse.from(interactionService.logPhone(agentId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/api/agents/{agentId}/interactions/in-person")
    public ResponseEntity<InteractionResponse> logInPerson(@PathVariable Long agentId,
                                                             @Valid @RequestBody InPersonInteractionRequest request) {
        InteractionResponse response = InteractionResponse.from(interactionService.logInPerson(agentId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/agents/{agentId}/interactions")
    public List<InteractionResponse> getForAgent(@PathVariable Long agentId,
                                                  @RequestParam(required = false) InteractionType type) {
        return interactionService.getForAgent(agentId, type).stream().map(InteractionResponse::from).toList();
    }

    @GetMapping("/api/interactions/{id}")
    public InteractionResponse getById(@PathVariable Long id) {
        return InteractionResponse.from(interactionService.getById(id));
    }

    @DeleteMapping("/api/interactions/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        interactionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
