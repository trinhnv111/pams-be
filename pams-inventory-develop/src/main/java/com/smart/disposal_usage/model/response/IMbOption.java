package com.smart.disposal_usage.model.response;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class IMbOption<T> {
    private String value;
    private String label;
    private String color;
    private String bgColor;
    private T data;
}
