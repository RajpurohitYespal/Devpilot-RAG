
package com.devpilot.backend.controller;

import com.devpilot.backend.dto.ChatResponse;
import com.devpilot.backend.service.ChatService;
import com.devpilot.backend.service.RepositoryAccessService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final RepositoryAccessService repositoryAccessService;

    @PostMapping
    public ChatResponse chat(
            @RegisteredOAuth2AuthorizedClient("github")
            OAuth2AuthorizedClient authorizedClient,
            @Valid @RequestBody ChatRequest request
    ) {

        String accessToken = authorizedClient
                .getAccessToken()
                .getTokenValue();

        // Verify GitHub repository access
        repositoryAccessService.verifyAccess(
                accessToken,
                request.owner(),
                request.repo()
        );

        // Generate RAG-based answer
        return chatService.generateAnswer(
                request.question(),
                request.owner(),
                request.repo()
        );
    }

    public record ChatRequest(
            @NotBlank String question,
            @NotBlank String owner,
            @NotBlank String repo
    ) {}
}
