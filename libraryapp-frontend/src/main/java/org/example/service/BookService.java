package org.example.service;

import org.example.model.Book;
import org.example.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class BookService {
    @Autowired
    private BookRepository bookRepository;

    public Page<Book> list(int page, int size, String sortBy, String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction == null ? "ASC" : direction), (sortBy == null ? "title" : sortBy));
        Pageable pageable = PageRequest.of(page, size, sort);
        return bookRepository.findAll(pageable);
    }

    public Page<Book> searchByTitle(String title, int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy == null ? "title" : sortBy));
        return bookRepository.findByTitleContainingIgnoreCase(title == null ? "" : title, pageable);
    }

    public Page<Book> searchByMultipleCriteria(String title, String author, String genre, 
                                                LocalDate startDate, LocalDate endDate, 
                                                int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title"));
        
        // Get all books and filter in memory for complex multi-criteria search
        var allBooks = bookRepository.findAll();
        
        var filteredBooks = allBooks.stream()
            .filter(b -> title == null || title.isBlank() || 
                        b.getTitle().toLowerCase().contains(title.toLowerCase()))
            .filter(b -> author == null || author.isBlank() || 
                        (b.getAuthorName() != null && b.getAuthorName().toLowerCase().contains(author.toLowerCase())))
            .filter(b -> genre == null || genre.isBlank() || 
                        (b.getGenre() != null && b.getGenre().toLowerCase().contains(genre.toLowerCase())))
            .filter(b -> {
                if (startDate == null && endDate == null) return true;
                if (startDate != null && b.getPublicationDate() != null && b.getPublicationDate().isBefore(startDate)) return false;
                if (endDate != null && b.getPublicationDate() != null && b.getPublicationDate().isAfter(endDate)) return false;
                return true;
            })
            .sorted((b1, b2) -> b1.getTitle().compareTo(b2.getTitle()))
            .toList();
        
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredBooks.size());
        var pageContent = filteredBooks.subList(start, Math.max(start, end));
        
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, filteredBooks.size());
    }

    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }

    public Book save(Book b) { return bookRepository.save(b); }
    public Optional<Book> findById(Long id) { return bookRepository.findById(id); }
}
