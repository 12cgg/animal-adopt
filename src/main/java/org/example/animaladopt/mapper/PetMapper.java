package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.Pet;

import java.util.List;
import java.util.Map;

public interface PetMapper {
    List<Pet> findByFilters(Map<String, Object> filters);
    Pet findById(Long id);
    int insert(Pet pet);
    int update(Pet pet);
    int deleteById(Long id);
}

