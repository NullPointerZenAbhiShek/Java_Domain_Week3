package com.weIntern.dto;
import java.util.List;
import lombok.Data;

@Data
public class UserAnswerDTO {
    private String username;
    private List<String> answers;
}