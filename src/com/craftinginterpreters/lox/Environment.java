package com.craftinginterpreters.lox;

import java.util.HashMap;
import java.util.Map;

class Environment {
    final Environment enclosing;
    private final Map<String, Object> values = new HashMap<String,Object>();
    private final int ARRAY_SIZE = 100;
    private Object[] localValues = new Object[ARRAY_SIZE];
    private int last = 0;  // The last index of localValues with an object in it
    Environment() {
        enclosing = null;
    }

    Environment(Environment enclosing) {
        this.enclosing = enclosing;
    }

    int insert(Object val) {
        if (last >= ARRAY_SIZE - 1) {
            extend();
        }

        // Increment last index, then insert the value into the array
        // at the new value
        last++;
        localValues[last] = val;
        return last;
    }

    Object getByIndex(int index) {
        if (index > last) throw new RuntimeError("Variable access out of bounds.");
        return localValues[index];
    }

    /* Extend localValues array; use when localValues runs out of room */
    int extend() {
        // Create a new array with more room and copy localValues into it
        Object[] newValues = new Object[localValues.length + ARRAY_SIZE];
        for (int i = 0; i < localValues.length; i++) {
            newValues[i] = localValues[i];
        }
        localValues = newValues;
        return localValues.length;
    }

    void assign(Token name, Object val) {
        if (values.containsKey(name.lexeme)) {
            values.put(name.lexeme, val);
            return;
        }

        if (enclosing != null) {
            enclosing.assign(name, val);
            return;
        }
        throw new RuntimeError(name, "Undefined variable '" + name.lexeme + "'.");
    }

    void define(String name, Object val) {
        values.put(name, val);
    }

    Object get(Token name) {
        if (values.containsKey(name.lexeme)) {
            Object value = values.get(name.lexeme);
            if (value == null) throw new RuntimeError(name, "Uninitialized variable '" + name.lexeme + "'.");
            return value;
        }

        // Check enclosing scope if variable can't be found
        if (enclosing != null) return enclosing.get(name);

        throw new RuntimeError(name, "Undefined variable '" + name.lexeme + "'.");
    }

    // Update to associate a unique index for each local var in scope.
    // When resolving, look up the scope the variable is in and its index, storing that.
    // In the interpreter use the index to quickly access a variable from an array.
    //
    // To implement: instead of
    Object getAt(int distance, String name) {
        return ancestor(distance).values.get(name);
    }

    Object getAt(int distance, int index) {
        return ancestor(distance).getByIndex(index);
    }

    Environment ancestor(int distance) {
        Environment environment = this;
        for (int i = 0; i < distance; i++) {
            environment = environment.enclosing;
        }
        return environment;
    }

    void assignAt(int distance, Token name, Object value) {
        ancestor(distance).values.put(name.lexeme, value);
    }
}
