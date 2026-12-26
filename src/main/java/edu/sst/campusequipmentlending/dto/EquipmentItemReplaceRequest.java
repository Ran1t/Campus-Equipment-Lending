package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record EquipmentItemReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String assetName,
        @NotBlank @Size(min = 5, max = 1000) String description,
        @NotNull @Size(max = 10) Set<@NotBlank @Size(min = 1, max = 40) String> categories,
        @NotNull @Positive Long ownerId) {}
