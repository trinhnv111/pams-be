package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailTemplateRequestDTOTest {

    @Test
    void testNoArgsConstructor() {
        // When
        EmailTemplateRequestDTO dto = new EmailTemplateRequestDTO();

        // Then
        assertNotNull(dto);
        assertNull(dto.getCode());
        assertNull(dto.getName());
        assertNull(dto.getTemplateType());
        assertNull(dto.getStatus());
        assertNull(dto.getSubject());
        assertNull(dto.getDescription());
        assertNull(dto.getContent());
    }

    @Test
    void testAllArgsConstructor() {
        // Given
        String code = "TEMPLATE_001";
        String name = "Welcome Email";
        Integer templateType = 1;
        Integer status = 1;
        String subject = "Welcome to our service";
        String description = "Welcome email template";
        String content = "<html>Welcome {{name}}</html>";

        // When
        EmailTemplateRequestDTO dto = new EmailTemplateRequestDTO(
                code, name, templateType, status, subject, description, content
        );

        // Then
        assertEquals(code, dto.getCode());
        assertEquals(name, dto.getName());
        assertEquals(templateType, dto.getTemplateType());
        assertEquals(status, dto.getStatus());
        assertEquals(subject, dto.getSubject());
        assertEquals(description, dto.getDescription());
        assertEquals(content, dto.getContent());
    }

    @Test
    void testBuilder() {
        // When
        EmailTemplateRequestDTO dto = EmailTemplateRequestDTO.builder()
                .code("TEMPLATE_002")
                .name("Notification Email")
                .templateType(2)
                .status(0)
                .subject("Important Notification")
                .description("Notification template")
                .content("<html>Notification: {{message}}</html>")
                .build();

        // Then
        assertEquals("TEMPLATE_002", dto.getCode());
        assertEquals("Notification Email", dto.getName());
        assertEquals(2, dto.getTemplateType());
        assertEquals(0, dto.getStatus());
        assertEquals("Important Notification", dto.getSubject());
        assertEquals("Notification template", dto.getDescription());
        assertEquals("<html>Notification: {{message}}</html>", dto.getContent());
    }

    @Test
    void testSettersAndGetters() {
        // Given
        EmailTemplateRequestDTO dto = new EmailTemplateRequestDTO();

        // When
        dto.setCode("TEST_CODE");
        dto.setName("Test Template");
        dto.setTemplateType(3);
        dto.setStatus(1);
        dto.setSubject("Test Subject");
        dto.setDescription("Test Description");
        dto.setContent("Test Content");

        // Then
        assertEquals("TEST_CODE", dto.getCode());
        assertEquals("Test Template", dto.getName());
        assertEquals(3, dto.getTemplateType());
        assertEquals(1, dto.getStatus());
        assertEquals("Test Subject", dto.getSubject());
        assertEquals("Test Description", dto.getDescription());
        assertEquals("Test Content", dto.getContent());
    }

    @Test
    void testEqualsAndHashCode() {
        // Given
        EmailTemplateRequestDTO dto1 = new EmailTemplateRequestDTO();
        dto1.setCode("CODE_1");
        dto1.setName("Template 1");
        dto1.setTemplateType(1);
        dto1.setStatus(1);
        dto1.setSubject("Subject 1");
        dto1.setDescription("Desc 1");
        dto1.setContent("Content 1");

        EmailTemplateRequestDTO dto2 = new EmailTemplateRequestDTO();
        dto2.setCode("CODE_1");
        dto2.setName("Template 1");
        dto2.setTemplateType(1);
        dto2.setStatus(1);
        dto2.setSubject("Subject 1");
        dto2.setDescription("Desc 1");
        dto2.setContent("Content 1");

        EmailTemplateRequestDTO dto3 = new EmailTemplateRequestDTO();
        dto3.setCode("CODE_2");
        dto3.setName("Template 2");
        dto3.setTemplateType(2);
        dto3.setStatus(0);
        dto3.setSubject("Subject 2");
        dto3.setDescription("Desc 2");
        dto3.setContent("Content 2");

        // Then - Test equals
        assertEquals(dto1, dto1); // reflexive
        assertEquals(dto1, dto2); // same content
        assertNotEquals(dto1, dto3); // different content
        assertNotEquals(dto1, null); // not equal to null
        assertNotEquals(dto1, "some string"); // not equal to different type

        // Then - Test hashCode consistency
        assertEquals(dto1.hashCode(), dto1.hashCode()); // same object
        assertEquals(dto1.hashCode(), dto2.hashCode()); // same content
    }

    @Test
    void testToString() {
        // Given
        EmailTemplateRequestDTO dto = new EmailTemplateRequestDTO();
        dto.setCode("TEST_CODE");
        dto.setName("Test Template");
        dto.setTemplateType(1);

        // When
        String toStringResult = dto.toString();

        // Then
        assertNotNull(toStringResult);
        // Just check that toString doesn't throw exception and returns non-null
        // Don't check specific content as Lombok's toString format may vary
    }

    @Test
    void testPartialBuilder() {
        // When - build with only some fields
        EmailTemplateRequestDTO dto = EmailTemplateRequestDTO.builder()
                .code("PARTIAL_CODE")
                .name("Partial Template")
                .build();

        // Then
        assertEquals("PARTIAL_CODE", dto.getCode());
        assertEquals("Partial Template", dto.getName());
        assertNull(dto.getTemplateType());
        assertNull(dto.getStatus());
        assertNull(dto.getSubject());
        assertNull(dto.getDescription());
        assertNull(dto.getContent());
    }

    @Test
    void testFieldUpdates() {
        // Given
        EmailTemplateRequestDTO dto = new EmailTemplateRequestDTO();
        dto.setCode("INITIAL_CODE");
        dto.setName("Initial Name");

        // When - update fields
        dto.setCode("UPDATED_CODE");
        dto.setName("Updated Name");
        dto.setTemplateType(5);

        // Then
        assertEquals("UPDATED_CODE", dto.getCode());
        assertEquals("Updated Name", dto.getName());
        assertEquals(5, dto.getTemplateType());
    }

    @Test
    void testNullValues() {
        // Given
        EmailTemplateRequestDTO dto = new EmailTemplateRequestDTO();

        // When - set some fields to null
        dto.setCode(null);
        dto.setName(null);
        dto.setTemplateType(null);

        // Then
        assertNull(dto.getCode());
        assertNull(dto.getName());
        assertNull(dto.getTemplateType());
    }

    @Test
    void testIntegerBoundaries() {
        // Given
        EmailTemplateRequestDTO dto = new EmailTemplateRequestDTO();

        // When - test integer boundaries
        dto.setTemplateType(Integer.MAX_VALUE);
        dto.setStatus(Integer.MIN_VALUE);

        // Then
        assertEquals(Integer.MAX_VALUE, dto.getTemplateType());
        assertEquals(Integer.MIN_VALUE, dto.getStatus());
    }

    @Test
    void testEmptyStrings() {
        // Given
        EmailTemplateRequestDTO dto = new EmailTemplateRequestDTO();

        // When - set empty strings
        dto.setCode("");
        dto.setName("");
        dto.setSubject("");
        dto.setDescription("");
        dto.setContent("");

        // Then
        assertEquals("", dto.getCode());
        assertEquals("", dto.getName());
        assertEquals("", dto.getSubject());
        assertEquals("", dto.getDescription());
        assertEquals("", dto.getContent());
    }

    @Test
    void testBuilderWithAllFields() {
        // When
        EmailTemplateRequestDTO dto = EmailTemplateRequestDTO.builder()
                .code("BUILDER_CODE")
                .name("Builder Name")
                .templateType(10)
                .status(2)
                .subject("Builder Subject")
                .description("Builder Description")
                .content("Builder Content")
                .build();

        // Then
        assertEquals("BUILDER_CODE", dto.getCode());
        assertEquals("Builder Name", dto.getName());
        assertEquals(10, dto.getTemplateType());
        assertEquals(2, dto.getStatus());
        assertEquals("Builder Subject", dto.getSubject());
        assertEquals("Builder Description", dto.getDescription());
        assertEquals("Builder Content", dto.getContent());
    }
}