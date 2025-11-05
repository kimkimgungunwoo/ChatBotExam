package com.example.chatbotexam.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class GeminiDto{

        public record GeminiRequest(
                @JsonProperty("contents") List<Content> contents

        ) {
            public GeminiRequest {
                Objects.requireNonNull(contents, "contents");
                contents = List.copyOf(contents);
            }
            public static GeminiRequest fromContents(List<Content> contents) {
                return new GeminiRequest(contents);
            }
        }



        @JsonIgnoreProperties(ignoreUnknown = true)
        public record GeminiResponse(
                @JsonProperty("candidates") List<Candidate> candidates
        ) {
            public GeminiResponse {
                candidates = candidates == null ? List.of() : List.copyOf(candidates);
            }


            public Optional<String> extractText() {
                if (candidates.isEmpty()) return Optional.empty();
                Content content = candidates.get(0).content();
                if (content == null) return Optional.empty();
                List<Part> parts = content.parts();
                if (parts == null || parts.isEmpty()) return Optional.empty();
                return Optional.ofNullable(parts.get(0).text());
            }


            public Optional<String> extractAllText() {
                if (candidates.isEmpty()) return Optional.empty();
                Content content = candidates.get(0).content();
                if (content == null || content.parts() == null || content.parts().isEmpty()) return Optional.empty();
                String joined = content.parts().stream()
                        .map(Part::text)
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining());
                return joined.isBlank() ? Optional.empty() : Optional.of(joined);
            }
        }


        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Content(
                @JsonProperty("role") String role,
                @JsonProperty("parts") List<Part> parts
        ) {
            public Content {
                Objects.requireNonNull(role, "role");
                Objects.requireNonNull(parts, "parts");
                if (role.isBlank()) throw new IllegalArgumentException("role must not be blank");
                parts = List.copyOf(parts);
            }

            public static Content user(String text)      { return new Content("user",      List.of(new Part(text))); }
            public static Content bot(String text) { return new Content("bot", List.of(new Part(text))); }
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Part(
                @JsonProperty("text") String text
        ) {
            public Part {
                Objects.requireNonNull(text, "text");
            }
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Candidate(
                @JsonProperty("content") Content content
        ) {}
}
