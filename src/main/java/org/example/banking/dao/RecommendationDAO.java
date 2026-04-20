package org.example.banking.dao;

import org.example.banking.model.Recommendation;
import java.util.List;

public interface RecommendationDAO {
    List<Recommendation> saveAll(List<Recommendation> list);
    List<Recommendation> findByUserIdOrderByDateCreationDesc(Long userId);
    void                 deleteByUserId(Long userId);
}