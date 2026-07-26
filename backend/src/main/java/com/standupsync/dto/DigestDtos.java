package com.standupsync.dto;

import java.time.LocalDateTime;

public class DigestDtos {

    public static class DigestResponse {
        public Long id;
        public String digestDate;
        public String summaryText;
        public LocalDateTime generatedAt;

        public DigestResponse(Long id, String digestDate, String summaryText, LocalDateTime generatedAt) {
            this.id = id;
            this.digestDate = digestDate;
            this.summaryText = summaryText;
            this.generatedAt = generatedAt;
        }
    }
}
