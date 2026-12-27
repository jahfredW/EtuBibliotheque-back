package com.openclassrooms.etudiant.service;

import static org.mockito.Mockito.never;

import org.springframework.security.authentication.BadCredentialsException;

import com.openclassrooms.etudiant.entities.User;
import com.openclassrooms.etudiant.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
public class UserServiceTest {
    private static final String FIRST_NAME = "John";
    private static final String LAST_NAME = "Doe";
    private static final String LOGIN = "LOGIN";
    private static final String PASSWORD = "PASSWORD";
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @InjectMocks
    private UserService userService;

    // on ne peut pas inscrire un agent absent
    @Test
    public void test_create_null_user_throws_IllegalArgumentException() {
        // GIVEN

        // THEN
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> userService.register(null));
    }

    // un login déjà pris est refusé
    @Test
    public void test_create_already_exist_user_throws_IllegalArgumentException() {
        // GIVEN
        User user = new User();
        user.setFirstName(FIRST_NAME);
        user.setLastName(LAST_NAME);
        user.setLogin(LOGIN);
        user.setPassword(PASSWORD);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(PASSWORD);
        when(userRepository.findByLogin(any())).thenReturn(Optional.of(user));

        // THEN
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> userService.register(user));
    }

    // l’agent est enregistré avec un mot de passe haché
    @Test
    public void test_create_user() {
        // GIVEN
        User user = new User();
        user.setFirstName(FIRST_NAME);
        user.setLastName(LAST_NAME);
        user.setLogin(LOGIN);
        user.setPassword(PASSWORD);
        when(passwordEncoder.encode(PASSWORD)).thenReturn("HASHED");
        when(userRepository.findByLogin(any())).thenReturn(Optional.empty());

        // WHEN
        userService.register(user);

        // THEN
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        // le mot de passe enregistré doit être le haché, jamais le mot de passe saisi
        assertThat(userCaptor.getValue().getPassword()).isEqualTo("HASHED");
    }

    // bons identifiants : le token est renvoyé
    @Test
    public void test_login_returns_token() {
        User user = new User();
        user.setPassword("HASHED");
        when(userRepository.findByLogin(LOGIN)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, "HASHED")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("token");

        assertThat(userService.login(LOGIN, PASSWORD)).isEqualTo("token");
    }

    // mauvais mot de passe : refus, aucun token généré
    @Test
    public void test_login_wrong_password_throws_BadCredentialsException() {
        User user = new User();
        user.setPassword("HASHED");
        when(userRepository.findByLogin(LOGIN)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, "HASHED")).thenReturn(false);

        Assertions.assertThrows(BadCredentialsException.class, () -> userService.login(LOGIN, PASSWORD));
        verify(jwtService, never()).generateToken(any());
    }

    // login inconnu : même refus, sans révéler que le compte n’existe pas
    @Test
    public void test_login_unknown_user_throws_BadCredentialsException() {
        when(userRepository.findByLogin(LOGIN)).thenReturn(Optional.empty());

        Assertions.assertThrows(BadCredentialsException.class, () -> userService.login(LOGIN, PASSWORD));
    }
}
