package org.example.animaladopt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.animaladopt.pojo.AdoptionRecord;
import java.util.List;

@Mapper
public interface AdoptionRecordMapper {
    List<AdoptionRecord> findByUserId(Long userId);
    int insert(AdoptionRecord record);
    int update(AdoptionRecord record);
    int deleteById(Long id);
}