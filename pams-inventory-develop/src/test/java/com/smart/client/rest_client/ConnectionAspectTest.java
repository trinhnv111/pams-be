package com.smart.client.rest_client;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectionAspectTest {

    private MeterRegistry meterRegistry;
    private ConnectionAspect connectionAspect;
    private ProceedingJoinPoint proceedingJoinPoint;
    private Timer timer;

    @BeforeEach
    void setUp() throws Exception {
        // Use a real MeterRegistry instead of mocking
        meterRegistry = new SimpleMeterRegistry();
        proceedingJoinPoint = mock(ProceedingJoinPoint.class);

        // Create the aspect instance
        connectionAspect = new ConnectionAspect(meterRegistry);

        // Get the timer from the aspect using reflection for verification
        Field timerField = ConnectionAspect.class.getDeclaredField("connectionCreationTimer");
        timerField.setAccessible(true);
        timer = (Timer) timerField.get(connectionAspect);
    }

    @Test
    void testConstructor() {
        // Given
        MeterRegistry registry = new SimpleMeterRegistry();

        // When
        ConnectionAspect aspect = new ConnectionAspect(registry);

        // Then
        assertNotNull(aspect);

        // Verify the timer was created with the correct name and description
        Timer createdTimer = registry.find("http.connections.created.time").timer();
        assertNotNull(createdTimer);
    }

    @Test
    void testProfileConnection_Success() throws Throwable {
        // Given
        Object expectedResult = "connection-result";

        when(proceedingJoinPoint.proceed()).thenReturn(expectedResult);

        // When
        Object result = connectionAspect.profileConnection(proceedingJoinPoint);

        // Then
        assertEquals(expectedResult, result);
        verify(proceedingJoinPoint).proceed();

        // Verify timer was used (count should be 1)
        assertEquals(1, timer.count());
    }

    @Test
    void testProfileConnection_WithException() throws Throwable {
        // Given
        RuntimeException expectedException = new RuntimeException("Test exception");

        when(proceedingJoinPoint.proceed()).thenThrow(expectedException);

        // When & Then
        RuntimeException thrownException = assertThrows(RuntimeException.class,
                () -> connectionAspect.profileConnection(proceedingJoinPoint));

        assertEquals("Problem occured during timing of connection", thrownException.getMessage());
        assertEquals(expectedException, thrownException.getCause());
        verify(proceedingJoinPoint).proceed();

        // Timer should still record the failed call
        assertEquals(1, timer.count());
    }



    @Test
    void testProfileConnection_WithZeroValues() throws Throwable {
        // Given
        Object expectedResult = "result";
        when(proceedingJoinPoint.proceed()).thenReturn(expectedResult);

        // When - call multiple times to ensure no NPE with zero values
        Object result1 = connectionAspect.profileConnection(proceedingJoinPoint);
        Object result2 = connectionAspect.profileConnection(proceedingJoinPoint);

        // Then
        assertEquals(expectedResult, result1);
        assertEquals(expectedResult, result2);
        assertEquals(2, timer.count());
    }


    @Test
    void testAroundAnnotationPointcut() throws NoSuchMethodException {
        // Verify that the profileConnection method has the Around annotation with correct pointcut
        var method = ConnectionAspect.class.getMethod("profileConnection", ProceedingJoinPoint.class);
        var aroundAnnotation = method.getAnnotation(org.aspectj.lang.annotation.Around.class);

        assertNotNull(aroundAnnotation);
        assertEquals("execution(* org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager.connect(..)))",
                aroundAnnotation.value());
    }

    @Test
    void testProfileConnection_CallableExecution() throws Throwable {
        // Test that the Callable passed to timer.recordCallable executes properly
        // Given
        Object expectedResult = "callable-result";
        when(proceedingJoinPoint.proceed()).thenReturn(expectedResult);

        // When
        Object result = connectionAspect.profileConnection(proceedingJoinPoint);

        // Then
        assertEquals(expectedResult, result);
        verify(proceedingJoinPoint).proceed();
    }

    @Test
    void testProfileConnection_ExceptionWrapping() throws Throwable {
        // Test that exceptions are properly wrapped
        // Given
        Exception originalException = new Exception("Original error");
        when(proceedingJoinPoint.proceed()).thenThrow(originalException);

        // When & Then
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> connectionAspect.profileConnection(proceedingJoinPoint));

        assertEquals("Problem occured during timing of connection", thrown.getMessage());
        assertEquals(originalException, thrown.getCause());
    }

    @Test
    void testConstructorWithNullMeterRegistry() {
        // Test that constructor handles null gracefully
        assertThrows(NullPointerException.class, () -> new ConnectionAspect(null));
    }

    @Test
    void testProfileConnection_MultipleInvocations() throws Throwable {
        // Given
        Object expectedResult = "result";
        when(proceedingJoinPoint.proceed()).thenReturn(expectedResult);

        // When - call multiple times
        for (int i = 0; i < 5; i++) {
            Object result = connectionAspect.profileConnection(proceedingJoinPoint);
            assertEquals(expectedResult, result);
        }

        // Then
        verify(proceedingJoinPoint, times(5)).proceed();
        assertEquals(5, timer.count());
    }

    @Test
    void testTimerRegistration() {
        // Verify that the timer is properly registered in the meter registry
        Timer registeredTimer = meterRegistry.find("http.connections.created.time").timer();
        assertNotNull(registeredTimer);
        assertEquals("Time it took to create a new connection", registeredTimer.getId().getDescription());
    }


}