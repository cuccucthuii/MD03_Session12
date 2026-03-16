package ra.kienpc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ra.kienpc.model.dto.TransactionResponse;
import ra.kienpc.model.entity.Transaction;

import java.util.List;
import java.util.Optional;

@Repository
public interface ITransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("""
    select new ra.kienpc.model.dto.TransactionResponse(
        t.supply.id,
        t.supply.name,
        sum(t.amount)
    )
    from Transaction t
    where t.type = 'EXPORT'
    and FUNCTION('DATE', t.createdAt) = CURRENT_DATE
    group by t.supply.id, t.supply.name
""")
    List<TransactionResponse> getDailyExportStatistics();

    @Query("""
    select new ra.kienpc.model.dto.TransactionResponse(
        t.supply.id,
        t.supply.name,
        sum(t.amount)
    )
    from Transaction t
    where t.type = 'EXPORT'
    group by t.supply.id, t.supply.name
    order by sum(t.amount) desc 
""")
    List<TransactionResponse> getTopDailyExportStatistics(Pageable pageable); // Để lấy ra giới hạn của 1 request
}
