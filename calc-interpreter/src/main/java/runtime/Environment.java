package runtime;

import java.util.HashMap;
import java.util.Map;

public class Environment {
    private final Map<String, Object> variables = new HashMap<>();

    public void set(String name, Object value) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Variable name cannot be null/blank");
        }
        variables.put(name, value);
    }

    public Object get(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Variable name cannot be null/blank");
        }
        if (!variables.containsKey(name)) {
            throw new RuntimeException("Undefined variable '" + name + "'");
        }
        return variables.get(name);
    }
}

