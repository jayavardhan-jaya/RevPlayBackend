package com.revplay.analytics.repository;

import com.revplay.analytics.entity.UserStatisticsEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStatisticsRepository extends JpaRepository<UserStatisticsEntity, Long> {

    Optional<UserStatisticsEntity> findByUserId(Long userId);
}



