package pl.zpo.library.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zpo.library.dto.LoginRequest;
import pl.zpo.library.dto.LoginResponse;
import pl.zpo.library.dto.RegisterRequest;
import pl.zpo.library.dto.UserResponse;
import pl.zpo.library.exception.AccountBlockedException;
import pl.zpo.library.exception.BusinessRuleViolationException;
import pl.zpo.library.exception.InvalidCredentialsException;
import pl.zpo.library.mapper.UserMapper;
import pl.zpo.library.model.Reader;
import pl.zpo.library.model.User;
import pl.zpo.library.repository.ReaderRepository;
import pl.zpo.library.repository.UserRepository;
import pl.zpo.library.security.JwtService;
import pl.zpo.library.security.UserPrincipal;

// rejestracja i logowanie (FR-01, FR-02)
@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final ReaderRepository readerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public AuthService(UserRepository userRepository, ReaderRepository readerRepository,
                      PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                      JwtService jwtService, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.readerRepository = readerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().strip();
        String cardNumber = request.cardNumber().strip();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleViolationException("EMAIL_ALREADY_EXISTS",
                    "Konto z adresem e-mail " + email + " już istnieje.");
        }
        if (readerRepository.existsByCardNumber(cardNumber)) {
            throw new BusinessRuleViolationException("CARD_NUMBER_TAKEN",
                    "Numer karty " + cardNumber + " jest już zajęty.");
        }
        String passwordHash = passwordEncoder.encode(request.password());
        Reader reader = new Reader(email, passwordHash, request.firstName(), request.lastName(), cardNumber);
        return userMapper.toResponse(userRepository.save(reader));
    }

    // cale uwierzytelnienie robi AuthenticationManager - wola UserDetailsService i porownuje haslo
    public LoginResponse login(LoginRequest request) {
        User user = authenticate(request.email().strip(), request.password());
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        return LoginResponse.bearer(token, jwtService.expirationSeconds(), userMapper.toResponse(user));
    }

    private User authenticate(String email, String password) {
        try {
            var authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password));
            return ((UserPrincipal) authentication.getPrincipal()).getUser();
        } catch (DisabledException e) {
            throw new AccountBlockedException();
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException();
        }
    }
}
