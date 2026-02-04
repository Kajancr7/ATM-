package com.atmsys.atmsys.controller;

import com.atmsys.atmsys.entity.Account;
import com.atmsys.atmsys.entity.Transaction;
import com.atmsys.atmsys.service.ATMService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/atm")
public class ATMController {

    private final ATMService atmService;

    public ATMController(ATMService atmService) {
        this.atmService = atmService;
    }

    // ✅ Authenticate
    @PostMapping("/login")
    public Account login(@RequestParam String accountNumber,
                         @RequestParam int pin){

        return atmService.authenticate(accountNumber, pin);
    }

    // ✅ Balance
    @GetMapping("/balance")
    public double balance(@RequestParam String accountNumber){
        return atmService.checkBalance(accountNumber);
    }

    // ✅ Deposit
    @PostMapping("/deposit")
    public String deposit(@RequestParam String accountNumber,
                          @RequestParam double amount){

        return atmService.deposit(accountNumber, amount);
    }

    // ✅ Withdraw
    @PostMapping("/withdraw")
    public String withdraw(@RequestParam String accountNumber,
                           @RequestParam double amount){

        return atmService.withdraw(accountNumber, amount);
    }

    // ✅ Transactions
    @GetMapping("/transactions")
    public List<Transaction> transactions(@RequestParam String accountNumber){
        return atmService.getTransactions(accountNumber);
    }
}
