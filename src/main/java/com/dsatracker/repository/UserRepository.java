package com.dsatracker.repository;

import com.dsatracker.entity.User;
import com.dsatracker.entity.Role;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.email = :email")
    Optional<User> findByEmailForUpdate(@Param("email") String email);

    @Modifying(flushAutomatically = true)
    @Query("update User u set u.credits = u.credits + :amount where u.userId = :userId")
    int addCredits(@Param("userId") Long userId, @Param("amount") long amount);

    @Query("select coalesce(sum(u.credits), 0) from User u where u.role = :role")
    Long sumCreditsByRole(@Param("role") Role role);
}
