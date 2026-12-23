package com.protectyou.claims.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.apache.tomcat.util.http.InvalidParameterException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@ExtendWith(OutputCaptureExtension.class)
class ApiExceptionHandlerTest {

    @Test
    void unexpectedFailureDoesNotShowInternalDetails() throws Exception {
        MockMvcBuilders.standaloneSetup(new FailingController())
                .setControllerAdvice(new ApiExceptionHandler())
                .build()
                .perform(get("/fails"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("""
                        {
                          "code": "UNEXPECTED",
                          "message": "Something went wrong on our side. Please try again.",
                          "fieldErrors": []
                        }
                        """, JsonCompareMode.STRICT));
    }

    /** Tomcat puts the search text in the message of this exception, and it may be a claimant's name. */
    @Test
    void badlyEncodedAddressIsRefusedWithoutLoggingIt(CapturedOutput output) throws Exception {
        MockMvcBuilders.standaloneSetup(new FailingController())
                .setControllerAdvice(new ApiExceptionHandler())
                .build()
                .perform(get("/badly-encoded"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "code": "INVALID_INPUT",
                          "message": "We could not understand this request.",
                          "fieldErrors": []
                        }
                        """, JsonCompareMode.STRICT));
        assertThat(output).doesNotContain("Sample Claimant");
    }

    @RestController
    static class FailingController {

        @GetMapping("/fails")
        void fail() {
            throw new IllegalStateException("secret internal detail");
        }

        @GetMapping("/badly-encoded")
        void failOnTheAddress() {
            throw new InvalidParameterException("Parameter [search] with value [Sample Claimant%]");
        }
    }
}
