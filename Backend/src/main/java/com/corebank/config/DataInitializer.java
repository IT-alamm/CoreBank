package com.corebank.config;

import com.corebank.entity.Account;
import com.corebank.entity.Customer;
import com.corebank.entity.User;
import com.corebank.entity.enums.*;
import com.corebank.repository.AccountRepository;
import com.corebank.repository.CustomerRepository;
import com.corebank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            // Seed Admin User
            User admin = User.builder()
                    .name("System Administrator")
                    .email("admin@corebank.com")
                    .mobile("9998887770")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .status(UserStatus.ACTIVE)
                    .build();
            userRepository.save(admin);

            // Seed Manager User
            User manager = User.builder()
                    .name("Bank Manager")
                    .email("manager@corebank.com")
                    .mobile("9998887771")
                    .password(passwordEncoder.encode("Manager@123"))
                    .role(Role.MANAGER)
                    .status(UserStatus.ACTIVE)
                    .build();
            userRepository.save(manager);

            // Seed Customer 1
            User user1 = User.builder()
                    .name("John Doe")
                    .email("john.doe@email.com")
                    .mobile("9876543210")
                    .password(passwordEncoder.encode("User@123"))
                    .role(Role.CUSTOMER)
                    .status(UserStatus.ACTIVE)
                    .build();
            User savedUser1 = userRepository.save(user1);

            Customer customer1 = Customer.builder()
                    .user(savedUser1)
                    .aadhaar("123456789012")
                    .pan("ABCDE1234F")
                    .dob(LocalDate.of(1990, 5, 15))
                    .address("123 Financial District, Wall Street")
                    .kycStatus(KycStatus.VERIFIED)
                    .build();
            Customer savedCustomer1 = customerRepository.save(customer1);

            Account account1 = Account.builder()
                    .customer(savedCustomer1)
                    .accountNumber("10001")
                    .accountType(AccountType.SAVINGS)
                    .balance(new BigDecimal("25000.00"))
                    .currency("USD")
                    .status(AccountStatus.ACTIVE)
                    .build();
            accountRepository.save(account1);

            // Seed Customer 2
            User user2 = User.builder()
                    .name("Jane Smith")
                    .email("jane.smith@email.com")
                    .mobile("9876543211")
                    .password(passwordEncoder.encode("User@123"))
                    .role(Role.CUSTOMER)
                    .status(UserStatus.ACTIVE)
                    .build();
            User savedUser2 = userRepository.save(user2);

            Customer customer2 = Customer.builder()
                    .user(savedUser2)
                    .aadhaar("987654321098")
                    .pan("XYZPS9876Q")
                    .dob(LocalDate.of(1992, 8, 20))
                    .address("456 Central Ave, Metropolis")
                    .kycStatus(KycStatus.VERIFIED)
                    .build();
            Customer savedCustomer2 = customerRepository.save(customer2);

            Account account2 = Account.builder()
                    .customer(savedCustomer2)
                    .accountNumber("20001")
                    .accountType(AccountType.CURRENT)
                    .balance(new BigDecimal("15000.00"))
                    .currency("USD")
                    .status(AccountStatus.ACTIVE)
                    .build();
            accountRepository.save(account2);
        }
    }
}
