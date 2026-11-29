package com.example.exam_system.configuration.exception.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordConstrain implements ConstraintValidator<PasswordValidation, String> {

    private String regex = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$";


    @Override
    public void initialize(PasswordValidation constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // null / rỗng do @NotEmpty (hoặc service) kiểm tra; ở đây chỉ kiểm tra định dạng
        if (value == null || value.isEmpty()) {
            return true;
        }
        return value.matches(regex);
    }
}
