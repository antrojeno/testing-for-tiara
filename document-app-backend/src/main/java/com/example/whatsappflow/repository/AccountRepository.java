package com.example.whatsappflow.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.whatsappflow.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByClientIdAndActiveOrderByIdDesc(Long clientId, Integer active);
}

