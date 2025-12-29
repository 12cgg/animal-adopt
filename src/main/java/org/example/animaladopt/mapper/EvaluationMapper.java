package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.Evaluation;

import java.util.List;

public interface EvaluationMapper {
    List<Evaluation> findByPetId(Long petId);
    List<Evaluation> findBySellerId(Long sellerId);
    Double avgRatingBySellerId(Long sellerId);
    int incLike(Long id);
    int insert(Evaluation evaluation);
}
