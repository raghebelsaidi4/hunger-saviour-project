package com.hunger.saviour.portal.handler;

import com.hunger.saviour.portal.dto.ResponseDTO;
import com.hunger.saviour.portal.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class ApiGatewayHandlerTest {

    private ApiGatewayHandler apiGatewayHandler;

    @BeforeEach
    void setUp() {
        apiGatewayHandler = new ApiGatewayHandler();
    }

    @Test
    void shouldReturnUnauthorizedResponse() {

        // Arrange
        UnauthorizedException exception =
                new UnauthorizedException("Invalid token");

        // Act
        ResponseEntity<ResponseDTO> response =
                apiGatewayHandler.unauthorizedException(exception);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                "Invalid token",
                response.getBody().getErrorMessage()
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                response.getBody().getStatusCodeDescription()
        );

        assertNotNull(response.getBody().getTimeStamp());
    }
}