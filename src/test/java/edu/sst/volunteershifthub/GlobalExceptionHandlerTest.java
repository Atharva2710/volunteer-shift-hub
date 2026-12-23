package edu.sst.volunteershifthub;

import edu.sst.volunteershifthub.controller.OrganizerProfileController;
import edu.sst.volunteershifthub.service.OrganizerProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrganizerProfileController.class)
class GlobalExceptionHandlerTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OrganizerProfileService profiles;

    @Test
    void unexpectedServiceFailureReturnsSafeError() throws Exception {
        when(profiles.findById(42L)).thenThrow(new IllegalStateException("internal database diagnostic"));

        mvc.perform(get("/api/profiles/42"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("""
                        {"status":500,"message":"Internal server error","path":"/api/profiles/42","errors":{}}
                        """, org.springframework.test.json.JsonCompareMode.STRICT));
    }
}
