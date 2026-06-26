package com.example.ecommerce;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class EcommerceSecurityIntegrationTests {
	@Autowired
	MockMvc mockMvc;

	@Autowired
	ObjectMapper objectMapper;

	@Test
	void homeAndCatalogArePublic() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.application").value("eCommerce Application"));

		mockMvc.perform(get("/api/items"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(3)));
	}

	@Test
	void protectedEndpointsRequireAuthentication() throws Exception {
		mockMvc.perform(get("/api/user/me"))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/cart"))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/order/history"))
				.andExpect(status().isForbidden());
	}

	@Test
	void userCanRegisterLoginAndReadProfileWithJwtHeader() throws Exception {
		register("alice", "Password123");

		mockMvc.perform(post("/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"alice","password":"Password123"}
								"""))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.AUTHORIZATION, containsString("Bearer ")))
				.andExpect(jsonPath("$.token", notNullValue()));

		String token = login("alice", "Password123");
		mockMvc.perform(get("/api/user/me").header(HttpHeaders.AUTHORIZATION, token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("alice"));
	}

	@Test
	void registrationRejectsShortPasswordMismatchAndDuplicateUsername() throws Exception {
		mockMvc.perform(post("/api/user/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"bob","password":"short","confirmPassword":"short"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Password must be at least 8 characters"));

		mockMvc.perform(post("/api/user/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"bob","password":"Password123","confirmPassword":"Password124"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Password confirmation does not match"));

		register("bob", "Password123");
		mockMvc.perform(post("/api/user/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"bob","password":"Password123","confirmPassword":"Password123"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Username already exists"));
	}

	@Test
	void loginRejectsInvalidPassword() throws Exception {
		register("carol", "Password123");

		mockMvc.perform(post("/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"carol","password":"wrong-password"}
								"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").value("Invalid credentials"));
	}

	@Test
	void cartAndOrderHistoryAreScopedToAuthenticatedUser() throws Exception {
		register("dana", "Password123");
		register("eric", "Password123");
		String danaToken = login("dana", "Password123");
		String ericToken = login("eric", "Password123");

		mockMvc.perform(post("/api/cart/addToCart")
						.header(HttpHeaders.AUTHORIZATION, danaToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"itemId":1,"quantity":2}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(1)))
				.andExpect(jsonPath("$.items[0].quantity").value(2));

		mockMvc.perform(get("/api/cart").header(HttpHeaders.AUTHORIZATION, ericToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(0)));

		mockMvc.perform(post("/api/order/submit").header(HttpHeaders.AUTHORIZATION, danaToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.total").value(1999.98));

		mockMvc.perform(get("/api/order/history").header(HttpHeaders.AUTHORIZATION, danaToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)));

		mockMvc.perform(get("/api/order/history").header(HttpHeaders.AUTHORIZATION, ericToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void orderFailsWhenCartIsEmpty() throws Exception {
		register("fran", "Password123");
		String token = login("fran", "Password123");

		mockMvc.perform(post("/api/order/submit").header(HttpHeaders.AUTHORIZATION, token))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Cart is empty"));
	}

	private void register(String username, String password) throws Exception {
		mockMvc.perform(post("/api/user/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"%s","password":"%s","confirmPassword":"%s"}
								""".formatted(username, password, password)))
				.andExpect(status().isCreated());
	}

	private String login(String username, String password) throws Exception {
		String response = mockMvc.perform(post("/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"%s","password":"%s"}
								""".formatted(username, password)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		JsonNode json = objectMapper.readTree(response);
		return "Bearer " + json.get("token").asText();
	}
}
