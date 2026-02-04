package com.atmsys.atmsys.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String accountNumber;

    private int pin;

    private double balance;

    // Daily withdraw tracking
    private double dailyWithdrawAmount = 0;
}
