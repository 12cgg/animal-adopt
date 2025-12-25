package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.AdoptionRequest;

import java.util.List;

public interface AdoptionRequestMapper {
    AdoptionRequest findById(Long id);
    List<AdoptionRequest> findByUserId(Long userId);
    int insert(AdoptionRequest request);
    int update(AdoptionRequest request);
}

