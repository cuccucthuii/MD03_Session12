package ra.kienpc.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ra.kienpc.exception.MethodArgumentNotValidException;
import ra.kienpc.exception.ResourceNotFoundException;
import ra.kienpc.model.dto.MedicalSupplyRequest;
import ra.kienpc.model.dto.MedicalSupplyResponse;
import ra.kienpc.model.dto.MedicalSupplyUpdate;
import ra.kienpc.model.dto.TransactionResponse;
import ra.kienpc.model.entity.MedicalSupply;
import ra.kienpc.model.entity.Transaction;
import ra.kienpc.repository.IMedicalSupplyRepository;
import ra.kienpc.repository.ITransactionRepository;
import ra.kienpc.service.IMedicalSupplyService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class MedicalSupplyServiceImpl implements IMedicalSupplyService {
    @Autowired
    private IMedicalSupplyRepository medicalSupplyRepository;
    @Autowired
    private ITransactionRepository transactionRepository;
    private static final Logger historyLogger =
            LoggerFactory.getLogger("inventory-history");

    @Override
    public MedicalSupplyResponse createMedicalSupply(MedicalSupplyRequest request) {
        MedicalSupply medicalSupply = MedicalSupply.builder()
                .name(request.getName())
                .specification(request.getSpecification())
                .provider(request.getProvider())
                .build();
        medicalSupply.setQuantity(0);
        medicalSupply.setIsDeleted(false);
        medicalSupplyRepository.save(medicalSupply);
        log.info("Đã tạo mới vật tư: tên vật tư {} với ID {}", medicalSupply.getName(), medicalSupply.getId());
        return MedicalSupplyResponse.builder()
                .id(medicalSupply.getId())
                .name(medicalSupply.getName())
                .specification(medicalSupply.getSpecification())
                .provider(medicalSupply.getProvider())
                .isDeleted(false)
                .build();
    }

    @Override
    public MedicalSupplyResponse updateMedicalSupply(MedicalSupplyUpdate request, long id) {
        MedicalSupply medicalSupply = medicalSupplyRepository.getById(id);
        if (medicalSupply == null) {
            throw new ResourceNotFoundException("Medical Supply id " + id + " not found");
        }
        if (request.getId() != null || request.getQuantity() != null) {
            log.warn("Client cố tình gửi dữ liệu cấm khi update supply ID {}: id={}, quantity={}",
                    id, request.getId(), request.getQuantity());
            throw new MethodArgumentNotValidException("Không được phép cập nhật id hoặc quantity");
        }

        medicalSupply.setName(request.getName());
        medicalSupply.setSpecification(request.getSpecification());
        medicalSupply.setProvider(request.getProvider());

        medicalSupplyRepository.save(medicalSupply);

        return MedicalSupplyResponse.builder()
                .id(medicalSupply.getId())
                .name(medicalSupply.getName())
                .specification(medicalSupply.getSpecification())
                .provider(medicalSupply.getProvider())
                .isDeleted(false)
                .build();
    }

    @Override
    public void deleteMedicalSupply(long id) {
        MedicalSupply medicalSupply = medicalSupplyRepository.getById(id);
        if (medicalSupply == null || medicalSupply.getIsDeleted() == true) {
            throw new ResourceNotFoundException("Medical Supply id " + id + " not found");
        }
        medicalSupply.setIsDeleted(true);
        medicalSupplyRepository.save(medicalSupply);
    }

    @Override
    public List<MedicalSupplyResponse> getAllMedicalSupply() {
        List<MedicalSupply> medicalSupplyList = medicalSupplyRepository.findAllByIsDeletedFalse(Boolean.FALSE);
        log.debug("Total medical supplies fetched from DB: {}", medicalSupplyList.size());
        return medicalSupplyList.stream()
                .map(list -> MedicalSupplyResponse.builder()
                        .id(list.getId())
                        .name(list.getName())
                        .specification(list.getSpecification())
                        .provider(list.getProvider())
                        .quantity(list.getQuantity())
                        .isDeleted(list.getIsDeleted())
                        .build()).toList();
    }

    @Override
    public List<MedicalSupplyResponse> getAllMedicalSupplyByName(String name) {
        List<MedicalSupply> medicalSupplyList = medicalSupplyRepository.findAllByNameContaining(name);
        if (medicalSupplyList == null || medicalSupplyList.isEmpty()) {
            log.info("No Medical Supply found with name " + name);
            return Collections.emptyList();
        }
        return medicalSupplyList.stream()
                .map(list -> MedicalSupplyResponse.builder()
                        .id(list.getId())
                        .name(list.getName())
                        .specification(list.getSpecification())
                        .provider(list.getProvider())
                        .quantity(list.getQuantity())
                        .isDeleted(list.getIsDeleted())
                        .build()).toList();
    }

    @Override
    public MedicalSupplyResponse exportMedicalSupply(long id, Integer amount) {
        MedicalSupply medicalSupply = medicalSupplyRepository.getById(id);
        if (medicalSupply == null || medicalSupply.getIsDeleted() == true) {
            throw new ResourceNotFoundException("Medical Supply id " + id + " not found");
        }

        if (medicalSupply.getQuantity() < amount) {
            log.error("Thất bại khi xuất kho ID {}: Yêu cầu {}, hiện có {}",
                    id, amount, medicalSupply.getQuantity());
            throw new MethodArgumentNotValidException("Medical Supply quantity exceeds amount");
        }
            // trừ tồn kho
            medicalSupply.setQuantity(medicalSupply.getQuantity() - amount);
            medicalSupplyRepository.save(medicalSupply);
            // Lưu transaction
            Transaction transaction = Transaction.builder()
                    .amount(amount)
                    .type("EXPORT")
                    .createdAt(LocalDateTime.now())
                    .supply(medicalSupply)
                    .build();
            transactionRepository.save(transaction);

            return MedicalSupplyResponse.builder()
                    .id(medicalSupply.getId())
                    .name(medicalSupply.getName())
                    .specification(medicalSupply.getSpecification())
                    .provider(medicalSupply.getProvider())
                    .quantity(amount)
                    .isDeleted(false)
                    .build();

    }

    @Override
    public MedicalSupplyResponse importMedicalSupply(long id, Integer amount) {
        MedicalSupply medicalSupply = medicalSupplyRepository.getById(id);
        if (medicalSupply == null || medicalSupply.getIsDeleted() == true) {
            throw new ResourceNotFoundException("Medical Supply id " + id + " not found");
        }
        medicalSupply.setQuantity(medicalSupply.getQuantity() + amount);
        medicalSupplyRepository.save(medicalSupply);
        // Luu transaction
        Transaction transaction = Transaction.builder()
                .amount(amount)
                .type("IMPORT")
                .createdAt(LocalDateTime.now())
                .supply(medicalSupply)
                .build();
        transactionRepository.save(transaction);
        historyLogger.info("Nhập kho ID {}, số lượng +{}, tồn cũ {}",
                id, amount, medicalSupply.getQuantity() - amount);

        return MedicalSupplyResponse.builder()
                .id(medicalSupply.getId())
                .name(medicalSupply.getName())
                .specification(medicalSupply.getSpecification())
                .provider(medicalSupply.getProvider())
                .quantity(medicalSupply.getQuantity())
                .isDeleted(false)
                .build();
    }

    @Override
    public List<TransactionResponse> getDailyExportStatistics() {
        log.info("Bắt đầu chạy thống kê xuất kho trong ngày: {}", LocalDateTime.now());
        List<TransactionResponse> responses = transactionRepository.getDailyExportStatistics();
        log.info("Hoàn thành thống kê xuất kho trong ngày, tổng {} bản ghi", responses.size());
        return responses;
    }

    @Override
    public List<TransactionResponse> getTopDailyExportStatistics() {
        Pageable pageable = PageRequest.of(0, 1);
        List<TransactionResponse> responses = transactionRepository.getTopDailyExportStatistics(pageable);
        if (responses.size() < 1) {
            throw new ResourceNotFoundException("Chưa có dữ liệu giao dịch để thống kê");
        }
        return responses;
    }
}
