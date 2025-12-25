package org.example.animaladopt.service.impl;

import org.example.animaladopt.mapper.PetImageMapper;
import org.example.animaladopt.mapper.PetMapper;
import org.example.animaladopt.mapper.VaccinationRecordMapper;
import org.example.animaladopt.pojo.Pet;
import org.example.animaladopt.pojo.PetDetails;
import org.example.animaladopt.pojo.PetImage;
import org.example.animaladopt.pojo.VaccinationRecord;
import org.example.animaladopt.service.PetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PetServiceImpl implements PetService {

    @Autowired
    private PetMapper petMapper;

    @Autowired
    private PetImageMapper petImageMapper;

    @Autowired
    private VaccinationRecordMapper vaccinationRecordMapper;

    @Override
    public List<Pet> findByFilters(Map<String, Object> filters) {
        return petMapper.findByFilters(filters);
    }

    @Override
    public PetDetails getPetDetails(Long id) {
        Pet pet = petMapper.findById(id);
        if (pet == null) return null;
        List<PetImage> images = petImageMapper.findByPetId(id);
        List<VaccinationRecord> vaccs = vaccinationRecordMapper.findByPetId(id);
        PetDetails details = new PetDetails();
        details.setPet(pet);
        details.setImages(images);
        details.setVaccinationRecords(vaccs);
        return details;
    }
}

