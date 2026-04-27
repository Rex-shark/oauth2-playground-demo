package org.example.backend.repository;

import org.example.backend.model.LoginHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {

    List<LoginHistory> findByUserIdOrderByLoginTimeDesc(Long userId, Pageable pageable);

    List<LoginHistory> findByUserIdAndLoginTimeAfter(Long userId, LocalDateTime time);

    long countByUserIdAndSuccessAndLoginTimeAfter(Long userId, Boolean success, LocalDateTime time);
}
