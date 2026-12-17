package com.sharebite.service;

import com.sharebite.dao.UserDao;
import com.sharebite.exception.AuthenticationException;
import com.sharebite.exception.DuplicateUserException;
import com.sharebite.model.User;
import com.sharebite.model.enums.Role;
import com.sharebite.util.ActivityLogger;
import com.sharebite.util.PasswordUtil;

import java.util.List;
import java.util.Optional;

/**
 * Handles role-based authentication, registration, and polymorphic user processing.
 */
public class AuthService {
    private final UserDao userDao = new UserDao();

    public User login(String email, String plainPassword, Role expectedRole) throws AuthenticationException {
        Optional<User> opt = userDao.findByEmail(email);
        if (opt.isEmpty()) {
            throw new AuthenticationException("No account found with email: " + email);
        }
        User user = opt.get();
        if (user.getRole() != expectedRole) {
            throw new AuthenticationException("This account is registered as " + user.getRole().getDisplayName()
                    + ", not " + expectedRole.getDisplayName() + ".");
        }
        if (!PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Incorrect password.");
        }
        if (!"APPROVED".equalsIgnoreCase(user.getStatus())) {
            throw new AuthenticationException("Account status is " + user.getStatus()
                    + ". Please wait for Admin approval.");
        }
        ActivityLogger.log(user.getEmail(), "Logged in as " + user.getRole());
        return user;
    }

    public User register(User user) throws DuplicateUserException {
        if (userDao.findByEmail(user.getEmail()).isPresent()) {
            throw new DuplicateUserException("An account already exists with email: " + user.getEmail());
        }
        User saved = userDao.save(user);
        ActivityLogger.log(saved.getEmail(), "Registered as " + saved.getRole());
        return saved;
    }

    /**
     * Demonstrates Polymorphism: processes a heterogeneous List<User> via the abstract base type.
     */
    public List<String> getDashboardTitlesPolymorphic(List<User> users) {
        return users.stream()
                .map(User::getDashboardTitle)
                .toList();
    }
}
