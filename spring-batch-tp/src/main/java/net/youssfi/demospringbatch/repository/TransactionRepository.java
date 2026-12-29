package net.youssfi.demospringbatch.repository;

import net.youssfi.demospringbatch.domain.AccountTransaction;
import net.youssfi.demospringbatch.enums.TransactionStatus;
import net.youssfi.demospringbatch.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<AccountTransaction, String> {
    long countByType(TransactionType type);
    long countByStatus(TransactionStatus status);
}
