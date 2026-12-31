package com.pasheachi.repository;

import com.pasheachi.model.Need;
import com.pasheachi.model.NeedStatus;
import com.pasheachi.model.User;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NeedRepository extends JpaRepository<Need, Long> {

    List<Need> findByStatusIn(Collection<NeedStatus> statuses);

    List<Need> findByStatusOrderByCreatedAtDesc(NeedStatus status);

    List<Need> findByCreatedByOrderByCreatedAtDesc(User createdBy);

    List<Need> findByWardIgnoreCaseAndStatusIn(String ward, Collection<NeedStatus> statuses);
}
