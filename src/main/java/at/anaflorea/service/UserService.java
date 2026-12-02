package at.anaflorea.service;

import at.anaflorea.dal.UserRepository;
import at.anaflorea.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class UserService {
    private final UserRepository userRepository;
    private final Map<String, User> tokens = new ConcurrentHashMap<>();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> register(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            return Optional.empty();
        }
        User user = User.builder()
                .username(username)
                .passwordHash(hash(password))
                .build();
        userRepository.save(user);
        return Optional.of(user);
    }

    public Optional<String> login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> user.getPasswordHash().equals(hash(password)))
                .map(this::createToken);
    }

    public Optional<User> authenticate(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Optional.empty();
        }
        return Optional.ofNullable(tokens.get(authHeader.substring("Bearer ".length())));
    }

    @SuppressWarnings("PMD.UnusedPrivateMethod")
    private String createToken(User user) {
        String token = user.getUsername() + "-mrpToken";
        tokens.put(token, user);
        return token;
    }

    private String hash(String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}