package org.example.animaladopt.service.impl;

import org.example.animaladopt.mapper.SellerMapper;
import org.example.animaladopt.pojo.Seller;
import org.example.animaladopt.service.SellerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SellerServiceImpl implements SellerService {

    @Autowired
    private SellerMapper sellerMapper;

    @Override
    public List<Seller> getAllSellers() {
        return sellerMapper.findAll();
    }

    @Override
    public Seller getSellerById(Long id) {
        Seller seller = sellerMapper.findById(id);
        if (seller != null) {
            seller.setPassword(null); // 不返回密码
        }
        return seller;
    }

    @Override
    public Seller getSellerByLoginName(String loginName) {
        Seller seller = sellerMapper.findByLoginName(loginName);
        if (seller != null) {
            seller.setPassword(null); // 不返回密码
        }
        return seller;
    }

    @Override
    public Seller createSeller(Seller seller) {
        sellerMapper.insert(seller);
        seller.setPassword(null); // 不返回密码
        return seller;
    }

    @Override
    public Seller updateSeller(Seller seller) {
        sellerMapper.update(seller);
        seller.setPassword(null); // 不返回密码
        return seller;
    }

    @Override
    public void deleteSeller(Long id) {
        sellerMapper.deleteById(id);
    }
}