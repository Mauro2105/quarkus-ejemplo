package org.acme;

import org.acme.application.commands.stratus.CreateStratusCommand;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class CreateStratusCommandTest {

    @Test
    void testJsonDeserialization() throws Exception {
        String json = """
            {
              "estado": "SUCCESS",
              "fuente": "Stratus",
              "C07500": "570022933155",
              "C07503": 250000.0
            }
            """;

        ObjectMapper mapper = new ObjectMapper();
        CreateStratusCommand command = mapper.readValue(json, CreateStratusCommand.class);

        assertNotNull(command);
        assertEquals("SUCCESS", command.getEstado());
        assertEquals("Stratus", command.getSource());
        assertEquals("570022933155", command.getTransactionId());
        assertEquals(250000.0, command.getAmount());
    }
}
