package com.smart.client.validate.constraint;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = FlagDeleteAspect.class)
class FlagDeleteAspectSpringTest {

    @MockBean
    private ProceedingJoinPoint joinPoint;

    @SpyBean
    private FlagDeleteAspect flagDeleteAspect;

    @Test
    void handle_ShouldReturnThisObject_WhenCalled() throws Throwable {
        // Arrange
        Object expectedObject = new Object();
        when(joinPoint.getThis()).thenReturn(expectedObject);

        // Act
        Object result = flagDeleteAspect.handle(joinPoint);

        // Assert
        assertEquals(expectedObject, result);
        verify(joinPoint, times(1)).getThis();
    }
}