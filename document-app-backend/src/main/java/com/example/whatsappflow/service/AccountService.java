package com.example.whatsappflow.service;

import java.util.List;

import com.example.whatsappflow.entity.Account;

public interface AccountService {
    
    Account saveAccount(Account account);
    
    List<Account> getActiveAccountsByClient(Long clientId);
    
    Account getAccountById(Long id);
    
    Account updateAccount(Account updatedAccount);
    
    void deleteAccount(Long id);
}