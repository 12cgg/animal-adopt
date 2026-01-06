package org.example.animaladopt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.animaladopt.pojo.VaccinationRecord;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface VaccinationRecordMapper {
    List<VaccinationRecord> findByPetId(Long petId);
    int insert(VaccinationRecord record);
    int deleteByPetId(Long petId);
}