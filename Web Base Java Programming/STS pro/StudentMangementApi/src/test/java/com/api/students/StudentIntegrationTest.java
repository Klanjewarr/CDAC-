package com.api.students;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.api.students.entity.Student;
import com.api.students.repository.StudentRepository;
import com.api.students.service.EmailService;

@SpringBootTest
@AutoConfigureMockMvc
class StudentIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private StudentRepository studentRepository;

	// Mock only the external side effect so tests never send real Gmail emails
	@MockitoBean
	private EmailService emailService;

	@BeforeEach
	void setUp() {
		studentRepository.deleteAll();
	}

	@Test
	void addStudent_persistsToDatabaseAndSendsWelcomeEmail() throws Exception {
		String body = """
				{
				  "name": "Asha",
				  "email": "asha@example.com",
				  "city": "Pune"
				}
				""";

		mockMvc.perform(post("/students/")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Asha"))
				.andExpect(jsonPath("$.email").value("asha@example.com"))
				.andExpect(jsonPath("$.city").value("Pune"));

		assertEquals(1, studentRepository.count());
		verify(emailService).sendWelcomeMessage("asha@example.com", "Asha");
	}

	@Test
	void getStudents_whenEmpty_returns404() throws Exception {
		mockMvc.perform(get("/students/"))
				.andExpect(status().isNotFound());
	}

	@Test
	void getStudents_whenPopulated_returns302AndList() throws Exception {
		studentRepository.save(new Student("Asha", "asha@example.com", "Pune"));

		mockMvc.perform(get("/students/"))
				.andExpect(status().isFound())
				.andExpect(jsonPath("$[0].name").value("Asha"))
				.andExpect(jsonPath("$[0].city").value("Pune"));
	}

	@Test
	void getStudentById_returns302AndStudent() throws Exception {
		Student saved = studentRepository.save(new Student("Rohan", "rohan@example.com", "Mumbai"));

		mockMvc.perform(get("/students/" + saved.getId()))
				.andExpect(status().isFound())
				.andExpect(jsonPath("$.name").value("Rohan"))
				.andExpect(jsonPath("$.city").value("Mumbai"));
	}

	@Test
	void updateStudent_updatesRecordInDatabase() throws Exception {
		Student saved = studentRepository.save(new Student("Old", "old@example.com", "Delhi"));

		String updateBody = """
				{
				  "name": "New",
				  "email": "new@example.com",
				  "city": "Pune"
				}
				""";

		mockMvc.perform(put("/students/" + saved.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(updateBody))
				.andExpect(status().isOk());

		Student updated = studentRepository.findById(saved.getId()).orElseThrow();
		assertEquals("New", updated.getName());
		assertEquals("new@example.com", updated.getEmail());
		assertEquals("Pune", updated.getCity());
	}

	@Test
	void deleteStudent_removesRecordFromDatabase() throws Exception {
		Student saved = studentRepository.save(new Student("Rohan", "rohan@example.com", "Mumbai"));

		mockMvc.perform(delete("/students/" + saved.getId()))
				.andExpect(status().isAccepted());

		assertTrue(studentRepository.findById(saved.getId()).isEmpty());
	}
}
