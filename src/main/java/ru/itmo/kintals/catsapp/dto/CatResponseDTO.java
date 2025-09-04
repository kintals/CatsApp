package ru.itmo.kintals.catsapp.dto;

import ru.itmo.kintals.catsapp.entity.Color;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CatResponseDTO {
    private Long id;
    private String name;
    private LocalDate birthDate;
    private String breed;
    private Color color;
    private Integer tailLength;
    private Long ownerId;
    private int friendCount;
}
