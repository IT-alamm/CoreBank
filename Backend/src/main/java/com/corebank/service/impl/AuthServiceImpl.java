package com.corebank.service.impl;

import com.corebank.audit.AuditService;
import com.corebank.dto.AuthResponse;
import com.corebank.dto.LoginRequest;
import com.corebank.dto.RefreshTokenRequest;
import com.corebank.dto.RegisterRequest;
import com.corebank.entity.Customer;
import com.corebank.entity.User;
import com.corebank.entity.enums.KycStatus;
import com.corebank.entity.enums.Role;
import com.corebank.entity.enums.UserStatus;
import com.corebank.exception.DuplicateEmailException;
import com.corebank.exception.ResourceNotFoundException;
import com.corebank.exception.UnauthorizedException;
import com.corebank.repository.CustomerRepository;
import com.corebank.repository.UserRepository;
import com.corebank.security.JwtService;
import com.corebank.service.AuthService;
import com.corebank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email is already registered: " + request.getEmail());
        }

        Role role = request.getRole() != null ? request.getRole() : Role.CUSTOMER;

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .status(UserStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);
        Long customerId = null;

        if (role == Role.CUSTOMER) {
            String aadhaar = request.getAadhaar() != null ? request.getAadhaar() : "12345678" + String.format("%04d", savedUser.getId());
            String pan = request.getPan() != null ? request.getPan() : "ABCDE" + String.format("%04d", savedUser.getId()) + "F";
            LocalDate dob = request.getDob() != null ? request.getDob() : LocalDate.of(1995, 1, 1);
            String address = request.getAddress() != null ? request.getAddress() : "Default Address";

            Customer customer = Customer.builder()
                    .user(savedUser)
                    .aadhaar(aadhaar)
                    .pan(pan)
                    .dob(dob)
                    .address(address)
                    .kycStatus(KycStatus.VERIFIED)
                    .build();

            Customer savedCustomer = customerRepository.save(customer);
            customerId = savedCustomer.getCustomerId();
            notificationService.createNotification(
                    savedCustomer,
                    "Welcome to CoreBank",
                    "Hi " + savedUser.getName() + "! Your NetBanking ID is active. Open an account from the Accounts page to get started."
            );
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
        String jwtToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        auditService.logAction(savedUser.getId(), "USER_REGISTERED", "SYSTEM");

        return AuthResponse.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .name(savedUser.getName())
                .role(savedUser.getRole())
                .customerId(customerId)
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request, String ipAddress) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String jwtToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        Optional<Customer> customerOpt = customerRepository.findByUser(user);
        Long customerId = customerOpt.map(Customer::getCustomerId).orElse(null);

        auditService.logAction(user.getId(), "USER_LOGIN", ipAddress);

        return AuthResponse.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole())
                .customerId(customerId)
                .build();
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String userEmail = jwtService.extractUsername(request.getRefreshToken());
        if (userEmail != null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);
            if (jwtService.isTokenValid(request.getRefreshToken(), userDetails)) {
                String accessToken = jwtService.generateToken(userDetails);
                User user = userRepository.findByEmail(userEmail)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                Optional<Customer> customerOpt = customerRepository.findByUser(user);

                return AuthResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(request.getRefreshToken())
                        .tokenType("Bearer")
                        .userId(user.getId())
                        .email(user.getEmail())
                        .name(user.getName())
                        .role(user.getRole())
                        .customerId(customerOpt.map(Customer::getCustomerId).orElse(null))
                        .build();
            }
        }
        throw new UnauthorizedException("Invalid or expired refresh token");
    }

    @Override
    public void logout(String userEmail, String ipAddress) {
        userRepository.findByEmail(userEmail).ifPresent(user ->
                auditService.logAction(user.getId(), "USER_LOGOUT", ipAddress)
        );
    }
}
