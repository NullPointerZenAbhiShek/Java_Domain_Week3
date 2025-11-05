package com.weIntern.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.weIntern.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> { }
