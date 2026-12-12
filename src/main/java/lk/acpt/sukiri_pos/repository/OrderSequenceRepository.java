package lk.acpt.sukiri_pos.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lk.acpt.sukiri_pos.entity.OrderSequence;

public interface OrderSequenceRepository extends JpaRepository<OrderSequence, LocalDate> {

    /**
     * Atomic upsert: creates the day's row or increments it. MySQL keeps the row locked until
     * the transaction commits, so two cashiers never get the same number.
     */
    @Modifying
    @Query(value = """
            INSERT INTO order_sequences (seq_date, last_number) VALUES (:day, 1)
            ON DUPLICATE KEY UPDATE last_number = last_number + 1
            """, nativeQuery = true)
    void increment(@Param("day") LocalDate day);

    @Query(value = "SELECT last_number FROM order_sequences WHERE seq_date = :day", nativeQuery = true)
    int currentNumber(@Param("day") LocalDate day);
}
