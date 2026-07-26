package com.standupsync.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

public class StandupDtos {

    public static class SubmitUpdateRequest {
        public Long teamId;

        @NotBlank
        public String yesterday;

        @NotBlank
        public String today;

        public String blockers; // optional
    }

    public static class EditUpdateRequest {
        public String yesterday;
        public String today;
        public String blockers;
    }

    public static class UpdateResponse {
        public Long id;
        public Long userId;
        public String userName;
        public String yesterday;
        public String today;
        public String blockers;
        public boolean isBlocked;
        public LocalDateTime submittedAt;
        public LocalDateTime editedAt;

        public UpdateResponse(Long id, Long userId, String userName, String yesterday, String today,
                               String blockers, boolean isBlocked, LocalDateTime submittedAt, LocalDateTime editedAt) {
            this.id = id;
            this.userId = userId;
            this.userName = userName;
            this.yesterday = yesterday;
            this.today = today;
            this.blockers = blockers;
            this.isBlocked = isBlocked;
            this.submittedAt = submittedAt;
            this.editedAt = editedAt;
        }
    }

    public static class OverlapWarning {
        public List<String> memberNames;
        public String reason;

        public OverlapWarning(List<String> memberNames, String reason) {
            this.memberNames = memberNames;
            this.reason = reason;
        }
    }

    public static class TeamFeedResponse {
        public List<UpdateResponse> updates;
        public List<String> pendingMemberNames;
        public List<OverlapWarning> overlapWarnings;

        public TeamFeedResponse(List<UpdateResponse> updates, List<String> pendingMemberNames,
                                 List<OverlapWarning> overlapWarnings) {
            this.updates = updates;
            this.pendingMemberNames = pendingMemberNames;
            this.overlapWarnings = overlapWarnings;
        }
    }
}
