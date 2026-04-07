package com.rayeva.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.rayeva.ai.model.AIlog;

public interface LogRepository extends JpaRepository<AIlog, Long> {
}
