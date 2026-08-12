// dto/WeatherResponseDto.java
package com.example.weatherapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeatherResponseDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String city;
    private double temp;
    private double feelsLike;
    private double humidity;
    private String conditions;
    private String description;
}