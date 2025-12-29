package org.example.animaladopt.service.impl;

import org.example.animaladopt.mapper.PetTypeMapper;
import org.example.animaladopt.pojo.PetType;
import org.example.animaladopt.service.PetTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PetTypeServiceImpl implements PetTypeService {

    @Autowired
    private PetTypeMapper petTypeMapper;

    @Override
    public List<PetType> getAllPetTypes() {
        return petTypeMapper.findAll();
    }
}