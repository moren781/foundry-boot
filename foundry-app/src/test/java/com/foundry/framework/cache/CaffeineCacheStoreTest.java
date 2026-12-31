package com.foundry.framework.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class CaffeineCacheStoreTest
{
    @Test
    void crudAndIncrement()
    {
        CaffeineCacheStore store = new CaffeineCacheStore();
        assertNull(store.get("sys-config", "k1"));
        store.put("sys-config", "k1", "v1", 60);
        assertEquals("v1", store.get("sys-config", "k1"));
        assertTrue(store.keys("sys-config").contains("k1"));

        assertEquals(1L, store.increment("login:ip", "127.0.0.1", 600));
        assertEquals(2L, store.increment("login:ip", "127.0.0.1", 600));
        store.remove("login:ip", "127.0.0.1");
        assertEquals(1L, store.increment("login:ip", "127.0.0.1", 600));

        store.clear("sys-config");
        assertNull(store.get("sys-config", "k1"));
    }
}
