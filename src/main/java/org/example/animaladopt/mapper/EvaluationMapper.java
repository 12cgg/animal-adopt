package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.Evaluation;

import java.util.List;

public interface EvaluationMapper {
    List<Evaluation> findByPetId(Long petId);
    int insert(Evaluation evaluation);
}

