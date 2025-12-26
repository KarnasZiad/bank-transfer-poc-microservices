package com.bank.poc.virement.web;

import com.bank.poc.virement.clients.BeneficiaryClient;
import com.bank.poc.virement.domain.Transfer;
import com.bank.poc.virement.repo.TransferRepository;
import com.bank.poc.virement.web.dto.TransferRequest;
import com.bank.poc.virement.web.dto.TransferResponse;
import com.bank.poc.virement.web.error.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/virements")
public class TransferController {

    private final TransferRepository repository;
    private final BeneficiaryClient beneficiaryClient;

    public TransferController(TransferRepository repository, BeneficiaryClient beneficiaryClient) {
        this.repository = repository;
        this.beneficiaryClient = beneficiaryClient;
    }

    @GetMapping
    public List<TransferResponse> list() {
        return repository.findAll().stream().map(TransferController::toResponse).toList();
    }

    @GetMapping("/{id}")
    public TransferResponse get(@PathVariable("id") Long id) {
        Transfer entity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Virement introuvable: id=" + id));
        return toResponse(entity);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse create(@Valid @RequestBody TransferRequest request) {
        // Validation métier simple: vérifier que le bénéficiaire existe
        beneficiaryClient.getById(request.beneficiaryId());

        Transfer entity = new Transfer();
        entity.setBeneficiaryId(request.beneficiaryId());
        entity.setSourceRib(request.sourceRib());
        entity.setMontant(request.montant());
        entity.setDescription(request.description());
        entity.setType(request.type());
        entity.setDateVirement(Instant.now());

        return toResponse(repository.save(entity));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Virement introuvable: id=" + id);
        }
        repository.deleteById(id);
    }

    private static TransferResponse toResponse(Transfer entity) {
        return new TransferResponse(
                entity.getId(),
                entity.getBeneficiaryId(),
                entity.getSourceRib(),
                entity.getMontant(),
                entity.getDescription(),
                entity.getDateVirement(),
                entity.getType()
        );
    }
}
