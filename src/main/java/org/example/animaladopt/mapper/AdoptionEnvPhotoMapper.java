package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.AdoptionEnvPhoto;

import java.util.List;

public interface AdoptionEnvPhotoMapper {
    List<AdoptionEnvPhoto> findByRequestId(Long requestId);
    int insert(AdoptionEnvPhoto photo);
}

