package lk.acpt.sukiri_pos.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Daily counter behind order numbers ORD-YYYYMMDD-NNNN. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "order_sequences")
public class OrderSequence {

    @Id
    @Column(name = "seq_date")
    private LocalDate seqDate;

    @Column(name = "last_number", nullable = false)
    private int lastNumber;
}
