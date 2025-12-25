package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.User;

import java.util.List;

public interface UserMapper {
    User findById(Long id);
    User findByUsername(String username);
    List<User> findAll();
    int insert(User user);
    int update(User user);
    int deleteById(Long id);
}

