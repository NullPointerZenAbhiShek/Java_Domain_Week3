package com.weIntern.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.weIntern.entity.Question;
import com.weIntern.entity.Quiz;
import com.weIntern.repository.QuizRepository;

@Service
public class QuizService {

    @Autowired
    private QuizRepository quizRepo;

    // Return all quizzes
    public List<Quiz> getAllQuizzes() {
        return quizRepo.findAll();
    }

    // Return a quiz by id (used by controller)
    public Quiz getQuizById(Long id) {
        Optional<Quiz> opt = quizRepo.findById(id);
        return opt.orElse(null);
    }

    /**
     * Robust scoring:
     * - supports correctAnswer saved as "A"/"B"/"C"/"D" OR the actual option text
     * - normalizes whitespace and case
     */
    public int calculateScore(List<Question> questions, List<String> answers) {
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);

            // derive canonical correct letter (A/B/C/D) if possible
            String correctLetter = deriveLetterFromCorrectRaw(q.getCorrectAnswer(), q);

            // get user answer (may be null or empty)
            String userRaw = (i < answers.size()) ? answers.get(i) : null;
            if (userRaw == null) continue;
            userRaw = userRaw.trim();
            if (userRaw.isEmpty()) continue;

            // if user sent single letter -> use that, else try map option text -> letter
            String userLetter;
            if (userRaw.length() == 1) userLetter = userRaw.toUpperCase();
            else userLetter = mapOptionTextToLetter(userRaw, q);

            // final compare (if both letters available)
            if (userLetter != null && correctLetter != null && userLetter.equalsIgnoreCase(correctLetter)) {
                score++;
            } else {
                // fallback: if correctRaw is a full text and equals user text (normalized)
                String correctRaw = q.getCorrectAnswer();
                if (correctRaw != null && normalize(correctRaw).equalsIgnoreCase(normalize(userRaw))) {
                    score++;
                }
            }
        }
        return score;
    }

    // map an option text (or user-submitted full text) to A/B/C/D if matches one of the options
    private String mapOptionTextToLetter(String text, Question q) {
        if (text == null) return null;
        String norm = normalize(text);
        if (norm.equalsIgnoreCase(normalize(q.getOptionA()))) return "A";
        if (norm.equalsIgnoreCase(normalize(q.getOptionB()))) return "B";
        if (norm.equalsIgnoreCase(normalize(q.getOptionC()))) return "C";
        if (norm.equalsIgnoreCase(normalize(q.getOptionD()))) return "D";
        return null;
    }

    // derive canonical letter from stored correctAnswer (either already A/B/C/D or matches option text)
    private String deriveLetterFromCorrectRaw(String correctRaw, Question q) {
        if (correctRaw == null) return null;
        String trimmed = correctRaw.trim();
        if (trimmed.length() == 1) return trimmed.toUpperCase();
        // try map to option texts
        return mapOptionTextToLetter(trimmed, q);
    }

    private String normalize(String s) {
        if (s == null) return "";
        return s.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}
