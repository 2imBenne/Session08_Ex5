package com.session08_bai5.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "account_balance")
public class AccountBalance {

    @Id
    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private Double cashAvailable;

    public AccountBalance() {}

    public AccountBalance(String username, Double cashAvailable) {
        this.username = username;
        this.cashAvailable = cashAvailable;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Double getCashAvailable() { return cashAvailable; }
    public void setCashAvailable(Double cashAvailable) { this.cashAvailable = cashAvailable; }
}
