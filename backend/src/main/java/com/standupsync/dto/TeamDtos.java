package com.standupsync.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalTime;
import java.util.List;

public class TeamDtos {

    public static class CreateTeamRequest {
        @NotBlank
        public String name;
        public String timezone = "IST";
    }

    public static class UpdateConfigRequest {
        public LocalTime cutoffTime;
        public String timezone;
        public List<String> standupDays; // e.g. ["MON","TUE","WED","THU","FRI"]
    }

    public static class TeamResponse {
        public Long id;
        public String name;
        public String timezone;
        public String cutoffTime;
        public List<String> standupDays;

        public TeamResponse(Long id, String name, String timezone, String cutoffTime, List<String> standupDays) {
            this.id = id;
            this.name = name;
            this.timezone = timezone;
            this.cutoffTime = cutoffTime;
            this.standupDays = standupDays;
        }
    }

    public static class MemberResponse {
        public Long userId;
        public String name;
        public String email;
        public String role;

        public MemberResponse(Long userId, String name, String email, String role) {
            this.userId = userId;
            this.name = name;
            this.email = email;
            this.role = role;
        }
    }
}
