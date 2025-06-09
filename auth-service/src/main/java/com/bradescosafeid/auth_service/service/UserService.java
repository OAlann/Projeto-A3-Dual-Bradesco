package com.bradescosafeid.auth_service.service;

import com.amdelamar.jotp.OTP;
import com.bradescosafeid.auth_service.model.User;
import com.bradescosafeid.auth_service.model.UserDto;
import com.bradescosafeid.auth_service.repository.UserDtoRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.transaction.Transactional;
import org.springframework.context.annotation.Lazy; // Importe a anotação @Lazy
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class UserService implements UserDetailsService {

    private final UserDtoRepository userDtoRepository;
    private final PasswordEncoder passwordEncoder;

    // Usando injeção via construtor
    // A anotação @Lazy aqui quebra o ciclo de dependência!
    public UserService(UserDtoRepository userDtoRepository, @Lazy PasswordEncoder passwordEncoder) {
        this.userDtoRepository = userDtoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void createUser(UserDto userDto) {
        if (userDtoRepository.findByUsername(userDto.getUsername()) != null)
            throw new EntityExistsException(
                    "Already exists an user with this username [ " + userDto.getUsername() + " ]");

        userDto.setBalance(BigDecimal.ZERO);
        userDto.setPassword(passwordEncoder.encode(userDto.getPassword())); // O passwordEncoder será usado aqui
        userDto.setMfaSecret(OTP.randomBase32(20));

        userDtoRepository.save(userDto);
    }
    
    // Adicione este método para a lógica do token JWT
    public UserDto getUserDtoByUsername(String username) {
        return userDtoRepository.findByUsername(username);
    }


    // Os outros métodos permanecem os mesmos...
    @Transactional
    public void setMaxValueForUser(String username, BigDecimal maxValue) {
        UserDto userDto = userDtoRepository.findByUsername(username);
        if (userDto == null) {
            throw new UsernameNotFoundException("Usuário " + username + " não encontrado.");
        }
        userDto.setMaxValue(maxValue);
        userDtoRepository.save(userDto);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDto userDto = userDtoRepository.findByUsername(username);

        if (userDto == null) {
            throw new UsernameNotFoundException("user " + username + " not found");
        }
        return new User(userDto);
    }
}