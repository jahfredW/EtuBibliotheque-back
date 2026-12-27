package com.openclassrooms.etudiant.handler;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.context.request.ServletWebRequest;

import static org.assertj.core.api.Assertions.assertThat;

// Les deux cas qu'aucune route ne permet de provoquer
class RestExceptionHandlerTest {

    private final RestExceptionHandler handler = new RestExceptionHandler();
    private final ServletWebRequest request = new ServletWebRequest(new MockHttpServletRequest());

    // un accès interdit donne 403
    @Test
    void accessDeniedGives403() {
        assertThat(handler.handleForbiddenException(new AccessDeniedException("non"), request).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    // une erreur imprévue donne 500 sans détail interne
    @Test
    void unexpectedErrorGives500WithoutDetails() {
        var response = handler.handleException(new RuntimeException("détail interne"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isEqualTo("Internal Server error");
    }
}
