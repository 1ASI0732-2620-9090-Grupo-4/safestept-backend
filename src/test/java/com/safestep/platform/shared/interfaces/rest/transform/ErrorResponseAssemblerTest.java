package com.safestep.platform.shared.interfaces.rest.transform;

import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.interfaces.rest.resources.ErrorResource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorResponseAssemblerTest {

    private static ErrorResource bodyOf(ResponseEntity<Object> response) {
        return (ErrorResource) response.getBody();
    }

    @AfterEach
    void clearLocale() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void toErrorResponseFromApplicationErrorUsesDefaultBundleMessage() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);

        var error = ApplicationError.notFound("Profile", "123");
        var response = ErrorResponseAssembler.toErrorResponseFromApplicationError(error);

        assertEquals(404, response.getStatusCode().value());
        assertEquals("PROFILE_NOT_FOUND", bodyOf(response).code());
        assertEquals("Profile not found", bodyOf(response).message());
    }

    @Test
    void toErrorResponseFromApplicationErrorUsesSpanishBundleMessage() {
        LocaleContextHolder.setLocale(new Locale("es"));

        var error = ApplicationError.conflict("User", "Username already exists");
        var response = ErrorResponseAssembler.toErrorResponseFromApplicationError(error);

        assertEquals(409, response.getStatusCode().value());
        assertEquals("USER_CONFLICT", bodyOf(response).code());
        assertEquals("El usuario ya existe", bodyOf(response).message());
    }

    @Test
    void toErrorResponseFromApplicationErrorFallsBackToCategoryKeyWhenSpecificIsMissing() {
        LocaleContextHolder.setLocale(new Locale("es"));

        var error = ApplicationError.notFound("Course", "42");
        var response = ErrorResponseAssembler.toErrorResponseFromApplicationError(error);

        assertEquals(404, response.getStatusCode().value());
        assertEquals("COURSE_NOT_FOUND", bodyOf(response).code());
        assertEquals("Recurso no encontrado", bodyOf(response).message());
    }
}
