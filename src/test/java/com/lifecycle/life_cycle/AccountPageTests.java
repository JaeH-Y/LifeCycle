package com.lifecycle.life_cycle;

import com.lifecycle.life_cycle.member.controller.AccountPageController;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.*;

class AccountPageTests {
    @Test
    void disconnectedServicesNeverClaimSuccessOrEchoCredentials() {
        for (var path : new String[]{"/find-id", "/find-password", "/signup"}) {
            var request = new MockHttpServletRequest("POST", path);
            request.setServletPath(path);
            request.addParameter("password", "secret-value");
            var response = new MockHttpServletResponse();
            var model = new ExtendedModelMap();
            var view = new AccountPageController().accountServiceUnavailable(request, response, model);
            assertEquals("member" + path, view);
            assertEquals(503, response.getStatus());
            assertTrue(model.containsAttribute("errorMessage"));
            assertFalse(model.containsAttribute("successMessage"));
            assertFalse(model.toString().contains("secret-value"));
        }
    }
}
