package org.example.animaladopt.service;

import org.example.animaladopt.pojo.Seller;
import java.util.List;

public interface SellerService {
    List<Seller> getAllSellers();
    Seller getSellerById(Long id);
    Seller getSellerByLoginName(String loginName);
    Seller createSeller(Seller seller);
    Seller updateSeller(Seller seller);
    void deleteSeller(Long id);
}