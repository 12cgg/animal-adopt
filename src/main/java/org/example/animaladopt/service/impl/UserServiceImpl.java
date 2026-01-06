package org.example.animaladopt.service.impl;

import org.example.animaladopt.mapper.UserMapper;
import org.example.animaladopt.pojo.User;
import org.example.animaladopt.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<User> getAllUsers() {
        return userMapper.findAll();
    }

    @Override
    public User getUserById(Long id) {
        User user = userMapper.findById(id);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return user;
    }

    @Override
    public User getUserByUsername(String username) {
        User user = userMapper.findByUsername(username);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return user;
    }

    @Override
    public User createUser(User user) {
        userMapper.insert(user);
        user.setPassword(null); // 不返回密码
        return user;
    }

    @Override
    public User updateUser(User user) {
        userMapper.update(user);
        user.setPassword(null); // 不返回密码
        return user;
    }

    @Override
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }
}