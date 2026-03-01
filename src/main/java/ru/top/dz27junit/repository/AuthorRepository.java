package ru.top.dz27junit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.top.dz27junit.entity.Author;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}
