package org.example;

import java.nio.charset.StandardCharsets;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ProfileService implements UserDetailsService {
    record Profile(String username, String firstName, String lastName, String email, String phone) {}
    private final JdbcTemplate db;
    private final PasswordEncoder encoder;

    ProfileService(JdbcTemplate db, PasswordEncoder encoder) {
        this.db = db;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return db.query("SELECT username, password_hash FROM accounts WHERE username = ?",
            (rs, n) -> User.withUsername(rs.getString(1)).password(rs.getString(2)).roles("USER").build(),
            username).stream().findFirst().orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
    }

    @Transactional
    void register(String username, String password) {
        if (username == null || !username.matches("[a-zA-Z0-9_.-]{3,40}"))
            throw new IllegalArgumentException("Use 3–40 letters, digits, dots, underscores or hyphens.");
        if (password == null || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Password must have at least 12 characters and at most 72 UTF-8 bytes.");
        db.update("INSERT INTO accounts(username, password_hash) VALUES (?, ?)",
            username, encoder.encode(password));
    }

    Profile read(String username) {
        return db.queryForObject("SELECT username, first_name, last_name, email, phone FROM accounts WHERE username = ?",
            (rs, n) -> new Profile(rs.getString(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getString(5)), username);
    }

    @Transactional
    void update(String username, String firstName, String lastName, String email, String phone) {
        firstName = checked(firstName, 80);
        lastName = checked(lastName, 80);
        email = checked(email, 254);
        phone = checked(phone, 32);
        if (!email.isEmpty() && !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Enter a valid email address.");
        if (db.update("UPDATE accounts SET first_name=?, last_name=?, email=?, phone=? WHERE username=?",
            firstName, lastName, email, phone, username) != 1)
            throw new IllegalStateException("Account no longer exists.");
    }

    private String checked(String value, int max) {
        String result = value == null ? "" : value.strip();
        if (result.length() > max) throw new IllegalArgumentException("Profile field too long.");
        return result;
    }
}
