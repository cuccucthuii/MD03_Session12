package ra.kienpc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ra.kienpc.model.entity.MedicalSupply;

import java.util.List;

@Repository
public interface IMedicalSupplyRepository extends JpaRepository<MedicalSupply, Long> {
    List<MedicalSupply> findAllByIsDeletedFalse(Boolean isDeleted);

    List<MedicalSupply> findAllByNameContaining(String name);
}
