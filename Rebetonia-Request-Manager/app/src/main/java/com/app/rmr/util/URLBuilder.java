package com.app.rmr.util;

/**
 * A builder class for constructing URLs with a fluent API.
 * Supports specifying protocol, domain, path, and query properties.
 */
final class URLBuilder {
    public static final String PROTOCOL_HTTP  = "http";
    public static final String PROTOCOL_HTTPS = "https";

    private final String mProtocol;
    private final String mDomain;
    private String mPath;

    private final StringBuilder mProperties = new StringBuilder();
    private boolean mFirstPropertyAppend = true;

    /**
     * Initializes the builder with a specific protocol and domain.
     * @param protocol The protocol (e.g., "http" or "https").
     * @param domain The domain name.
     */
    public URLBuilder(String protocol, String domain) {
        mProtocol = protocol+"://";
        mDomain   = domain+"/";
    }

    /**
     * Initializes the builder with the default HTTPS protocol and the given domain.
     * @param domain The domain name.
     */
    public URLBuilder(String domain) {
        this(PROTOCOL_HTTPS, domain);
    }

    /**
     * Sets the path component of the URL.
     * @param path The path string (e.g., "api.php").
     * @return The builder instance for chaining.
     */
    public URLBuilder setPath(String path) {
        mPath = path;
        return this;
    }

    /**
     * Adds a query property to the URL.
     * @param key The property key.
     * @param value The property value.
     * @return The builder instance for chaining.
     */
    public URLBuilder addProperty(String key, String value) {
        mProperties.append(getPropertySeparator())
                .append(key)
                .append('=')
                .append(value);
        return this;
    }

    private char getPropertySeparator() {
        try {
            return mFirstPropertyAppend ? '?' : '&';
        } finally {
            mFirstPropertyAppend = false;
        }
    }

    /**
     * Builds the final URL string.
     * @return The constructed URL.
     * @throws PathNotSetException if the path has not been set.
     */
    public String build(){
        if(mPath == null) {
            throw new PathNotSetException();
        }
        return mProtocol+mDomain+mPath+mProperties;
    }

    /**
     * Exception thrown when building a URL without a path.
     */
    static final class PathNotSetException extends RuntimeException {
        public PathNotSetException() {
            super();
        }
    }
}
