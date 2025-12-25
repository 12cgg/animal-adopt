package org.example.animaladopt.service;

import org.example.animaladopt.pojo.Pet;
import org.example.animaladopt.pojo.PetDetails;

import java.util.List;
import java.util.Map;

public interface PetService {
    List<Pet> findByFilters(Map<String, Object> filters);
    PetDetails getPetDetails(Long id);
}

