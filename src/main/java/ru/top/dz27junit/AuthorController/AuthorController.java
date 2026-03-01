package ru.top.dz27junit.AuthorController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.top.dz27junit.entity.Author;
import ru.top.dz27junit.repository.AuthorRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class AuthorController {


    @Autowired
    AuthorRepository authorRepository;

    @GetMapping
    public ResponseEntity<List<Author>> getAll() {
        List<Author> list = authorRepository.findAll();
        if (list != null && !list.isEmpty()) {
            return ResponseEntity.ok().body(list);
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Author author) {
        if (author.getFirstName() == null || author.getFirstName().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "First name cannot be empty"));
        }
        if (author.getEmail() == null || !author.getEmail().contains("@")) {
            return ResponseEntity.badRequest().body("Invalid email");
        }
        Author newAuthor = authorRepository.save(author);
        return ResponseEntity.ok().body(newAuthor);
    }


    @GetMapping("/{id}")
    public ResponseEntity<Author> getById(@PathVariable Long id) {
        return authorRepository
                .findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Author> update(@PathVariable Long id, @RequestBody Author author) {
        return authorRepository
                .findById(id)
                .map(exist -> {
                    if (author.getFirstName() != null)
                        exist.setFirstName(author.getFirstName());
                    if (author.getEmail() != null)
                        exist.setEmail(author.getEmail());
                    if (author.getAge() != null)
                        exist.setAge(author.getAge());
                    if (author.getLastName() != null)
                        exist.setLastName(author.getLastName());
                    exist.setActive(author.isActive());

                    Author saved = authorRepository.save(exist);
                    return ResponseEntity.ok().body(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        return authorRepository
                .findById(id)
                .map(author -> {
                    authorRepository.delete(author);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

}