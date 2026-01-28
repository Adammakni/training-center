package com.iit.trainingcenter.dto;

import lombok.Data;

@Data
public class TrainerRegistrationDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String speciality;
    private String username;
    private String password;
}
