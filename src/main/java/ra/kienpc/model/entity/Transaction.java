package ra.kienpc.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Builder
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int amount;

    private String type; // IMPORT / EXPORT

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "supply_id")
    private MedicalSupply supply;

}
