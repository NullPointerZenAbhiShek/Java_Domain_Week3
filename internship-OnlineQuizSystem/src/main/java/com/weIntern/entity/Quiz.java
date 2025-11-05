package com.weIntern.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "quiz")
public class Quiz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    /**
     * Using @OrderBy("id ASC") returns questions in a deterministic order by their id.
     * This avoids needing a separate order index column and fixes the "null index" Hibernate error.
     */
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "quiz_id")
    @OrderBy("id ASC")
    private List<Question> questions;
}
