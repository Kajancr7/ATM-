package com.atmsys.atmsys.service;

import com.atmsys.atmsys.entity.Account;
import com.atmsys.atmsys.entity.Transaction;
import com.atmsys.atmsys.exception.ResourceNotFoundException;
import com.atmsys.atmsys.repository.AccountRepository;
import com.atmsys.atmsys.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ATMService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    private static final double DAILY_LIMIT = 1000;

    public ATMService(AccountRepository accountRepository,
                      TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // ✅ PIN Authentication
    public Account authenticate(String accountNumber, int pin){

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if(account.getPin() != pin){
            throw new RuntimeException("Invalid PIN");
        }

        return account;
    }

    // ✅ Check Balance
    public double checkBalance(String accountNumber){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        return account.getBalance();
    }

    // ✅ Deposit
    public String deposit(String accountNumber, double amount){

        if(amount <= 0){
            throw new RuntimeException("Invalid deposit amount");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);

        saveTransaction(account, "DEPOSIT", amount);

        return "Deposit successful";
    }

    // ✅ Withdraw with Daily Limit
    public String withdraw(String accountNumber, double amount){

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if(amount <= 0){
            throw new RuntimeException("Invalid withdraw amount");
        }

        if(account.getBalance() < amount){
            throw new RuntimeException("Insufficient balance");
        }

        if(account.getDailyWithdrawAmount() + amount > DAILY_LIMIT){
            throw new RuntimeException("Daily withdraw limit exceeded");
        }

        account.setBalance(account.getBalance() - amount);
        account.setDailyWithdrawAmount(
                account.getDailyWithdrawAmount() + amount
        );

        accountRepository.save(account);

        saveTransaction(account, "WITHDRAW", amount);

        return "Withdraw successful";
    }

    // ✅ Transaction History
    public List<Transaction> getTransactions(String accountNumber){

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        return transactionRepository.findByAccountId(account.getId());
    }

    private void saveTransaction(Account account, String type, double amount){

        Transaction tx = new Transaction();
        tx.setAccount(account);
        tx.setType(type);
        tx.setAmount(amount);
        tx.setDate(LocalDateTime.now());

        transactionRepository.save(tx);
    }
}
