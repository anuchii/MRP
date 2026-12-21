package at.anaflorea.service;

import at.anaflorea.dal.UserRepository;
import at.anaflorea.model.User;
import at.anaflorea.security.PasswordHasher;
import at.anaflorea.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;


@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private TokenService tokenService;

    @Mock
    private PasswordHasher passwordHasher;

    private UserService userService;

    @BeforeEach
    void setup() {
        userService = new UserService(userRepository, tokenService, passwordHasher);
    }

    private TokenService createTokenServiceStub(User user) {
        TokenService stub = mock(TokenService.class, withSettings().strictness(Strictness.LENIENT));
        when(stub.findUser("gueltiger-token")).thenReturn(Optional.of(user));
        when(stub.findUser("falscher-token")).thenReturn(Optional.empty());
        when(stub.createToken(any(User.class)))
                .thenAnswer(invocation -> "token-" + invocation.<User>getArgument(0).getUsername());
        return stub;
    }


    @Test
    void register_existingUsername_returnsEmptyAndDoesNotSave() {
        User existing = User.builder().username("anuchii").passwordHash("hashHashBaby").build();
        when(userRepository.findByUsername("anuchii")).thenReturn(Optional.of(existing));

        Optional<User> result = userService.register("anuchii", "geheim");

        assertTrue(result.isEmpty());
        verify(userRepository, never()).save(any());
    }

    @Test
    @Disabled("TODO: nach der Präsentation implementieren ")
    void register_newUsername_savesAndReturnsUser() {

    }

    @Test
    void login_correctPassword_returnsToken() {
        User ana = User.builder().username("ana").passwordHash("hash-hash-geheim").build();
        when(userRepository.findByUsername("ana")).thenReturn(Optional.of(ana));
        when(passwordHasher.matches("geheim", "hash-hash-geheim")).thenReturn(true);
        when(tokenService.createToken(ana)).thenReturn("token-123");


        Optional<String> result = userService.login("ana", "geheim");


        assertTrue(result.isPresent());
        assertEquals("token-123", result.get());
    }


    @Test
    @Disabled("TODO: nach der Präsentation implementieren ")
    void login_wrongPassword_returnsEmpty() {

    }

    @Test
    @Disabled("TODO: nach der Präsentation implementieren ")
    void login_unknownUser_returnsEmpty() {

    }


    @Test
    @Disabled("TODO: nach der Präsentation implementieren ")
    void authenticate_nullHeader_returnsEmpty() {
    }

    @Test
    @Disabled("TODO: nach der Präsentation implementieren ")
    void authenticate_headerWithoutBearer_returnsEmpty() {
    }

    @Test
    void authenticate_validToken_returnsUser() {
        User ana = User.builder().username("anuchii").passwordHash("iLikeCoffee").build();
        UserService service = new UserService(userRepository, createTokenServiceStub(ana), passwordHasher);

        Optional<User> result = service.authenticate("Bearer gueltiger-token");

        assertTrue(result.isPresent());
        assertEquals("anuchii", result.get().getUsername());
    }

    @Test
    void authenticate_unknownToken_returnsEmpty() {
        User ana = User.builder().username("anuchii").passwordHash("iLikeCoffee").build();
        UserService service = new UserService(userRepository, createTokenServiceStub(ana), passwordHasher);

        Optional<User> result = service.authenticate("Bearer falscher-token");

        assertTrue(result.isEmpty());
    }
}
