package com.bank.poc.virement.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "beneficiary-service", path = "/api/beneficiaires")
public interface BeneficiaryClient {

    @GetMapping("/{id}")
    Object getById(@PathVariable("id") Long id);
}
