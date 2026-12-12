package lk.acpt.sukiri_pos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "customers")
public class Customer extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    /** Sri Lankan format 0XXXXXXXXX; unique. */
    @Column(nullable = false, unique = true, length = 10)
    private String phone;

    @Column(length = 255)
    private String address;

    @Column(length = 100)
    private String email;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private boolean active = true;
}
