package practice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import practice.models.Wallet;

import java.util.UUID;

@Repository
public interface BankRepository extends JpaRepository<Wallet, UUID> {
    @Modifying
    @Query("UPDATE Wallet w SET w.amount = w.amount + :amount WHERE w.walletId = :walletId")
    int deposit(@Param("walletId") UUID walletId, @Param("amount") Long amount);

    @Modifying
    @Query("UPDATE Wallet w SET w.amount = w.amount - :amount WHERE w.walletId = :walletId AND w.amount >= :amount")
    int withdraw(@Param("walletId") UUID walletId, @Param("amount") Long amount);
}
