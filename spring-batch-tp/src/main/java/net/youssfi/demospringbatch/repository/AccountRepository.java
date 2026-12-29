package net.youssfi.demospringbatch.repository;

import net.youssfi.demospringbatch.domain.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<BankAccount, String> {
}
