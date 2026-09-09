package com.corebank.service;

import com.corebank.audit.AuditService;
import com.corebank.dto.AuthResponse;
import com.corebank.dto.LoginRequest;
import com.corebank.dto.RegisterRequest;
import com.corebank.entity.Customer;
import com.corebank.entity.User;
import com.corebank.entity.enums.KycStatus;
import com.corebank.entity.enums.Role;
import com.corebank.entity.enums.UserStatus;
import com.corebank.exception.DuplicateEmailException;
import com.corebank.repository.CustomerRepository;
import com.corebank.repository.UserRepository;
import com.corebank.security.JwtService;
import com.corebank.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private AuditService auditService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User sampleUser;
    private Customer sampleCustomer;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .name("Alice Smith")
                .email("alice@example.com")
                .mobile("9876543210")
                .password("encoded_pass")
                .role(Role.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .build();

        sampleCustomer = Customer.builder()
                .customerId(10L)
                .user(sampleUser)
                .aadhaar("123456789012")
                .pan("ABCDE1234F")
                .kycStatus(KycStatus.VERIFIED)
                .build();
    }

    @Test
    @DisplayName("Should successfully register a new customer")
    void testRegisterSuccess() {
        RegisterRequest request = RegisterRequest.builder()
                .name("Alice Smith")
                .email("alice@example.com")
                .mobile("9876543210")
                .password("password123")
                .build();

        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(customerRepository.save(any(Customer.class))).thenReturn(sampleCustomer);
        when(userDetailsService.loadUserByUsername(any())).thenReturn(mock(UserDetails.class));
        when(jwtService.generateToken(any())).thenReturn("mock_jwt_token");
        when(jwtService.generateRefreshToken(any())).thenReturn("mock_refresh_token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("alice@example.com", response.getEmail());
        assertEquals("mock_jwt_token", response.getAccessToken());
        assertEquals(10L, response.getCustomerId());
        verify(auditService, times(1)).logAction(eq(1L), eq("USER_REGISTERED"), any());
    }

    @Test
    @DisplayName("Should throw DuplicateEmailException when email already exists")
    void testRegisterDuplicateEmail() {
        RegisterRequest request = RegisterRequest.builder()
                .email("alice@example.com")
                .password("password123")
                .build();

        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authService.register(request));
    }

    @Test
    @DisplayName("Should login user successfully")
    void testLoginSuccess() {
        LoginRequest request = LoginRequest.builder()
                .email("alice@example.com")
                .password("password123")
                .build();

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(sampleUser));
        when(customerRepository.findByUser(sampleUser)).thenReturn(Optional.of(sampleCustomer));
        when(userDetailsService.loadUserByUsername("alice@example.com")).thenReturn(mock(UserDetails.class));
        when(jwtService.generateToken(any())).thenReturn("mock_jwt_token");
        when(jwtService.generateRefreshToken(any())).thenReturn("mock_refresh_token");

        AuthResponse response = authService.login(request, "127.0.0.1");

        assertNotNull(response);
        assertEquals("mock_jwt_token", response.getAccessToken());
        verify(auditService, times(1)).logAction(eq(1L), eq("USER_LOGIN"), eq("127.0.0.1"));
    }
}
