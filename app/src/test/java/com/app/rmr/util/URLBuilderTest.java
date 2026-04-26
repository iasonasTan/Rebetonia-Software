package com.app.rmr.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class URLBuilderTest {

    @Test
    public void testBuild_basicUrl() {
        URLBuilder builder = new URLBuilder("example.com")
                .setPath("api.php");
        assertEquals("https://example.com/api.php", builder.build());
    }

    @Test
    public void testBuild_withProperties() {
        URLBuilder builder = new URLBuilder("example.com")
                .setPath("api.php")
                .addProperty("key1", "value1")
                .addProperty("key2", "value2");
        assertEquals("https://example.com/api.php?key1=value1&key2=value2", builder.build());
    }

    @Test(expected = URLBuilder.PathNotSetException.class)
    public void testBuild_noPathThrowsException() {
        URLBuilder builder = new URLBuilder("example.com");
        builder.build();
    }

    @Test
    public void testBuild_httpProtocol() {
        URLBuilder builder = new URLBuilder(URLBuilder.PROTOCOL_HTTP, "example.com")
                .setPath("api.php");
        assertEquals("http://example.com/api.php", builder.build());
    }
}
