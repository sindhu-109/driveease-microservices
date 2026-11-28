package com.driveease.user;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "jwt.secret=test-only-driveease-signing-secret-000000000000000000000000",
        "spring.datasource.url=jdbc:h2:mem:user-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class Ms1UserServiceApplicationTests {

	@Autowired private MockMvc mvc;

	@Test
	void contextLoads() {
	}

	@Test
	void adminCanSignUpAndSignInWithoutAuthentication() throws Exception {
		mvc.perform(post("/ms1/signup").contentType(MediaType.APPLICATION_JSON)
					.header("Authorization", "Bearer stale-token")
					.content("{\"username\":\"admin-integration\",\"password\":\"password123\",\"role\":\"ADMIN\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("ADMIN"));

		mvc.perform(post("/ms1/signin").contentType(MediaType.APPLICATION_JSON)
					.header("Authorization", "Bearer stale-token")
					.content("{\"username\":\"admin-integration\",\"password\":\"password123\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("ADMIN"))
				.andExpect(jsonPath("$.token").isNotEmpty());
	}

}
