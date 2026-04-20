package org.example.banking.dao.repository;

import org.example.banking.model.Pack;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PackRepository extends JpaRepository<Pack, Long> {

    // All active packs (for clients)
    List<Pack> findByActifTrueOrderByPrixMensuelAsc();

    // All packs regardless of status (for admin)
    List<Pack> findAllByOrderByCreatedAtDesc();
}