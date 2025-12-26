package com.bank.poc.beneficiary.web.dto;

import com.bank.poc.beneficiary.domain.BeneficiaryType;

public record BeneficiaryResponse(
        Long id,
        String nom,
        String prenom,
        String rib,
        BeneficiaryType type
) {
}
