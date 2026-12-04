package com.example.messaging.dto;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class MessageEventTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().findAndAddModules().build();

    @Test
    void createPayloadCanOmitEditedAndDeletedFlags() throws Exception {
        MessageEvent event = jsonMapper.readValue("""
                {
                  "channelId": "08f93c2a-68b5-4fe4-b0d5-fbf011a2839e",
                  "mutationType": "CREATE",
                  "content": "Hello"
                }
                """, MessageEvent.class);

        assertThat(event.edited()).isFalse();
        assertThat(event.deleted()).isFalse();
    }

    @Test
    void nullEditedAndDeletedFlagsDefaultToFalse() throws Exception {
        MessageEvent event = jsonMapper.readValue("""
                {
                  "channelId": "08f93c2a-68b5-4fe4-b0d5-fbf011a2839e",
                  "mutationType": "CREATE",
                  "content": "Hello",
                  "edited": null,
                  "deleted": null
                }
                """, MessageEvent.class);

        assertThat(event.edited()).isFalse();
        assertThat(event.deleted()).isFalse();
    }
}
