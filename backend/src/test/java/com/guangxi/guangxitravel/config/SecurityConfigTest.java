package com.guangxi.guangxitravel.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import com.guangxi.guangxitravel.util.JwtUtil;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.cache.type=simple"
})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void publicApiEndpointsRemainAvailableWithoutToken() throws Exception {
        mockMvc.perform(get("/api/test"))
                .andExpect(status().isOk());
    }

    @Test
    void adminApiEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/admin/food"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void managementReadEndpointsRequireAdminAuthentication() throws Exception {
        mockMvc.perform(get("/api/users/all"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/announcements/all"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/post-comments/pending"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/reports/pending"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/comments/all"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void managementWriteEndpointsRequireAdminAuthentication() throws Exception {
        mockMvc.perform(post("/api/announcements"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/cities/1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/spots/1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/post-comments/1/audit"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void uploadEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(multipart("/api/upload/image"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authUserEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/auth/info"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminApiEndpointsRejectNonAdminTokens() throws Exception {
        String token = jwtUtil.generateToken("alice", "user");

        mockMvc.perform(get("/api/admin/unknown")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void managementEndpointsRejectNonAdminTokens() throws Exception {
        String token = jwtUtil.generateToken("alice", "user");

        mockMvc.perform(get("/api/users/all")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/announcements")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/reports/1/handle")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminApiEndpointsAcceptAdminTokensBeforeMvcRouting() throws Exception {
        String token = jwtUtil.generateToken("root", "admin");

        mockMvc.perform(get("/api/admin/unknown")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}
