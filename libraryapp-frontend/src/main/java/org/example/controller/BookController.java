package org.example.controller;

import org.example.model.Book;
import org.example.dto.AuthorDto;
import org.example.service.AuthorService;
import org.example.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import jakarta.validation.Valid;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

@Controller
@RequestMapping("/books")
public class BookController {
    @Autowired
    private BookService bookService;
    @Autowired
    private AuthorService authorService;

    @Value("${file.upload-dir:uploads}") //property injection with fallback
    private String uploadDir;

    @GetMapping("/image/{filename}")
    public ResponseEntity<byte[]> getImage(@PathVariable String filename) throws IOException {
        Path imagePath = Paths.get(uploadDir, filename);
        if (!Files.exists(imagePath)) {
            return ResponseEntity.notFound().build();
        }
        byte[] imageData = Files.readAllBytes(imagePath);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(imageData);
    }

    @GetMapping        //optional parameters
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String sort,
                       @RequestParam(required = false) String title,
                       @RequestParam(required = false) String author,
                       @RequestParam(required = false) String genre,
                       @RequestParam(required = false) String startDate,
                       @RequestParam(required = false) String endDate,
                       Model model) {
        LocalDate start = null;
        LocalDate end = null;
        
        // Parse dates if provided
        if (startDate != null && !startDate.isBlank()) {
            try {
                start = LocalDate.parse(startDate);
            } catch (Exception e) {
                // Invalid date format, ignore
            }
        }
        if (endDate != null && !endDate.isBlank()) {
            try {
                end = LocalDate.parse(endDate);
            } catch (Exception e) {
                // Invalid date format, ignore
            }
        }
        
        // Determine if searching or listing all
        boolean hasSearchCriteria = (title != null && !title.isBlank()) ||
                                    (author != null && !author.isBlank()) ||
                                    (genre != null && !genre.isBlank()) ||
                                    start != null || end != null;
        
        Page<Book> books;
        if (hasSearchCriteria) {
            books = bookService.searchByMultipleCriteria(title, author, genre, start, end, page, size);
        } else {
            books = bookService.list(page, size, sort, "ASC");
        }
        
        model.addAttribute("books", books);
        model.addAttribute("searchTitle", title);
        model.addAttribute("searchAuthor", author);
        model.addAttribute("searchGenre", genre);
        model.addAttribute("searchStartDate", startDate);
        model.addAttribute("searchEndDate", endDate);
        model.addAttribute("authors", authorService.listAuthorsFromApi());
        return "list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("authors", authorService.listAuthorsFromApi());
        return "form";
    }

    @PreAuthorize("hasAnyRole('ADMIN_LIBRARIAN','LIBRARIAN')")
    @PostMapping("/save")
    public String save(@ModelAttribute Book book, BindingResult bindingResult,
                       @RequestParam(required = false) MultipartFile coverFile,
                       @RequestParam(required = false) String authorId,
                       Model model) throws IOException {
        
        // Ensure title is not blank
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            bindingResult.rejectValue("title", "error.title", "Title is required");
        }
        
        // Fetch and populate author name from ID
        // if (authorId != null && !authorId.isBlank()) {
        //     try {
        //         Long authId = Long.parseLong(authorId);
        //         var authorOpt = authorService.findById(authId);
        //         if (authorOpt.isPresent()) {
        //             book.setAuthorId(authorId);
        //             book.setAuthorName(authorOpt.get().getName());
        //         }
        //     } catch (NumberFormatException e) {
        //         bindingResult.rejectValue("authorId", "error.author", "Invalid author selected");
        //     }
        // }

        


        if (bindingResult.hasErrors()) {
            model.addAttribute("authors", authorService.listAuthorsFromApi());
            return "form";
        }

        if (coverFile != null && !coverFile.isEmpty()) {
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);
            String filename = System.currentTimeMillis() + "-" + coverFile.getOriginalFilename();
            Path target = dir.resolve(filename);
            coverFile.transferTo(target);
            book.setCoverImagePath(filename);
        }

        // small convenience: if publicationDate is null, set today
        if (book.getPublicationDate() == null) book.setPublicationDate(LocalDate.now());

        bookService.save(book);
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        var opt = bookService.findById(id);
        if (opt.isEmpty()) return "redirect:/books";
        model.addAttribute("book", opt.get());
        model.addAttribute("authors", authorService.listAuthorsFromApi());
        return "form";
    }

    
    @PreAuthorize("hasRole('ADMIN_LIBRARIAN')")
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        bookService.deleteById(id);
        return "redirect:/books";
        }

    

}
