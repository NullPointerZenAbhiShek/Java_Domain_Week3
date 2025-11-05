package com.weIntern.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.weIntern.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> { }

