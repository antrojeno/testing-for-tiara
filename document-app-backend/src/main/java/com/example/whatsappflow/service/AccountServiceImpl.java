package com.example.whatsappflow.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.whatsappflow.entity.Account;
import com.example.whatsappflow.repository.AccountRepository;

@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Override
    public Account saveAccount(Account account) {
        account.setActive(1);
        return accountRepository.save(account);
    }

    @Override
    public List<Account> getActiveAccountsByClient(Long clientId) {
        return accountRepository.findByClientIdAndActiveOrderByIdDesc(clientId, 1);
    }

    @Override
    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id " + id));
    }

    @Override
    public Account updateAccount(Account updatedAccount) {
        updatedAccount.setModifiedDate(LocalDateTime.now());
        return accountRepository.save(updatedAccount);
    }

    @Override
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id " + id));

        account.setActive(0); // mark as inactive
        accountRepository.save(account);
    }
}