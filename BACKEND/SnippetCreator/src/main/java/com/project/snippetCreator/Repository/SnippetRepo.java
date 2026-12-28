package com.project.snippetCreator.Repository;

import com.project.snippetCreator.Entity.Snippet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SnippetRepo extends JpaRepository<Snippet,Long> {

    List<Snippet> findByCreatedBy(String createdBy);
}
