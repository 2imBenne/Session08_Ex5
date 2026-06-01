package com.session08_bai5.repository;

import com.session08_bai5.entity.AccountBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountBalanceRepository extends JpaRepository<AccountBalance, String> {
    Optional<AccountBalance> findByUsername(String username);
}
