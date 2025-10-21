package com.example.userservice.service;

import com.example.userservice.dto.CustomerOrder;
import com.example.userservice.entity.UserDb;

public interface UserService {
    String getUserInfo(String userId);

    String AddUser(UserDb userDb);

    UserDb getUserById(String userId);

    UserDb updateUser(String userId, UserDb userDb);

    void deleteUser(String userId);

    Iterable<UserDb> getAllUsers();

    boolean validateUser(String userId, String password);

    UserDb getUserByEmail(String email);

    String updateUserBalance(String email, Double newBalance);

    String getUserBalance(String email);

    String publishOrderEvent(CustomerOrder order);
}
