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
@Table(name = "restaurant_tables")
public class RestaurantTable extends BaseEntity {

    @Column(name = "table_no", nullable = false, unique = true, length = 20)
    private String tableNo;

    @Column(nullable = false)
    private int seats;

    @Column(nullable = false)
    private boolean active = true;
}
