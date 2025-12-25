package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.PetImage;

import java.util.List;

public interface PetImageMapper {
    List<PetImage> findByPetId(Long petId);
    int insert(PetImage image);
}

