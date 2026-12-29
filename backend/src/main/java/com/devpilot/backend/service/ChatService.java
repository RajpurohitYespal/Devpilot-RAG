
package com.devpilot.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;
    private final VectorStoreService vectorStoreService;

    public ChatService(
            ChatClient.Builder chatClientBuilder,
            VectorStoreService vectorStoreService
    ) {
        this.chatClient = chatClientBuilder.build();
        this.vectorStoreService = vectorStoreService;
    }

    public String generateAnswer(String question) {

        // 1. Retrieve relevant code chunks
        List<Document> documents =
                vectorStoreService.searchSimilarChunks(question);
        if (documents.isEmpty()) {
            return "I couldn't find relevant information in the indexed repository to answer this question.";
        }
        // 2. Build repository context
        String context = java.util.stream.IntStream.range(0, documents.size())
                .mapToObj(i -> {
                    Document document = documents.get(i);

                    String filePath = document.getMetadata().get("filePath").toString();
                    String startLine = document.getMetadata().get("startLine").toString();
                    String endLine = document.getMetadata().get("endLine").toString();

                    return """
                    Source: [%d]
                    File: %s
                    Lines: %s-%s
                    Code:
                    %s
                    """.formatted(
                            i + 1,
                            filePath,
                            startLine,
                            endLine,
                            document.getText()
                    );
                })
                .collect(Collectors.joining("\n"));

        // 3. Send context and question to Gemini
        String answer = chatClient.prompt()
                .system("""
                You are DevPilot, an AI codebase assistant.

                Answer questions using only the supplied repository context.

                Rules:
                - Do not invent code or repository information.
                - Cite sources using numbered references, such as [1], [2].
                - Only use source numbers provided in the context.
                - If the context is insufficient, clearly say so.
                - Explain technical concepts clearly and accurately.
                """)
                .user("""
                Repository context:

                %s

                User question:
                %s
                """.formatted(context, question))
                .call()
                .content();

// 4. Identify valid source numbers
        Set<Integer> validSources = IntStream.rangeClosed(1, documents.size())
                .boxed()
                .collect(Collectors.toSet());

// 5. Validate citations
        Pattern pattern = Pattern.compile("\\[(\\d+)]");
        Matcher matcher = pattern.matcher(answer);

        StringBuilder validatedAnswer = new StringBuilder();

        while (matcher.find()) {

            int sourceNumber = Integer.parseInt(matcher.group(1));

            if (validSources.contains(sourceNumber)) {
                matcher.appendReplacement(
                        validatedAnswer,
                        Matcher.quoteReplacement(matcher.group())
                );
            } else {
                matcher.appendReplacement(validatedAnswer, "");
            }
        }

        matcher.appendTail(validatedAnswer);

        return validatedAnswer.toString();
    }
}
