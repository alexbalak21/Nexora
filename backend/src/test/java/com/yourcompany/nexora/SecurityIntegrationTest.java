package com.yourcompany.nexora;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = {"app.jwt-secret=test-only-secret-that-is-at-least-32-bytes", "app.secure-cookie=true"})
@AutoConfigureMockMvc
@Testcontainers
class SecurityIntegrationTest {
    @Container @ServiceConnection
    static PostgreSQLContainer db = new PostgreSQLContainer("postgres:17");

    @Autowired MockMvc mvc;

    record Account(String email, String token, Cookie cookie) {}

    private Account register() throws Exception {
        var email = UUID.randomUUID() + "@example.com";
        var result = mvc.perform(json(post("/api/auth/register"),
                "{\"email\":\"%s\",\"password\":\"correct-horse-battery\",\"display_name\":\"Test\"}".formatted(email)))
            .andExpect(status().isCreated()).andReturn();
        return new Account(email, read(result, "$.data.access_token"), result.getResponse().getCookie("refresh"));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static MockHttpServletRequestBuilder as(Account a, MockHttpServletRequestBuilder request) {
        return request.header("Authorization", "Bearer " + a.token());
    }

    private static MockHttpServletRequestBuilder refresh(Cookie cookie) {
        return post("/api/auth/refresh").header("X-Nexora-Client", "test").cookie(cookie);
    }

    private static String read(MvcResult result, String path) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(), path);
    }

    private String create(Account a, String url, String body) throws Exception {
        return read(mvc.perform(as(a, json(post(url), body))).andExpect(status().isCreated()).andReturn(), "$.data.id");
    }

    @Test
    void protectedRoutesNeedAToken() throws Exception {
        mvc.perform(get("/api/workspaces")).andExpect(status().isUnauthorized());
    }

    @Test
    void reusingARefreshTokenRevokesTheFamily() throws Exception {
        var old = register().cookie();
        assertTrue(old.isHttpOnly());
        var rotated = mvc.perform(refresh(old)).andExpect(status().isOk()).andReturn().getResponse().getCookie("refresh");
        mvc.perform(refresh(old)).andExpect(status().isUnauthorized());
        mvc.perform(refresh(rotated)).andExpect(status().isUnauthorized());
    }

    @Test
    void refreshNeedsTheCustomHeader() throws Exception {
        mvc.perform(post("/api/auth/refresh").cookie(register().cookie())).andExpect(status().is4xxClientError());
    }

    @Test
    void outsidersAndGuestsCannotReachProjects() throws Exception {
        var owner = register();
        var other = register();
        var ws = create(owner, "/api/workspaces", "{\"name\":\"Acme\"}");
        var project = create(owner, "/api/workspaces/" + ws + "/projects",
            "{\"name\":\"Secret\",\"key\":\"SEC\",\"visibility\":\"PRIVATE\"}");

        mvc.perform(as(other, get("/api/projects/" + project + "/tickets"))).andExpect(status().isNotFound());

        var invite = mvc.perform(as(owner, json(post("/api/workspaces/" + ws + "/invitations"),
                "{\"email\":\"%s\",\"role\":\"GUEST\"}".formatted(other.email()))))
            .andExpect(status().isCreated()).andReturn();
        mvc.perform(as(other, post("/api/invitations/" + read(invite, "$.data.token") + "/accept"))).andExpect(status().isOk());

        mvc.perform(as(other, get("/api/projects/" + project + "/tickets"))).andExpect(status().isNotFound());
    }
}
