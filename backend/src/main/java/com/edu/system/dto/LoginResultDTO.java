package com.edu.system.dto;

import lombok.Data;

@Data
public class LoginResultDTO {
    private Long userId;
    private String username;
    private String name;
    private String role;
    private String token;
    private String department;
}
