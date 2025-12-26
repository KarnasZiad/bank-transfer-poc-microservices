package com.bank.poc.virement.web.dto;

import com.bank.poc.virement.domain.TransferType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull Long beneficiaryId,
        @NotBlank String sourceRib,
        @NotNull @DecimalMin(value = "0.01") BigDecimal montant,
        @NotBlank String description,
        @NotNull TransferType type
) {
}
