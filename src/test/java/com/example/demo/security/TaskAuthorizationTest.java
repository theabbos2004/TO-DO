package com.example.demo.security;

import com.example.demo.TodoApplication;
import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.enums.TaskStatus;
import com.example.demo.task.repository.TaskRepository;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.enums.UserRole;
import com.example.demo.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TodoApplication.class)
@AutoConfigureMockMvc
class TaskAuthorizationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    private UserEntity alice;
    private UserEntity bob;
    private TaskEntity aliceTask;
    private TaskEntity bobTask;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        userRepository.deleteAll();

        alice = saveUser("alice", UserRole.USER);
        bob = saveUser("bob", UserRole.USER);
        saveUser("admin", UserRole.ADMIN);
        aliceTask = saveTask("Alice task", alice);
        bobTask = saveTask("Bob task", bob);
    }

    @Test
    void userCreatesTaskForSelf() throws Exception {
        mockMvc.perform(post("/api/v1/task")
                        .with(userJwt("alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"New task","message":"Mine","status":"CREATED"}
                                """))
                .andExpect(status().isOk());

        assertThat(taskRepository.findAllByUser_Username("alice"))
                .extracting(TaskEntity::getTitle)
                .contains("New task");
    }

    @Test
    void userCannotCreateTaskForAnotherUser() throws Exception {
        mockMvc.perform(post("/api/v1/task")
                        .with(userJwt("alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Not mine","message":"Denied","userId":%d}
                                """.formatted(bob.getId())))
                .andExpect(status().isForbidden());
    }

    @Test
    void userReadsOnlyOwnTasks() throws Exception {
        mockMvc.perform(get("/api/v1/task").with(userJwt("alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Alice task"));
    }

    @Test
    void userCanSearchOwnTasksByTitle() throws Exception {
        mockMvc.perform(get("/api/v1/task")
                        .param("title", "ALICE")
                        .with(userJwt("alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Alice task"));
    }

    @Test
    void userCanUpdateOwnProfileWithoutChangingRole() throws Exception {
        mockMvc.perform(put("/api/v1/auth/profile")
                        .with(userJwt("alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"alice-updated","password":"new-password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice-updated"))
                .andExpect(jsonPath("$.role").value("USER"));

        assertThat(userRepository.findByUsername("alice-updated")).isPresent();
        assertThat(userRepository.findByUsername("alice")).isEmpty();
    }

    @Test
    void userReadsOwnUserDetails() throws Exception {
        mockMvc.perform(get("/api/v1/auth/users/{id}", alice.getId())
                        .with(userJwt("alice")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(alice.getId()))
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void userCannotReadAnotherUsersDetails() throws Exception {
        mockMvc.perform(get("/api/v1/auth/users/{id}", bob.getId())
                        .with(userJwt("alice")))
                .andExpect(status().isForbidden());
    }

    @Test
    void userUpdatesOwnTask() throws Exception {
        mockMvc.perform(put("/api/v1/task/{id}", aliceTask.getId())
                        .with(userJwt("alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Updated"}
                                """))
                .andExpect(status().isOk());

        assertThat(taskRepository.findById(aliceTask.getId()).orElseThrow().getTitle())
                .isEqualTo("Updated");
    }

    @Test
    void userCannotUpdateAnotherUsersTask() throws Exception {
        mockMvc.perform(put("/api/v1/task/{id}", bobTask.getId())
                        .with(userJwt("alice"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Hacked"}
                                """))
                .andExpect(status().isForbidden());

        assertThat(taskRepository.findById(bobTask.getId()).orElseThrow().getTitle())
                .isEqualTo("Bob task");
    }

    @Test
    void adminDeletesAnyTask() throws Exception {
        mockMvc.perform(delete("/api/v1/task/{id}", bobTask.getId())
                        .with(adminJwt("admin")))
                .andExpect(status().isOk());

        assertThat(taskRepository.existsById(bobTask.getId())).isFalse();
    }

    private UserEntity saveUser(String username, UserRole role) {
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword("encoded-password");
        user.setRole(role);
        return userRepository.save(user);
    }

    private TaskEntity saveTask(String title, UserEntity owner) {
        TaskEntity task = new TaskEntity();
        task.setTitle(title);
        task.setMessage(title);
        task.setStatus(TaskStatus.CREATED);
        task.setUser(owner);
        return taskRepository.save(task);
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor userJwt(String username) {
        return jwt()
                .jwt(token -> token.subject(username))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor adminJwt(String username) {
        return jwt()
                .jwt(token -> token.subject(username))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }
}
