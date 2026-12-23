package com.minisiem.service;

import com.minisiem.dao.UserDAO;
import com.minisiem.model.User;
import com.minisiem.security.PasswordHasher;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /** Empty if the username or the password is wrong (same result, so nothing is leaked). */
    public Optional<User> login(String username, char[] password) throws SQLException {
        try {
            Optional<User> user = userDAO.findByUsername(username);
            if (user.isPresent() && PasswordHasher.verify(password, user.get().passwordHash())) {
                return user;
            }
            return Optional.empty();
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
