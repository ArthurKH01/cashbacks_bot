package com.example.my_cashbacks_bot.controller;

import com.example.my_cashbacks_bot.model.user.Role;
import com.example.my_cashbacks_bot.model.user.User;
import com.example.my_cashbacks_bot.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Пользователи", description = "API для управления пользователями")
public class UserController {
    private final UserService userService;

    @GetMapping
    @Operation(summary = "Получить всех пользователей")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{chatId}")
    @Operation(summary = "Получить пользователя по ID чата")
    public ResponseEntity<User> getUserByChatId(@PathVariable Long chatId) {
        try {
            User user = userService.getUserByChatId(chatId);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @Operation(summary = "Создать нового пользователя")
    public ResponseEntity<User> createUser(
            @RequestParam Long chatId,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName) {
        try {
            User user = userService.createUser(chatId, userName, firstName, lastName);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{chatId}/role")
    @Operation(summary = "Обновить роль пользователя")
    public ResponseEntity<User> updateUserRole(
            @PathVariable Long chatId,
            @RequestParam Role role) {
        try {
            User user = userService.updateUserRole(chatId, role);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{chatId}")
    @Operation(summary = "Удалить пользователя")
    public ResponseEntity<Void> deleteUser(@PathVariable Long chatId) {
        try {
            userService.deleteUser(chatId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{chatId}/exists")
    @Operation(summary = "Проверить существование пользователя")
    public ResponseEntity<Boolean> userExists(@PathVariable Long chatId) {
        boolean exists = userService.userExists(chatId);
        return ResponseEntity.ok(exists);
    }
}
