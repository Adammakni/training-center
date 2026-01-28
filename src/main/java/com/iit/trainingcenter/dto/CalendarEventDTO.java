package com.iit.trainingcenter.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEventDTO {
    private String id;
    private String title;
    private String start;
    private String end;
    private String color;
    private String room;
    private String trainer;
    private String courseCode;
}
