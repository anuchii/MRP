package at.anaflorea.security;

import at.anaflorea.model.User;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class TokenService {
    private final Map<String, User> tokens = new ConcurrentHashMap<>();

    //TODO: Token mit UUID.randomUUID() erzeugen.
    public String createToken(User user) {
        String token = user.getUsername() + "-mrpToken";
        tokens.put(token, user);
        return token;
    }

    public Optional<User> findUser(String token) {
        return Optional.ofNullable(tokens.get(token));
    }
}
