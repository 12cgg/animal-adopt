package org.example.animaladopt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.animaladopt.pojo.AdoptionEnvPhoto;

import java.util.List;

@Mapper
public interface AdoptionEnvPhotoMapper {
    List<AdoptionEnvPhoto> findByRequestId(Long requestId);
    int insert(AdoptionEnvPhoto photo);
}

