package at.anaflorea.security;

import at.anaflorea.model.User;

import java.util.Optional;

public interface Authenticator {
    Optional<User> authenticate(String authHeader);
}
