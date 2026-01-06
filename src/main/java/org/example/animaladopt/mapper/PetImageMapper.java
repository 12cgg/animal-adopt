package org.example.animaladopt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.animaladopt.pojo.PetImage;

import java.util.List;

@Mapper
public interface PetImageMapper {
    List<PetImage> findByPetId(Long petId);
    int insert(PetImage image);
    int deleteByPetId(Long petId);
}

