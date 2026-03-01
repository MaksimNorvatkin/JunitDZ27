package ru.top.dz27junit.controller;

import com.github.javafaker.Faker;
import org.junit.jupiter.api.*;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import ru.top.dz27junit.entity.Author;
import ru.top.dz27junit.repository.AuthorRepository;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.Random.class)
public class AuthorControllerTest {
    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private MockMvc mockMvc;

    private Faker faker = new Faker();

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        authorRepository.deleteAll();
        System.out.println("БД очищена перед тестом");
    }

    @AfterEach
    void tearDown() {
        authorRepository.deleteAll();  // Очищаем БД
        System.out.println("БД очищена после теста");
    }
    @Order(5)
    @Test
    public void create_author_with_empty_name_returns_bad_request() throws Exception {
        Author author = new Author();
        author.setFirstName("");
        author.setLastName(faker.name().lastName());
        author.setEmail(faker.internet().emailAddress());
        author.setAge(faker.number().numberBetween(1, 100));
        author.setActive(true);


        mockMvc.perform(
                        post("/api/home")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(author)))
                .andExpect(status().isBadRequest());
    }
    @Order(4)
    @Test
    public void create_author_with_invalid_email_returns_bad_request() throws Exception {
        Author author = new Author();
        author.setFirstName(faker.name().firstName());
        author.setEmail("notanemail");

        mockMvc.perform(
                        post("/api/home")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(author)))
                .andExpect(status().isBadRequest());
    }
    @Order(3)
    @Test
    public void update_author_existing_id_returns_updated_author() throws Exception {
        Author originalAuthor = new Author();
        originalAuthor.setFirstName(faker.name().firstName());
        originalAuthor.setLastName(faker.name().lastName());
        originalAuthor.setEmail(faker.internet().emailAddress());
        originalAuthor.setAge(faker.number().numberBetween(1, 100));
        originalAuthor.setActive(true);

        Author savedAuthor = authorRepository.save(originalAuthor);

        Author updatedAuthor = new Author();
        updatedAuthor.setFirstName(faker.name().firstName());
        updatedAuthor.setLastName(faker.name().lastName());
        updatedAuthor.setEmail(faker.internet().emailAddress());
        updatedAuthor.setAge(faker.number().numberBetween(1, 100));
        updatedAuthor.setActive(false);

        mockMvc.perform(
                        put("/api/home/{id}", savedAuthor.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updatedAuthor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is(updatedAuthor.getFirstName())))
                .andExpect(jsonPath("$.lastName", is(updatedAuthor.getLastName())))
                .andExpect(jsonPath("$.email", is(updatedAuthor.getEmail())))
                .andExpect(jsonPath("$.age", is(updatedAuthor.getAge())))
                .andExpect(jsonPath("$.active", is(updatedAuthor.isActive())));

    }
    @Order(2)
    @Test
    public void update_author_non_existing_id_returns_not_found() throws Exception {

        Author author = new Author();
        author.setFirstName(faker.name().firstName());
        author.setLastName(faker.name().lastName());
        author.setEmail(faker.internet().emailAddress());
        author.setAge(faker.number().numberBetween(1, 100));
        author.setActive(true);

        mockMvc.perform(
                        put("/api/home/{id}", 9999999)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(author)))
                .andExpect(status().isNotFound());

    }

    private void add_10_author() {
        List<Author> authors = new ArrayList<>();

        if (authorRepository.count() < 10) {
            for (int i = 0; i < 10; i++) {
                Author author = new Author();

                String firstName = faker.name().firstName();
                String lastName = faker.name().lastName();
                int age = faker.number().numberBetween(0, 100);
                String email = faker.internet().emailAddress();

                author.setLastName(lastName);
                author.setFirstName(firstName);
                author.setAge(age);
                author.setEmail(email);

                authors.add(author);
            }
            authorRepository.saveAll(authors);
        }
    }
    @Order(1)
    @Test
    public void get_all_authors_with_data_returns_list() throws Exception {
        add_10_author();
        mockMvc.perform(
                        get("/api/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].firstName").exists())
                .andExpect(jsonPath("$[0].email").exists());
    }
}


