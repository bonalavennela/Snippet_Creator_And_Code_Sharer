package com.project.snippetCreator.Service;

import com.project.snippetCreator.Entity.Snippet;
import com.project.snippetCreator.Repository.SnippetRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ISnippetService {

    @Autowired
    private SnippetRepo snippetRepo;

    public Snippet saveSnippet(Snippet snippet) {
        return snippetRepo.save(snippet);
    }

    public List<Snippet> getAllSnippets() {
        return snippetRepo.findAll();
    }

    public List<Snippet> getSnippetsByUser(String createdBy) {
        return snippetRepo.findByCreatedBy(createdBy);
    }

    public Optional<Snippet> getSnippetById(Long snippetId) {
        Optional<Snippet> snippet = snippetRepo.findById(snippetId);
        return snippet;
    }
}
