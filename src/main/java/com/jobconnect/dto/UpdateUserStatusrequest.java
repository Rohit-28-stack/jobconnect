package com.jobconnect.dto;


import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserStatusrequest {
    @NotNull(message = "Enabled status is required")
    private Boolean enabled;
}
