package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.VaccinationRecord;

import java.util.List;

public interface VaccinationRecordMapper {
    List<VaccinationRecord> findByPetId(Long petId);
    int insert(VaccinationRecord record);
}

