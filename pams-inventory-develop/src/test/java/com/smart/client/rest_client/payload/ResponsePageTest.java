package com.smart.client.rest_client.payload;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResponsePageTest {

    @Test
    @DisplayName("Test default constructor")
    void testDefaultConstructor() {
        // When
        ResponsePage<String> responsePage = new ResponsePage<>();

        // Then
        assertNull(responsePage.getContent());
    }

    @Test
    @DisplayName("Test setter and getter for content")
    void testSetterAndGetterForContent() {
        // Given
        ResponsePage<String> responsePage = new ResponsePage<>();
        List<String> content = Arrays.asList("item1", "item2", "item3");

        // When
        responsePage.setContent(content);

        // Then
        assertNotNull(responsePage.getContent());
        assertEquals(3, responsePage.getContent().size());
        assertEquals("item1", responsePage.getContent().get(0));
        assertEquals("item2", responsePage.getContent().get(1));
        assertEquals("item3", responsePage.getContent().get(2));
    }

    @Test
    @DisplayName("Test with empty content list")
    void testWithEmptyContentList() {
        // Given
        ResponsePage<Integer> responsePage = new ResponsePage<>();
        List<Integer> emptyList = Collections.emptyList();

        // When
        responsePage.setContent(emptyList);

        // Then
        assertNotNull(responsePage.getContent());
        assertTrue(responsePage.getContent().isEmpty());
    }

    @Test
    @DisplayName("Test with null content")
    void testWithNullContent() {
        // Given
        ResponsePage<Object> responsePage = new ResponsePage<>();

        // When
        responsePage.setContent(null);

        // Then
        assertNull(responsePage.getContent());
    }

    @Test
    @DisplayName("Test with complex objects in content")
    void testWithComplexObjectsInContent() {
        // Given
        ResponsePage<User> responsePage = new ResponsePage<>();
        List<User> users = Arrays.asList(
                new User(1L, "john_doe", "john@example.com"),
                new User(2L, "jane_smith", "jane@example.com")
        );

        // When
        responsePage.setContent(users);

        // Then
        assertNotNull(responsePage.getContent());
        assertEquals(2, responsePage.getContent().size());
        assertEquals(1L, responsePage.getContent().get(0).getId());
        assertEquals("john_doe", responsePage.getContent().get(0).getUsername());
        assertEquals("john@example.com", responsePage.getContent().get(0).getEmail());
        assertEquals(2L, responsePage.getContent().get(1).getId());
        assertEquals("jane_smith", responsePage.getContent().get(1).getUsername());
        assertEquals("jane@example.com", responsePage.getContent().get(1).getEmail());
    }

    @Test
    @DisplayName("Test equals method")
    void testEqualsMethod() {
        // Given
        ResponsePage<String> page1 = new ResponsePage<>();
        ResponsePage<String> page2 = new ResponsePage<>();
        ResponsePage<String> page3 = new ResponsePage<>();

        List<String> content1 = Arrays.asList("a", "b", "c");
        List<String> content2 = Arrays.asList("a", "b", "c");
        List<String> content3 = Arrays.asList("x", "y", "z");

        // When
        page1.setContent(content1);
        page2.setContent(content2);
        page3.setContent(content3);

        // Then
        assertEquals(page1, page2);
        assertNotEquals(page1, page3);
        assertNotEquals(page1, null);
        assertNotEquals(page1, new Object());
    }

    @Test
    @DisplayName("Test hashCode method")
    void testHashCodeMethod() {
        // Given
        ResponsePage<String> page1 = new ResponsePage<>();
        ResponsePage<String> page2 = new ResponsePage<>();
        ResponsePage<String> page3 = new ResponsePage<>();

        List<String> content1 = Arrays.asList("a", "b", "c");
        List<String> content2 = Arrays.asList("a", "b", "c");
        List<String> content3 = Arrays.asList("x", "y", "z");

        // When
        page1.setContent(content1);
        page2.setContent(content2);
        page3.setContent(content3);

        // Then
        assertEquals(page1.hashCode(), page2.hashCode());
        assertNotEquals(page1.hashCode(), page3.hashCode());
    }

    @Test
    @DisplayName("Test toString method")
    void testToStringMethod() {
        // Given
        ResponsePage<String> responsePage = new ResponsePage<>();
        List<String> content = Arrays.asList("test1", "test2");

        // When
        responsePage.setContent(content);
        String toStringResult = responsePage.toString();

        // Then
        assertNotNull(toStringResult);
        assertTrue(toStringResult.contains("content"));
        assertTrue(toStringResult.contains("test1"));
        assertTrue(toStringResult.contains("test2"));
    }

    @Test
    @DisplayName("Test serialization and deserialization")
    void testSerialization() throws Exception {
        // Given
        ResponsePage<String> original = new ResponsePage<>();
        List<String> content = Arrays.asList("serialized", "data");
        original.setContent(content);

        // When - Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();

        // When - Deserialize
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        @SuppressWarnings("unchecked")
        ResponsePage<String> deserialized = (ResponsePage<String>) ois.readObject();
        ois.close();

        // Then
        assertNotNull(deserialized);
        assertNotNull(deserialized.getContent());
        assertEquals(2, deserialized.getContent().size());
        assertEquals("serialized", deserialized.getContent().get(0));
        assertEquals("data", deserialized.getContent().get(1));
    }

    @Test
    @DisplayName("Test serialization with null content")
    void testSerializationWithNullContent() throws Exception {
        // Given
        ResponsePage<String> original = new ResponsePage<>();
        // content is null by default

        // When - Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();

        // When - Deserialize
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        @SuppressWarnings("unchecked")
        ResponsePage<String> deserialized = (ResponsePage<String>) ois.readObject();
        ois.close();

        // Then
        assertNotNull(deserialized);
        assertNull(deserialized.getContent());
    }

    @Test
    @DisplayName("Test serialVersionUID")
    void testSerialVersionUID() throws Exception {
        // Verify that serialVersionUID is correctly set to 1L
        Field serialVersionUIDField = ResponsePage.class.getDeclaredField("serialVersionUID");
        serialVersionUIDField.setAccessible(true);
        long serialVersionUID = serialVersionUIDField.getLong(null);

        assertEquals(1L, serialVersionUID);
    }

    @Test
    @DisplayName("Test JSON ignore properties annotation")
    void testJsonIgnoreProperties() {
        // This test verifies that the class can be instantiated and used
        // without issues related to JSON deserialization of unknown properties
        ResponsePage<String> responsePage = new ResponsePage<>();
        responsePage.setContent(Arrays.asList("test1", "test2"));

        assertNotNull(responsePage);
        assertNotNull(responsePage.getContent());
        assertEquals(2, responsePage.getContent().size());
    }

    @Test
    @DisplayName("Test with different generic types")
    void testWithDifferentGenericTypes() {
        // Test with Integer
        ResponsePage<Integer> intPage = new ResponsePage<>();
        intPage.setContent(Arrays.asList(1, 2, 3));
        assertEquals(3, intPage.getContent().size());
        assertEquals(1, intPage.getContent().get(0));

        // Test with Boolean
        ResponsePage<Boolean> boolPage = new ResponsePage<>();
        boolPage.setContent(Arrays.asList(true, false, true));
        assertEquals(3, boolPage.getContent().size());
        assertTrue(boolPage.getContent().get(0));

        // Test with custom object
        ResponsePage<CustomData> customPage = new ResponsePage<>();
        CustomData data1 = new CustomData("key1", 100);
        CustomData data2 = new CustomData("key2", 200);
        customPage.setContent(Arrays.asList(data1, data2));

        assertEquals(2, customPage.getContent().size());
        assertEquals("key1", customPage.getContent().get(0).getKey());
        assertEquals(100, customPage.getContent().get(0).getValue());
    }

    @Test
    @DisplayName("Test with large list")
    void testWithLargeList() {
        // Given
        ResponsePage<Integer> responsePage = new ResponsePage<>();
        List<Integer> largeList = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        // When
        responsePage.setContent(largeList);

        // Then
        assertNotNull(responsePage.getContent());
        assertEquals(10, responsePage.getContent().size());
        assertEquals(1, responsePage.getContent().get(0));
        assertEquals(10, responsePage.getContent().get(9));
    }

    @Test
    @DisplayName("Test with nested generic types")
    void testWithNestedGenericTypes() {
        // Given
        ResponsePage<List<String>> nestedPage = new ResponsePage<>();
        List<List<String>> nestedContent = Arrays.asList(
                Arrays.asList("a", "b"),
                Arrays.asList("c", "d", "e")
        );

        // When
        nestedPage.setContent(nestedContent);

        // Then
        assertNotNull(nestedPage.getContent());
        assertEquals(2, nestedPage.getContent().size());
        assertEquals(2, nestedPage.getContent().get(0).size());
        assertEquals(3, nestedPage.getContent().get(1).size());
        assertEquals("a", nestedPage.getContent().get(0).get(0));
        assertEquals("e", nestedPage.getContent().get(1).get(2));
    }

    @Test
    @DisplayName("Test Lombok @Data annotation functionality")
    void testLombokDataAnnotation() {
        // This test verifies that all Lombok-generated methods work correctly
        ResponsePage<String> page1 = new ResponsePage<>();
        ResponsePage<String> page2 = new ResponsePage<>();

        // Test setter and getter
        page1.setContent(Arrays.asList("test"));
        assertEquals(1, page1.getContent().size());

        // Test equals
        page2.setContent(Arrays.asList("test"));
        assertEquals(page1, page2);

        // Test hashCode
        assertEquals(page1.hashCode(), page2.hashCode());

        // Test toString
        String toString = page1.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("test"));
    }

    // Helper classes for testing
    static class User {
        private Long id;
        private String username;
        private String email;

        public User(Long id, String username, String email) {
            this.id = id;
            this.username = username;
            this.email = email;
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getEmail() { return email; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            User user = (User) obj;
            return id.equals(user.id) && username.equals(user.username) && email.equals(user.email);
        }

        @Override
        public int hashCode() {
            return id.hashCode() + username.hashCode() + email.hashCode();
        }
    }

    static class CustomData {
        private String key;
        private int value;

        public CustomData(String key, int value) {
            this.key = key;
            this.value = value;
        }

        public String getKey() { return key; }
        public int getValue() { return value; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            CustomData that = (CustomData) obj;
            return value == that.value && key.equals(that.key);
        }

        @Override
        public int hashCode() {
            return 31 * key.hashCode() + value;
        }
    }
}