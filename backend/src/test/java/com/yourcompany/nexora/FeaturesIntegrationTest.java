package com.yourcompany.nexora;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest(properties = {"app.jwt-secret=test-only-secret-that-is-at-least-32-bytes", "app.upload-dir=target/test-uploads",
        "spring.datasource.url=jdbc:postgresql://localhost:5432/nexora_test",
        "spring.datasource.username=${TEST_DB_USER:postgres}", "spring.datasource.password=${TEST_DB_PASSWORD:root}"})
@AutoConfigureMockMvc
class FeaturesIntegrationTest {
    @Autowired MockMvc mvc;

    record User(String email, String token) {}

    private static String read(ResultActions r, String path) throws Exception {
        return JsonPath.read(r.andReturn().getResponse().getContentAsString(), path).toString();
    }

    private User user() throws Exception {
        var email = UUID.randomUUID() + "@example.com";
        var r = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content("{'email':'%s','password':'correct-horse-battery','display_name':'Test'}".formatted(email).replace('\'', '"')))
            .andExpect(status().isCreated());
        return new User(email, read(r, "$.data.access_token"));
    }

    private ResultActions call(User u, MockHttpServletRequestBuilder request, String body, int expected) throws Exception {
        request.header("Authorization", "Bearer " + u.token());
        if (body != null) request.contentType(MediaType.APPLICATION_JSON).content(body.replace('\'', '"'));
        return mvc.perform(request).andExpect(status().is(expected));
    }

    private String workspace(User u) throws Exception {
        return read(call(u, post("/api/workspaces"), "{'name':'Acme'}", 201), "$.data.id");
    }

    private String project(User u, String ws) throws Exception {
        return read(call(u, post("/api/workspaces/" + ws + "/projects"),
            "{'name':'Orbit','key':'ORB','visibility':'PRIVATE'}", 201), "$.data.id");
    }

    private void join(User owner, User other, String ws) throws Exception {
        var code = read(call(owner, post("/api/workspaces/" + ws + "/invitations"),
            "{'email':'%s','role':'GUEST'}".formatted(other.email()), 201), "$.data.token");
        call(other, post("/api/invitations/" + code + "/accept"), null, 200);
        call(other, post("/api/invitations/" + code + "/accept"), null, 404); // single use
    }

    private String ticket(User u, String project) throws Exception {
        return read(call(u, post("/api/projects/" + project + "/tickets"), "{'title':'Bug','priority':'HIGH'}", 201), "$.data.id");
    }

    @Test
    void membersRolesAndTickets() throws Exception {
        var owner = user();
        var guest = user();
        var ws = workspace(owner);
        var project = project(owner, ws);
        var ticket = ticket(owner, project);
        join(owner, guest, ws);
        var members = "/api/projects/" + project + "/members";

        call(guest, get("/api/tickets/" + ticket), null, 404);
        call(owner, post(members), "{'email':'%s','role':'VIEWER'}".formatted(guest.email()), 200);
        call(guest, get("/api/tickets/" + ticket), null, 200);
        call(guest, post("/api/projects/" + project + "/tickets"), "{'title':'No','priority':'LOW'}", 403);
        call(owner, post(members), "{'email':'%s','role':'DEVELOPER'}".formatted(owner.email()), 409); // last admin

        call(owner, patch("/api/tickets/" + ticket), "{'status':'DONE','version':0}", 200);
        var details = "{'title':'Fixed','description':'d','priority':'LOW','assignee_id':null,'due_date':'2027-02-01','version':1}";
        call(owner, put("/api/tickets/" + ticket + "/details"), details, 200);
        call(owner, put("/api/tickets/" + ticket + "/details"), details, 409); // stale version
        call(owner, get("/api/tickets/" + ticket), null, 200).andExpect(jsonPath("$.data.ticket.due_date").value("2027-02-01"));

        call(owner, post("/api/tickets/" + ticket + "/comments"), "{'body':'Hello'}", 201);
        call(owner, get("/api/tickets/" + ticket + "/comments"), null, 200).andExpect(jsonPath("$.data[0].body").value("Hello"));
        call(owner, delete("/api/tickets/" + ticket), null, 200);
        call(owner, get("/api/tickets/" + ticket), null, 404);
    }

    @Test
    void attachmentsAreCheckedAndProtected() throws Exception {
        var owner = user();
        var ticket = ticket(owner, project(owner, workspace(owner)));
        var url = "/api/tickets/" + ticket + "/attachments";
        var png = new byte[] {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10};
        var id = read(call(owner, multipart(url).file(new MockMultipartFile("file", "a.png", "image/png", png)), null, 201), "$.data.id");
        call(owner, multipart(url).file(new MockMultipartFile("file", "a.png", "image/png", "text".getBytes())), null, 400);
        call(owner, get("/api/attachments/" + id + "/download"), null, 200).andExpect(content().bytes(png));
        call(user(), get("/api/attachments/" + id + "/download"), null, 404);
    }

    @Test
    void messagesNotifyTheRecipient() throws Exception {
        var a = user();
        var b = user();
        var ws = workspace(a);
        join(a, b, ws);
        var chat = read(call(a, post("/api/conversations"), "{'workspace_id':'%s','email':'%s'}".formatted(ws, b.email()), 201), "$.data.id");
        call(a, post("/api/conversations/" + chat + "/messages"), "{'body':'Hi'}", 201);
        call(b, get("/api/conversations/" + chat + "/messages"), null, 200).andExpect(jsonPath("$.data[0].body").value("Hi"));
        call(b, get("/api/notifications/unread-count"), null, 200).andExpect(jsonPath("$.data").value(1));
        call(b, post("/api/notifications/read-all"), null, 200);
        call(user(), get("/api/conversations/" + chat + "/messages"), null, 404);
    }

    @Test
    void settingsNeedAPasswordToChangeEmail() throws Exception {
        var u = user();
        var changes = "{'display_name':'New','email':'%s','theme':'DARK'%s}";
        call(u, patch("/api/users/me"), changes.formatted(u.email(), ""), 200).andExpect(jsonPath("$.data.theme").value("DARK"));
        var next = UUID.randomUUID() + "@example.com";
        call(u, patch("/api/users/me"), changes.formatted(next, ""), 400);
        call(u, patch("/api/users/me"), changes.formatted(next, ",'current_password':'correct-horse-battery'"), 200);
    }
}
