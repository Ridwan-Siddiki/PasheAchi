package com.pasheachi.repository;

import com.pasheachi.model.Pledge;
import com.pasheachi.model.PledgeStatus;
import com.pasheachi.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PledgeRepository extends JpaRepository<Pledge, Long> {

    List<Pledge> findByDonorOrderByCreatedAtDesc(User donor);

    List<Pledge> findByNeedCreatedByOrderByCreatedAtDesc(User ngo);

    List<Pledge> findByNeedIdOrderByCreatedAtDesc(Long needId);

    @Query("SELECT COALESCE(SUM(p.quantity), 0) FROM Pledge p WHERE p.need.id = :needId AND p.status = :status")
    int sumQuantityByNeedIdAndStatus(@Param("needId") Long needId, @Param("status") PledgeStatus status);
}
