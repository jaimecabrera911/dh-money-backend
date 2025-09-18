package com.dhmoney.service;

import com.dhmoney.dto.AuthRequest;
import com.dhmoney.dto.LoginRequest;
import com.dhmoney.dto.RegisterResponse;
import com.dhmoney.entity.Account;
import com.dhmoney.entity.User;
import com.dhmoney.repository.AccountRepository;
import com.dhmoney.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CvuService cvuService;
    
    @Transactional
    public RegisterResponse register(AuthRequest request) {
        User user = new User();
        user.setFirstname(request.getFirstname());
        user.setLastname(request.getLastname());
        user.setDni(request.getDni());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user = userRepository.save(user);
        
        Account account = new Account();
        account.setAlias(request.getAlias());
        account.setAvailableAmount(BigDecimal.ZERO);
        account.setCvu(cvuService.generateCvu());
        account.setUserId(user.getId());
        account = accountRepository.save(account);
        
        return new RegisterResponse(account.getId(), user.getEmail(), user.getId());
    }
    
    public String authenticate(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (Exception e) {
            throw new RuntimeException("Invalid password");
        }
        
        return jwtService.generateToken(user);
    }
}