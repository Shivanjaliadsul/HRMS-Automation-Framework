package com.hrms.framework.driver;

import com.hrms.framework.exceptions.FrameworkException;

/**
 * The browsers this framework can start.
 *
 * An enum gives a fixed list of valid values, so a typo such as "crome" is caught
 * in one place instead of failing later inside the driver code.
 */
public enum BrowserType {
    CHROME,
    EDGE;

    /**
     * Converts the text from configuration (for example "chrome" or "Edge") to a BrowserType.
     * Case and surrounding spaces are ignored.
     *
     * @throws FrameworkException if the name is not a supported browser
     */
    public static BrowserType fromString(String name) {
        if (name == null || name.isBlank()) {
            throw new FrameworkException("Browser name is empty. Supported browsers: chrome, edge.");
        }
        try {
            return BrowserType.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new FrameworkException("Unsupported browser '" + name
                    + "'. Supported browsers: chrome, edge.", e);
        }
    }
}
