package com.hms.main;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = {
	"spring.datasource.url=jdbc:h2:mem:hms;MODE=MySQL",
	"spring.datasource.username=sa", "spring.datasource.password=",
	"spring.jpa.hibernate.ddl-auto=create-drop"
})
class HmsApplicationTests {

	@Autowired
	WebApplicationContext context;

	@Test
	void patientAccess() throws Exception {
		MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
		mvc.perform(get("/patient/profile")).andExpect(status().is3xxRedirection());
		mvc.perform(get("/register")).andExpect(status().isOk());
		mvc.perform(get("/login")).andExpect(status().isOk());
		mvc.perform(post("/register")).andExpect(status().isForbidden());

		for (String name : new String[]{"Asha", "Neha"}) {
			mvc.perform(post("/register").with(csrf()).param("name", name)
					.param("email", name + "@example.com").param("mobileNo", "9876543210")
					.param("pass", "test1234").param("role", "ADMIN")
					.param("age", "22").param("weight", "65").param("bloodgroup", "B+"))
					.andExpect(redirectedUrl("/login?registered"));
		}

		MockHttpSession session = (MockHttpSession) mvc.perform(post("/login").with(csrf())
				.param("email", "asha@example.com").param("password", "test1234"))
				.andExpect(redirectedUrl("/")).andReturn().getRequest().getSession(false);
		mvc.perform(get("/patient/profile").session(session).param("email", "neha@example.com"))
				.andExpect(status().isOk()).andExpect(content().string(containsString("Asha")))
				.andExpect(content().string(not(containsString("Neha"))));
		mvc.perform(get("/admin").session(session)).andExpect(status().isForbidden());
		mvc.perform(post("/logout").session(session).with(csrf())).andExpect(redirectedUrl("/login?logout"));
	}

}
