package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record LendingDeskProfileReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 254) String contactEmail,
        @NotBlank @Size(min = 5, max = 1000) String equipmentSummary,
        @NotNull @Size(max = 10) Set<@NotBlank @Size(min = 1, max = 40) String> supportedCategories) {}
