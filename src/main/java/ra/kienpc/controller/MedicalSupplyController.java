package ra.kienpc.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.kienpc.model.dto.MedicalSupplyRequest;
import ra.kienpc.model.dto.MedicalSupplyResponse;
import ra.kienpc.model.dto.MedicalSupplyUpdate;
import ra.kienpc.model.dto.TransactionResponse;
import ra.kienpc.service.IMedicalSupplyService;
import ra.kienpc.utils.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/api.kienpc.com/v1/supplies")
public class MedicalSupplyController {
    @Autowired
    private IMedicalSupplyService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicalSupplyResponse>>> getAllMedicalSupply(){
        List<MedicalSupplyResponse> responses = service.getAllMedicalSupply();
        ApiResponse<List<MedicalSupplyResponse>> apiResponse = new ApiResponse<>(201, "success", responses);
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<MedicalSupplyResponse>>> getAllMedicalSupplyByName(@Valid @RequestParam("name") String name){
        List<MedicalSupplyResponse> responses = service.getAllMedicalSupplyByName(name);
        ApiResponse<List<MedicalSupplyResponse>> apiResponse = new ApiResponse<>(200, "success", responses);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MedicalSupplyResponse>> createMedicalSupply(@Valid @RequestBody MedicalSupplyRequest request) {
        MedicalSupplyResponse response = service.createMedicalSupply(request);
        ApiResponse<MedicalSupplyResponse> apiResponse = new ApiResponse<>(201,"Create Success", response);
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);//201
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicalSupplyResponse>> updateMedicalSupply(@Valid @RequestBody MedicalSupplyUpdate request, @PathVariable long id) {
        MedicalSupplyResponse response = service.updateMedicalSupply(request,id);
        ApiResponse<MedicalSupplyResponse> apiResponse = new ApiResponse<>(200,"Update Success", response);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?>  deleteMedicalSupply(@PathVariable long id) {
        service.deleteMedicalSupply(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{id}/export")
    public ResponseEntity<ApiResponse<MedicalSupplyResponse>> exportMedicalSupply(@Valid @PathVariable long id, @RequestBody int amount) {
        MedicalSupplyResponse response = service.exportMedicalSupply(id,amount);
        ApiResponse<MedicalSupplyResponse> apiResponse = new ApiResponse<>(200,"Update Success", response);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PatchMapping("/{id}/import")
    public ResponseEntity<ApiResponse<MedicalSupplyResponse>>  importMedicalSupply(@Valid @PathVariable long id, @RequestBody int amount) {
        MedicalSupplyResponse response = service.importMedicalSupply(id,amount);
        ApiResponse<MedicalSupplyResponse> apiResponse = new ApiResponse<>(200,"Update Success", response);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/statistics/daily-export")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getDailyExportStatistics() {
        List<TransactionResponse> responses = service.getDailyExportStatistics();
        ApiResponse<List<TransactionResponse>> apiResponse = new ApiResponse<>(200, "success", responses);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/statistics/top-export")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTopDailyExportStatistics() {
        List<TransactionResponse> responses = service.getTopDailyExportStatistics();
        ApiResponse<List<TransactionResponse>> apiResponse = new ApiResponse<>(200, "success", responses);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }
}
