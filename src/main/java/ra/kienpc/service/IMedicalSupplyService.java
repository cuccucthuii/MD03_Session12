package ra.kienpc.service;

import org.springframework.data.domain.Pageable;
import ra.kienpc.model.dto.MedicalSupplyRequest;
import ra.kienpc.model.dto.MedicalSupplyResponse;
import ra.kienpc.model.dto.MedicalSupplyUpdate;
import ra.kienpc.model.dto.TransactionResponse;

import java.util.List;

public interface IMedicalSupplyService {
    MedicalSupplyResponse createMedicalSupply(MedicalSupplyRequest medicalSupplyRequest);
    MedicalSupplyResponse updateMedicalSupply(MedicalSupplyUpdate medicalSupplyRequest, long id);
    void  deleteMedicalSupply(long id);
    List<MedicalSupplyResponse> getAllMedicalSupply();
    List<MedicalSupplyResponse> getAllMedicalSupplyByName(String name);
    MedicalSupplyResponse exportMedicalSupply(long id, Integer amount);
    MedicalSupplyResponse importMedicalSupply(long id, Integer amount);
    List<TransactionResponse> getDailyExportStatistics();
    List<TransactionResponse> getTopDailyExportStatistics();
}
