package com.example.whatsappflow.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.whatsappflow.entity.Account;
import com.example.whatsappflow.service.AccountService;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    // Create account
    @PostMapping
    public Account createAccount(@RequestBody Account account) {
        return accountService.saveAccount(account);
    }

    // Get all accounts
    @GetMapping("/active/{clientId}")
    public List<Account> getActiveAccountsByClient(@PathVariable Long clientId) {
        return accountService.getActiveAccountsByClient(clientId);
    }

    // Get account by id
    @GetMapping("/{id}")
    public Account getAccountById(@PathVariable Long id) {
        return accountService.getAccountById(id);
    }

    // Update account
    @PutMapping("/update")
    public Account updateAccount( @RequestBody Account account) {
        return accountService.updateAccount(account);
    }

    // Delete account
    @DeleteMapping("/{id}")
    public void deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
    }
}
