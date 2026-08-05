package com.BANK.bankapi.repository;

import com.BANK.bankapi.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByEmailIgnoreCase(String email);
    Optional<Customer> findByEmailIgnoreCaseOrPhone(String email, String phone);
    Optional<Customer> findByEmailOrPhone(String email, String phone);
    Optional<Customer> findByNationalId(String nationalId);
    Optional<Customer> findByPhone(String phone);

    boolean existsByEmail(String email);
    boolean existsByNationalId(String nationalId);
    boolean existsByPhone(String phone);
}