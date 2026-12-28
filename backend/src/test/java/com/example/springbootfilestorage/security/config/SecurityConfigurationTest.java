package com.example.springbootfilestorage.security.config;

import com.example.springbootfilestorage.controller.FolderController;
import com.example.springbootfilestorage.exception_handling.exceptions.ResourceNotFoundException;
import com.example.springbootfilestorage.security.dao.Role;
import com.example.springbootfilestorage.security.dao.User;
import com.example.springbootfilestorage.security.service.JwtService;
import com.example.springbootfilestorage.service.FolderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Runs the real security configuration and JWT handling, only services are mocked
@WebMvcTest(FolderController.class)
@Import({SecurityConfiguration.class, JwtService.class})
@TestPropertySource(properties = {
        "security.jwt.secret-key=dGVzdC1vbmx5LXNlY3JldC1rZXktdGVzdC1vbmx5LXNlY3JldC1rZXk=",
        "security.jwt.expiration-time=3600",
        "app.frontend.url=http://localhost:5173"
})
class SecurityConfigurationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private FolderService folderService;
    @MockitoBean
    private UserDetailsService userDetailsService;
    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    private String loginToken;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setUsername("john");
        user.setRole(Role.USER);
        user.setEnabled(true);
        loginToken = jwtService.generateToken(user, false);
        when(userDetailsService.loadUserByUsername("john")).thenReturn(user);
    }

    @Test
    void acceptsOnlyValidLoginTokens() throws Exception {
        mvc.perform(get("/folders/home").header("Authorization", "Bearer " + loginToken)).andExpect(status().isOk());
        mvc.perform(get("/folders/home").header("Authorization", "Bearer invalid")).andExpect(status().isForbidden());
        mvc.perform(get("/folders/home")).andExpect(status().isForbidden());
    }

    @Test
    void returnsNotFoundForFoldersOfOtherUsers() throws Exception {
        UUID uuid = UUID.randomUUID();
        when(folderService.findByDTOUuid(uuid)).thenThrow(new ResourceNotFoundException("Folder not found"));

        mvc.perform(get("/folders/" + uuid).header("Authorization", "Bearer " + loginToken))
                .andExpect(status().isNotFound());
    }
}
