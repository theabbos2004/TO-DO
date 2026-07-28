package com.example.demo;

import com.example.demo.user.entity.User;
import com.example.demo.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TodoApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void contextLoads() {
	}

	@Test
	void registersUserAndHashesPassword() throws Exception {
		mockMvc.perform(post("/api/auth/register")
						.contentType("application/json")
						.content("""
								{
								  "name": "Ali Valiyev",
								  "email": "  ALI.TEST@example.com ",
								  "password": "securePass123"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name").value("Ali Valiyev"))
				.andExpect(jsonPath("$.email").value("ali.test@example.com"))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());

		User savedUser = userRepository.findByEmail("ali.test@example.com").orElseThrow();
		assertThat(savedUser.getPasswordHash()).isNotEqualTo("securePass123");
		assertThat(passwordEncoder.matches("securePass123", savedUser.getPasswordHash())).isTrue();
	}

	@Test
	void rejectsDuplicateEmailIgnoringCase() throws Exception {
		register("duplicate@example.com", "securePass123")
				.andExpect(status().isCreated());

		register("DUPLICATE@example.com", "anotherPass123")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));
	}

	@Test
	void logsInAndReturnsJwt() throws Exception {
		register("login@example.com", "securePass123")
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/auth/login")
						.contentType("application/json")
						.content("""
								{
								  "email": "LOGIN@example.com",
								  "password": "securePass123"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.expiresIn").value(3600))
				.andExpect(jsonPath("$.user.email").value("login@example.com"));
	}

	@Test
	void rejectsInvalidPassword() throws Exception {
		register("wrong-password@example.com", "securePass123")
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/auth/login")
						.contentType("application/json")
						.content("""
								{
								  "email": "wrong-password@example.com",
								  "password": "incorrectPassword"
								}
								"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
	}

	@Test
	void validatesRegistrationRequest() throws Exception {
		mockMvc.perform(post("/api/auth/register")
						.contentType("application/json")
						.content("""
								{
								  "name": "",
								  "email": "not-an-email",
								  "password": "short"
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.fieldErrors.name").exists())
				.andExpect(jsonPath("$.fieldErrors.email").exists())
				.andExpect(jsonPath("$.fieldErrors.password").exists());
	}

	private org.springframework.test.web.servlet.ResultActions register(String email, String password)
			throws Exception {
		return mockMvc.perform(post("/api/auth/register")
				.contentType("application/json")
				.content("""
						{
						  "name": "Test User",
						  "email": "%s",
						  "password": "%s"
						}
						""".formatted(email, password)));
	}

}
