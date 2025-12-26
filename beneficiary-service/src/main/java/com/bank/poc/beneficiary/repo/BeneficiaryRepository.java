package com.bank.poc.beneficiary.repo;

import com.bank.poc.beneficiary.domain.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
}
