package ra.kienpc.model.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MedicalSupplyResponse {
    private Long id;

    private String name;

    private String specification;

    private String provider;

    private int quantity;

    private Boolean isDeleted = false;
}
