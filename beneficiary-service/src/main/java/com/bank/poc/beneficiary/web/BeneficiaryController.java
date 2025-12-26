package com.bank.poc.beneficiary.web;

import com.bank.poc.beneficiary.domain.Beneficiary;
import com.bank.poc.beneficiary.repo.BeneficiaryRepository;
import com.bank.poc.beneficiary.web.dto.BeneficiaryRequest;
import com.bank.poc.beneficiary.web.dto.BeneficiaryResponse;
import com.bank.poc.beneficiary.web.error.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaires")
public class BeneficiaryController {

    private final BeneficiaryRepository repository;

    public BeneficiaryController(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<BeneficiaryResponse> list() {
        return repository.findAll().stream().map(BeneficiaryController::toResponse).toList();
    }

    @GetMapping("/{id}")
    public BeneficiaryResponse get(@PathVariable("id") Long id) {
        Beneficiary entity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Beneficiaire introuvable: id=" + id));
        return toResponse(entity);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BeneficiaryResponse create(@Valid @RequestBody BeneficiaryRequest request) {
        Beneficiary entity = new Beneficiary();
        entity.setNom(request.nom());
        entity.setPrenom(request.prenom());
        entity.setRib(request.rib());
        entity.setType(request.type());
        return toResponse(repository.save(entity));
    }

    @PutMapping("/{id}")
    public BeneficiaryResponse update(@PathVariable("id") Long id, @Valid @RequestBody BeneficiaryRequest request) {
        Beneficiary entity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Beneficiaire introuvable: id=" + id));
        entity.setNom(request.nom());
        entity.setPrenom(request.prenom());
        entity.setRib(request.rib());
        entity.setType(request.type());
        return toResponse(repository.save(entity));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Beneficiaire introuvable: id=" + id);
        }
        repository.deleteById(id);
    }

    private static BeneficiaryResponse toResponse(Beneficiary entity) {
        return new BeneficiaryResponse(entity.getId(), entity.getNom(), entity.getPrenom(), entity.getRib(), entity.getType());
    }
}
