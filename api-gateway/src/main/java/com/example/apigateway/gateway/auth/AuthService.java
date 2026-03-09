package com.example.apigateway.gateway.auth;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    private static final Map<String, UserRecord> USERS = Map.of(
            "admin", new UserRecord("admin", "admin123", "orders events payments"),
            "cliente", new UserRecord("cliente", "cliente123", "orders events")
    );

    public Optional<UserIdentity> authenticate(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }

        UserRecord user = USERS.get(username);
        if (user == null || !user.password().equals(password)) {
            return Optional.empty();
        }

        return Optional.of(new UserIdentity(user.username(), user.scope()));
    }

    private record UserRecord(String username, String password, String scope) {
    }

    public record UserIdentity(String username, String scope) {
    }
}
