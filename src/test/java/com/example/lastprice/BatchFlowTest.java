
package com.example.lastprice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BatchFlowTest {

    @Autowired
    MockMvc mvc;

    @Test
    void endToEndBatch() throws Exception {
        // start
        String batchJson = mvc.perform(post("/api/batches/start"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.batchId", notNullValue()))
                .andReturn().getResponse().getContentAsString();
        String batchId = batchJson.replaceAll(".*\:\"(.*?)\\".*", "$1");

        // upload
        String body = "{" +
                ""records":[{" +
                ""id":"AAPL","asOf":"2023-01-01T10:00:00Z","payload":{"p":150}},{" +
                ""id":"AAPL","asOf":"2023-01-01T11:00:00Z","payload":{"p":155}}]}";

        mvc.perform(post("/api/batches/" + batchId + "/chunks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isAccepted());

        // complete
        mvc.perform(post("/api/batches/" + batchId + "/complete"))
                .andExpect(status().isNoContent());

        // read
        mvc.perform(get("/api/prices/AAPL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payload.p", is(155)));
    }
}
