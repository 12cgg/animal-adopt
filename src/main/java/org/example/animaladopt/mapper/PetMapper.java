package org.example.animaladopt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.animaladopt.pojo.Pet;

import java.util.List;
import java.util.Map;

@Mapper
public interface PetMapper {
    List<Pet> findAll();
    List<Pet> findByFilters(Map<String, Object> filters);
    Pet findById(Long id);
    int insert(Pet pet);
    int update(Pet pet);
    int deleteById(Long id);
    List<Pet> findBySellerId(Long sellerId);
    int countBySellerId(Long sellerId);
}