package at.anaflorea.service;

import at.anaflorea.dal.UserRepository;
import at.anaflorea.model.User;
import at.anaflorea.security.Authenticator;
import at.anaflorea.security.PasswordHasher;
import at.anaflorea.security.TokenService;

import java.util.Optional;

public class UserService implements Authenticator {
    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final PasswordHasher passwordHasher;

    public UserService(UserRepository userRepository, TokenService tokenService, PasswordHasher passwordHasher) {

        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.passwordHasher = passwordHasher;

    }

    public Optional<User> register(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            return Optional.empty();
        }
        User user = User.builder()
                .username(username)
                .passwordHash(passwordHasher.hash(password))
                .build();
        userRepository.save(user);
        return Optional.of(user);
    }

    public Optional<String> login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> passwordHasher.matches(password, user.getPasswordHash()))
                .map(tokenService::createToken);
    }

    // TODO: "Bearer "-Parsing ist ein HTTP-Detail -> gehört in den Controller
    @Override
    public Optional<User> authenticate(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Optional.empty();
        }
        return tokenService.findUser(authHeader.substring("Bearer ".length()));
    }


}