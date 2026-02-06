package com.xray.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.xray.entity.UserRole;

import java.io.IOException;

/**
 * Custom deserializer for UserRole enum to handle lowercase string values from frontend
 */
public class UserRoleDeserializer extends JsonDeserializer<UserRole> {
    
    @Override
    public UserRole deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getText();
        return UserRole.fromString(value);
    }
}