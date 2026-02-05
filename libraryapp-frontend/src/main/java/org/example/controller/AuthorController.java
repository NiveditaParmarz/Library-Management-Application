package org.example.controller;

import org.example.dto.AuthorDto;
import org.example.service.AuthorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/authors")
public class AuthorController {

    @Autowired
    private AuthorService authorService;

    @GetMapping
    public String listAuthors(Model model) {
        model.addAttribute("authors", authorService.listAuthorsFromApi());
        return "authors-list";
    }

    @GetMapping("/add")
    public String showAddAuthorForm(Model model) {
        model.addAttribute("author", new AuthorDto());
        return "author-form";
    }

    @PostMapping("/save")
    public String saveAuthor(AuthorDto author, Model model) {
        try {
            authorService.saveAuthorToApi(author);
            return "redirect:/authors";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to save author: " + e.getMessage());
            model.addAttribute("author", author);
            return "author-form";
        }
    }
}
