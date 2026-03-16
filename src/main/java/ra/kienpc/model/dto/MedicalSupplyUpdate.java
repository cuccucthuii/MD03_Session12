package ra.kienpc.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MedicalSupplyUpdate {

    private Long id;          // không cho phép
    private Integer quantity; // ko cho phep
    @NotBlank(message = "Valid name not null")
    private String name;
    @NotBlank(message = "Valid specification not null")
    private String specification;
    @NotBlank(message = "Valid provider not null")
    private String provider;
}

