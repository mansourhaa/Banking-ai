package org.example.banking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.banking.dao.repository.PackRepository;
import org.example.banking.dto.request.PackRequest;
import org.example.banking.dto.response.ApiResponse;
import org.example.banking.dto.response.PackResponse;
import org.example.banking.model.Pack;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class PackController {

    private final PackRepository packRepository;

    // ── PUBLIC: active packs for clients ──────────────────────
    @GetMapping("/api/packs")
    public ResponseEntity<ApiResponse<List<PackResponse>>> getActivePacks() {
        List<PackResponse> list = packRepository
                .findByActifTrueOrderByPrixMensuelAsc()
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    // ── ADMIN: all packs ──────────────────────────────────────
    @GetMapping("/api/admin/packs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PackResponse>>> getAllPacks() {
        List<PackResponse> list = packRepository
                .findAllByOrderByCreatedAtDesc()
                .stream().map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    // ── ADMIN: create pack ────────────────────────────────────
    @PostMapping("/api/admin/packs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PackResponse>> createPack(
            @Valid @RequestBody PackRequest req) {

        Pack pack = Pack.builder()
                .nom(req.getNom())
                .description(req.getDescription())
                .prixMensuel(req.getPrixMensuel())
                .typeCarte(req.getTypeCarte())
                .virementsGratuitsParMois(req.getVirementsGratuitsParMois())
                .plafondVirementJour(req.getPlafondVirementJour())
                .tauxPreferentielPret(req.getTauxPreferentielPret())
                .tauxEpargneBoost(req.getTauxEpargneBoost())
                .decouvertAutorise(req.getDecouvertAutorise())
                .servicesInclus(req.getServicesInclus())
                .actif(req.getActif() != null ? req.getActif() : true)
                .couleurBadge(req.getCouleurBadge())
                .build();

        Pack saved = packRepository.save(pack);
        return ResponseEntity.ok(ApiResponse.success(toResponse(saved), "Pack créé avec succès"));
    }

    // ── ADMIN: update pack ────────────────────────────────────
    @PutMapping("/api/admin/packs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PackResponse>> updatePack(
            @PathVariable Long id,
            @Valid @RequestBody PackRequest req) {

        Pack pack = packRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pack introuvable"));

        if (req.getNom()                    != null) pack.setNom(req.getNom());
        if (req.getDescription()            != null) pack.setDescription(req.getDescription());
        if (req.getPrixMensuel()            != null) pack.setPrixMensuel(req.getPrixMensuel());
        if (req.getTypeCarte()              != null) pack.setTypeCarte(req.getTypeCarte());
        if (req.getVirementsGratuitsParMois() != null) pack.setVirementsGratuitsParMois(req.getVirementsGratuitsParMois());
        if (req.getPlafondVirementJour()    != null) pack.setPlafondVirementJour(req.getPlafondVirementJour());
        if (req.getTauxPreferentielPret()   != null) pack.setTauxPreferentielPret(req.getTauxPreferentielPret());
        if (req.getTauxEpargneBoost()       != null) pack.setTauxEpargneBoost(req.getTauxEpargneBoost());
        if (req.getDecouvertAutorise()      != null) pack.setDecouvertAutorise(req.getDecouvertAutorise());
        if (req.getServicesInclus()         != null) pack.setServicesInclus(req.getServicesInclus());
        if (req.getActif()                  != null) pack.setActif(req.getActif());
        if (req.getCouleurBadge()           != null) pack.setCouleurBadge(req.getCouleurBadge());

        Pack saved = packRepository.save(pack);
        return ResponseEntity.ok(ApiResponse.success(toResponse(saved), "Pack mis à jour"));
    }

    // ── ADMIN: delete pack ────────────────────────────────────
    @DeleteMapping("/api/admin/packs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deletePack(@PathVariable Long id) {
        if (!packRepository.existsById(id))
            throw new RuntimeException("Pack introuvable");
        packRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Pack supprimé"));
    }

    // ── Mapper ───────────────────────────────────────────────
    private PackResponse toResponse(Pack p) {
        return PackResponse.builder()
                .id(p.getId())
                .nom(p.getNom())
                .description(p.getDescription())
                .prixMensuel(p.getPrixMensuel())
                .typeCarte(p.getTypeCarte())
                .virementsGratuitsParMois(p.getVirementsGratuitsParMois())
                .plafondVirementJour(p.getPlafondVirementJour())
                .tauxPreferentielPret(p.getTauxPreferentielPret())
                .tauxEpargneBoost(p.getTauxEpargneBoost())
                .decouvertAutorise(p.getDecouvertAutorise())
                .servicesInclus(p.getServicesInclus())
                .actif(p.getActif())
                .couleurBadge(p.getCouleurBadge())
                .createdAt(p.getCreatedAt())
                .build();
    }
}