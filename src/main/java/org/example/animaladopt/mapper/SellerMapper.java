package org.example.animaladopt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.animaladopt.pojo.Seller;

import java.util.List;

@Mapper
public interface SellerMapper {
    List<Seller> findAll();
    List<Seller> findByNameLike(String name);
    Seller findById(Long id);
    Seller findByLoginName(String loginName);
    int insert(Seller seller);
    int update(Seller seller);
    int deleteById(Long id);
}