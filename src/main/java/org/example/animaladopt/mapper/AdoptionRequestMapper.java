package org.example.animaladopt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.animaladopt.pojo.AdoptionRequest;

import java.util.List;

@Mapper
public interface AdoptionRequestMapper {
    AdoptionRequest findById(Long id);
    List<AdoptionRequest> findByUserId(Long userId);
    List<AdoptionRequest> findByUserIdAndStatus(Long userId, String status);
    int insert(AdoptionRequest request);
    int update(AdoptionRequest request);
    List<AdoptionRequest> findBySellerId(Long sellerId);
    int countBySellerIdAndStatus(Long sellerId, String status);
    List<AdoptionRequest> getRecentBySellerId(Long sellerId, int limit);
}