package com.smart.common.approval_process.model.request;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BaseRequestTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void testNoArgsConstructor() {
        BaseRequest request = new BaseRequest();
        assertNull(request.getPage());
        assertNull(request.getSize());
        assertNull(request.getSortBy());
        assertNull(request.getSearch());
    }

    @Test
    void testAllArgsConstructor() {
        BaseRequest request = new BaseRequest(1, 10, "name", "query");
        assertEquals(1, request.getPage());
        assertEquals(10, request.getSize());
        assertEquals("name", request.getSortBy());
        assertEquals("query", request.getSearch());
    }

    @Test
    void testBuilder() {
        BaseRequest request = BaseRequest.builder()
                .page(1)
                .size(10)
                .sortBy("name")
                .search("query")
                .build();

        assertEquals(1, request.getPage());
        assertEquals(10, request.getSize());
        assertEquals("name", request.getSortBy());
        assertEquals("query", request.getSearch());
    }

    @Test
    void testEqualsAndHashCode() {
        BaseRequest request1 = BaseRequest.builder()
                .page(1)
                .size(10)
                .sortBy("name")
                .search("query")
                .build();

        BaseRequest request2 = BaseRequest.builder()
                .page(1)
                .size(10)
                .sortBy("name")
                .search("query")
                .build();

        BaseRequest request3 = BaseRequest.builder()
                .page(2)
                .size(10)
                .sortBy("name")
                .search("query")
                .build();

        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
        assertNotEquals(request1, request3);
        assertNotEquals(request1.hashCode(), request3.hashCode());
    }

    @Test
    void testSetters() {
        BaseRequest request = new BaseRequest();
        request.setPage(1);
        request.setSize(10);
        request.setSortBy("name");
        request.setSearch("query");

        assertEquals(1, request.getPage());
        assertEquals(10, request.getSize());
        assertEquals("name", request.getSortBy());
        assertEquals("query", request.getSearch());
    }

    @Test
    void testSerializationDeserialization() throws Exception {
        BaseRequest original = BaseRequest.builder()
                .page(1)
                .size(10)
                .sortBy("name")
                .search("query")
                .build();

        String json = objectMapper.writeValueAsString(original);
        assertNotNull(json);
        assertTrue(json.contains("\"page\":1"));
        assertTrue(json.contains("\"size\":10"));
        assertTrue(json.contains("\"sortBy\":\"name\""));
        assertTrue(json.contains("\"search\":\"query\""));

        BaseRequest deserialized = objectMapper.readValue(json, BaseRequest.class);

        assertEquals(original.getPage(), deserialized.getPage());
        assertEquals(original.getSize(), deserialized.getSize());
        assertEquals(original.getSortBy(), deserialized.getSortBy());
        assertEquals(original.getSearch(), deserialized.getSearch());
    }

    @Test
    void testSerializationNullFields() throws Exception {
        BaseRequest original = new BaseRequest();
        String json = objectMapper.writeValueAsString(original);
        assertEquals("{}", json);
    }

    @Test
    void testDeserializationIgnoreUnknown() throws Exception {
        String json = "{\"page\":1,\"size\":10,\"sortBy\":\"name\",\"search\":\"query\",\"unknown\":\"value\"}";
        BaseRequest deserialized = objectMapper.readValue(json, BaseRequest.class);

        assertEquals(1, deserialized.getPage());
        assertEquals(10, deserialized.getSize());
        assertEquals("name", deserialized.getSortBy());
        assertEquals("query", deserialized.getSearch());
        // unknown field ignored
    }

    @Test
    void testDeserializationTrimToNullString() throws Exception {
        String jsonWithSpaces = "{\"sortBy\":\"   \",\"search\":\" query \"}";
        BaseRequest deserialized = objectMapper.readValue(jsonWithSpaces, BaseRequest.class);

        assertNull(deserialized.getSortBy()); // trimmed to empty, becomes null
        assertEquals("query", deserialized.getSearch()); // trimmed but not empty
    }
}