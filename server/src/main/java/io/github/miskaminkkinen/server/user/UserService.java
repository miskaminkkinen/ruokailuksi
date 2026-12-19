package io.github.miskaminkkinen.server.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String email,String password){
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        if(userRepository.existsByEmail(normalizedEmail)){
            throw new EmailAlreadyInUseException();
        }

        String hash = passwordEncoder.encode(password);
        return userRepository.save(new User(normalizedEmail,hash));
    }
}
