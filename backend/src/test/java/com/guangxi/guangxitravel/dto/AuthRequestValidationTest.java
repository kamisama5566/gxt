package com.guangxi.guangxitravel.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuthRequestValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void loginRequestRequiresUsernameAndPassword() {
        LoginRequest request = new LoginRequest();
        request.setUsername("");
        request.setPassword("");

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("username", "password");
    }

    @Test
    void registerRequestValidatesCommonUserFields() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("ab");
        request.setPassword("123");
        request.setEmail("not-an-email");
        request.setPhone("12345");

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("username", "password", "email", "phone");
    }
}
