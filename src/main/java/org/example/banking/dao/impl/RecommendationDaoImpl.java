package org.example.banking.dao.impl;

import lombok.RequiredArgsConstructor;
import org.example.banking.dao.RecommendationDAO;
import org.example.banking.model.Recommendation;
import org.example.banking.dao.repository.RecommendationRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RecommendationDaoImpl implements RecommendationDAO {

    private final RecommendationRepository recommendationRepository;

    @Override
    public List<Recommendation> saveAll(List<Recommendation> list) {
        return recommendationRepository.saveAll(list);
    }

    @Override
    public List<Recommendation> findByUserIdOrderByDateCreationDesc(
            Long userId) {
        return recommendationRepository
                .findByUserIdOrderByDateCreationDesc(userId);
    }

    @Override
    public void deleteByUserId(Long userId) {
        recommendationRepository.deleteByUserId(userId);
    }
}