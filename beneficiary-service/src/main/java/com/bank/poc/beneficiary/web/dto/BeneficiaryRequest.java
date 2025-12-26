package com.bank.poc.beneficiary.web.dto;

import com.bank.poc.beneficiary.domain.BeneficiaryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BeneficiaryRequest(
        @NotBlank String nom,
        @NotBlank String prenom,
        @NotBlank String rib,
        @NotNull BeneficiaryType type
) {
}
