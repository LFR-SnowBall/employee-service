package com.example.desarrollador.java.senior.exam.dto;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;

import java.io.IOException;

public class EmployeeRequestListDeserializer extends JsonDeserializer<EmployeeRequestList> {
    private static final String EXPECTED_OBJECT_OR_ARRAY = "Expected an employee object or an array of employees";

    @Override
    public EmployeeRequestList deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {

        EmployeeRequestList list = new EmployeeRequestList();

        if (p.currentToken() == JsonToken.START_ARRAY) {
            while (p.nextToken() != JsonToken.END_ARRAY) {
                list.add(p.readValueAs(EmployeeRequest.class));
            }
        } else if (p.currentToken() == JsonToken.START_OBJECT) {
            list.add(p.readValueAs(EmployeeRequest.class));
        } else {
            throw JsonMappingException.from(p, EXPECTED_OBJECT_OR_ARRAY);
        }
        return list;
    }
}
