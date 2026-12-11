package com.pawflip.memorymatch.network;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LocalHostTest {

    @Test
    public void detectsLocalNetworkAddresses() {
        assertTrue(LocalNetworkPermission.isLocalHost("10.0.2.2"));
        assertTrue(LocalNetworkPermission.isLocalHost("192.168.1.5"));
        assertTrue(LocalNetworkPermission.isLocalHost("172.20.0.4"));
        assertTrue(LocalNetworkPermission.isLocalHost("localhost"));
        assertTrue(LocalNetworkPermission.isLocalHost("my-pc.local"));
        assertFalse(LocalNetworkPermission.isLocalHost("172.32.0.1"));
        assertFalse(LocalNetworkPermission.isLocalHost("api.pawflip.com"));
        assertFalse(LocalNetworkPermission.isLocalHost(null));
    }
}
