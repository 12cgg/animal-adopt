package org.example.animaladopt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.animaladopt.pojo.PetType;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface PetTypeMapper {
    List<PetType> findAll();
}