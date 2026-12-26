package com.hrms.framework.context;

import com.hrms.framework.exceptions.FrameworkException;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores text values that steps of ONE scenario want to share.
 *
 * Example: one step creates an employee and saves the employee name here.
 * A later step reads the name back to search for that employee.
 *
 * Why not a static variable: static values are shared by all scenarios, so parallel runs
 * would overwrite each other's data. Every scenario gets its own ScenarioContext
 * (see TestContext), so this problem cannot happen.
 *
 * A Map is used because we need to look values up by a name (the key).
 * Only text (String) values are stored, to keep the code simple.
 */
public class ScenarioContext {

    private final Map<String, String> values = new HashMap<>();

    /** Saves a value under a name. If the name already exists, the old value is replaced. */
    public void setValue(String key, String value) {
        values.put(key, value);
    }

    /** Returns the saved value. Throws a clear error if nothing was saved under that name. */
    public String getValue(String key) {
        if (!values.containsKey(key)) {
            throw new FrameworkException("No value saved in ScenarioContext for key '" + key
                    + "'. Saved keys: " + values.keySet());
        }
        return values.get(key);
    }

    /** Returns true if a value was saved under that name. */
    public boolean hasValue(String key) {
        return values.containsKey(key);
    }
}
