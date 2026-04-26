package com.app.rmr.util;

final class URLBuilder {
    public static final String PROTOCOL_HTTP  = "http";
    public static final String PROTOCOL_HTTPS = "https";

    private final String mProtocol;
    private final String mDomain;
    private String mPath;

    private final StringBuilder mProperties = new StringBuilder();
    private boolean mFirstPropertyAppend = true;

    public URLBuilder(String protocol, String domain) {
        mProtocol = protocol+"://";
        mDomain   = domain+"/";
    }

    public URLBuilder(String domain) {
        this(PROTOCOL_HTTPS, domain);
    }

    public URLBuilder setPath(String path) {
        mPath = path;
        return this;
    }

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

    public String build(){
        if(mPath == null) {
            throw new PathNotSetException();
        }
        return mProtocol+mDomain+mPath+mProperties;
    }

    static final class PathNotSetException extends RuntimeException {
        public PathNotSetException() {
            super();
        }
    }
}
