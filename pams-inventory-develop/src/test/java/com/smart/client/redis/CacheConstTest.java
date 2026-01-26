package com.smart.client.redis;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class CacheConstTest {

    @Test
    void testConstructorIsPrivate() throws Exception {
        // Given
        Constructor<CacheConst> constructor = CacheConst.class.getDeclaredConstructor();

        // Then
        assertTrue(Modifier.isPrivate(constructor.getModifiers()), "Constructor should be private");

        // When - Make constructor accessible and instantiate
        constructor.setAccessible(true);
        CacheConst instance = constructor.newInstance();

        // Then - Should be able to create instance via reflection
        assertNotNull(instance, "Instance should be created via reflection");
    }

    @Test
    void testConstantsValues() {
        // Then
        assertEquals("MS_ASSET_TRANSACTION:", CacheConst.MS_ASSET_TRANSACTION);
        assertEquals("MS_GLOBAL_CLIENT_ID_OF_KEYCLOAK", CacheConst.MS_GLOBAL_CLIENT_ID_OF_KEYCLOAK);
        assertEquals("MS_CORE_PAMS_PERMISSION_CACHE", CacheConst.MS_CORE_PAMS_PERMISSION_CACHE);
        assertEquals("MS_CORE_PAMS_GET_PERMISSION_CACHE", CacheConst.MS_CORE_PAMS_GET_PERMISSION_CACHE);
        assertEquals("MS_ASSET_TRANSACTION:GET_USER_INFO", CacheConst.MS_ASSET_TRANSACTION_GET_USER_INFO);
        assertEquals("MS_ASSET_TRANSACTION:GET_ORG_INFO", CacheConst.MS_ASSET_TRANSACTION_GET_ORG_INFO);
        assertEquals("MS_ASSET_TRANSACTION:GET_DETAIL_TRANSFER", CacheConst.MS_ASSET_TRANSACTION_GET_DETAIL_TRANSFER);
        assertEquals("MS_ASSET_TRANSACTION:IS_CHECK_TRANSFER", CacheConst.MS_ASSET_TRANSACTION_IS_CHECK_TRANSFER);
    }

    @Test
    void testCompositeConstantsAreBuiltCorrectly() {
        // Then - Verify that composite constants are built from base constants
        assertEquals(CacheConst.MS_ASSET_TRANSACTION + "GET_USER_INFO", CacheConst.MS_ASSET_TRANSACTION_GET_USER_INFO);
        assertEquals(CacheConst.MS_ASSET_TRANSACTION + "GET_ORG_INFO", CacheConst.MS_ASSET_TRANSACTION_GET_ORG_INFO);
        assertEquals(CacheConst.MS_ASSET_TRANSACTION + "GET_DETAIL_TRANSFER", CacheConst.MS_ASSET_TRANSACTION_GET_DETAIL_TRANSFER);
        assertEquals(CacheConst.MS_ASSET_TRANSACTION + "IS_CHECK_TRANSFER", CacheConst.MS_ASSET_TRANSACTION_IS_CHECK_TRANSFER);
    }

    @Test
    void testConstantsAreNotNull() {
        // Then
        assertNotNull(CacheConst.MS_ASSET_TRANSACTION);
        assertNotNull(CacheConst.MS_GLOBAL_CLIENT_ID_OF_KEYCLOAK);
        assertNotNull(CacheConst.MS_CORE_PAMS_PERMISSION_CACHE);
        assertNotNull(CacheConst.MS_CORE_PAMS_GET_PERMISSION_CACHE);
        assertNotNull(CacheConst.MS_ASSET_TRANSACTION_GET_USER_INFO);
        assertNotNull(CacheConst.MS_ASSET_TRANSACTION_GET_ORG_INFO);
        assertNotNull(CacheConst.MS_ASSET_TRANSACTION_GET_DETAIL_TRANSFER);
        assertNotNull(CacheConst.MS_ASSET_TRANSACTION_IS_CHECK_TRANSFER);
    }

    @Test
    void testConstantsAreNotBlank() {
        // Then
        assertFalse(CacheConst.MS_ASSET_TRANSACTION.isBlank());
        assertFalse(CacheConst.MS_GLOBAL_CLIENT_ID_OF_KEYCLOAK.isBlank());
        assertFalse(CacheConst.MS_CORE_PAMS_PERMISSION_CACHE.isBlank());
        assertFalse(CacheConst.MS_CORE_PAMS_GET_PERMISSION_CACHE.isBlank());
        assertFalse(CacheConst.MS_ASSET_TRANSACTION_GET_USER_INFO.isBlank());
        assertFalse(CacheConst.MS_ASSET_TRANSACTION_GET_ORG_INFO.isBlank());
        assertFalse(CacheConst.MS_ASSET_TRANSACTION_GET_DETAIL_TRANSFER.isBlank());
        assertFalse(CacheConst.MS_ASSET_TRANSACTION_IS_CHECK_TRANSFER.isBlank());
    }

    @Test
    void testConstantsFollowNamingPattern() {
        // Then - Verify constants follow expected naming pattern (MS_ prefix)
        assertTrue(CacheConst.MS_ASSET_TRANSACTION.startsWith("MS_"));
        assertTrue(CacheConst.MS_GLOBAL_CLIENT_ID_OF_KEYCLOAK.startsWith("MS_"));
        assertTrue(CacheConst.MS_CORE_PAMS_PERMISSION_CACHE.startsWith("MS_"));
        assertTrue(CacheConst.MS_CORE_PAMS_GET_PERMISSION_CACHE.startsWith("MS_"));
        assertTrue(CacheConst.MS_ASSET_TRANSACTION_GET_USER_INFO.startsWith("MS_"));
        assertTrue(CacheConst.MS_ASSET_TRANSACTION_GET_ORG_INFO.startsWith("MS_"));
        assertTrue(CacheConst.MS_ASSET_TRANSACTION_GET_DETAIL_TRANSFER.startsWith("MS_"));
        assertTrue(CacheConst.MS_ASSET_TRANSACTION_IS_CHECK_TRANSFER.startsWith("MS_"));
    }

    @Test
    void testCompositeConstantsContainBasePrefix() {
        // Then - Verify composite constants contain the base MS_ASSET_TRANSACTION prefix
        assertTrue(CacheConst.MS_ASSET_TRANSACTION_GET_USER_INFO.contains(CacheConst.MS_ASSET_TRANSACTION));
        assertTrue(CacheConst.MS_ASSET_TRANSACTION_GET_ORG_INFO.contains(CacheConst.MS_ASSET_TRANSACTION));
        assertTrue(CacheConst.MS_ASSET_TRANSACTION_GET_DETAIL_TRANSFER.contains(CacheConst.MS_ASSET_TRANSACTION));
        assertTrue(CacheConst.MS_ASSET_TRANSACTION_IS_CHECK_TRANSFER.contains(CacheConst.MS_ASSET_TRANSACTION));
    }
}