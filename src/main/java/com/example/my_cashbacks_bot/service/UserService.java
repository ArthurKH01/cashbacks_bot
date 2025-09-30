package com.example.my_cashbacks_bot.service;

import com.example.my_cashbacks_bot.exception.ResourceNotFoundException;
import com.example.my_cashbacks_bot.model.user.Action;
import com.example.my_cashbacks_bot.model.user.Role;
import com.example.my_cashbacks_bot.model.user.User;
import com.example.my_cashbacks_bot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    final UserRepository userRepository;

    @Transactional
    public User createUser(Long chatId, String userName, String firstName, String lastName) {
        if (userRepository.existsByChatId(chatId)) {
            throw new RuntimeException("User with chatId " + chatId + " already exists");
        }

        User user = User.builder()
                .chatId(chatId)
                .userName(userName)
                .firstName(firstName)
                .lastName(lastName)
                .registeredAt(LocalDateTime.now())
                .role(Role.USER)
                .action(Action.FREE)
                .build();

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUserByChatId(Long chatId) {
        return getUserEntity(chatId);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void updateUserAction(Long chatId, Action action) {
        User user = getUserEntity(chatId);
        user.setAction(action);
        userRepository.save(user);
    }

    @Transactional
    public User updateUserRole(Long chatId, Role role) {
        User user = getUserEntity(chatId);
        user.setRole(role);
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long chatId) {
        if (!userRepository.existsByChatId(chatId)) {
            throw new ResourceNotFoundException("User", "chatId", chatId);
        }
        userRepository.deleteById(chatId);
    }

    public boolean userExists(Long chatId) {
        return userRepository.existsByChatId(chatId);
    }

    public User getUserEntity(Long chatId) {
        return userRepository.findByChatId(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "chatId", chatId));
    }
}