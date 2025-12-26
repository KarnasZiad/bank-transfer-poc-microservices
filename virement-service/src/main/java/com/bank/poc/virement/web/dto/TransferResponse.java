package com.bank.poc.virement.web.dto;

import com.bank.poc.virement.domain.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        Long id,
        Long beneficiaryId,
        String sourceRib,
        BigDecimal montant,
        String description,
        Instant dateVirement,
        TransferType type
) {
}
