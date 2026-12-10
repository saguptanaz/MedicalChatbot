package com.medicalchatbot.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.ThinkingConfig;
import org.springframework.stereotype.Service;

@Service
public class OpenAIService {

    private final Client client;

    public OpenAIService() {

        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY environment variable is not set."
            );
        }

        this.client = Client.builder()
                .apiKey(apiKey)
                .build();
    }

    public String getResponse(String message) {

        String prompt =
                "You are an AI medical information assistant. " +
                        "Provide general educational health information only. " +
                        "Do not give a definite diagnosis. " +
                        "Keep your answer clear, helpful and concise. " +
                        "If the user describes serious or emergency symptoms, " +
                        "advise them to seek urgent medical care. " +
                        "Always recommend consulting a qualified doctor when appropriate. " +
                        "Do not prescribe medicines or give exact medication doses.\n\n" +
                        "User question: " + message;


        GenerateContentConfig config =
                GenerateContentConfig.builder()

                        .thinkingConfig(
                                ThinkingConfig.builder()
                                        .thinkingLevel("minimal")
                                        .build()
                        )

                        .maxOutputTokens(500)

                        .temperature(0.3F)

                        .build();


        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-3.6-flash",
                        prompt,
                        config
                );


        String result = response.text();

        if (result == null || result.isBlank()) {
            return "Sorry, I could not generate a response. Please try again.";
        }

        return result;
    }
}