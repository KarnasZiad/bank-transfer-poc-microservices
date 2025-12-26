package com.bank.poc.virement.repo;

import com.bank.poc.virement.domain.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
}
