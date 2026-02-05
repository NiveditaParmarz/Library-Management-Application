package org.example.service;

import org.example.dto.AuthorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

// @Service
// public class AuthorService {
//     @Autowired
//     private AuthorRepository authorRepository;

//     private final RestTemplate rest = new RestTemplate();

//     @Value("${author.service.url:}")
//     private String authorServiceUrl;

//     public List<Author> listAllAuthors() {
//         return authorRepository.findAll();
//     }

//     public Page<Author> listAuthors(int page, int size) {
//         Pageable pageable = PageRequest.of(page, size);
//         return authorRepository.findAll(pageable);
//     }

//     public Author save(Author author) {
//         return authorRepository.save(author);
//     }

//     public Optional<Author> findById(Long id) {
//         return authorRepository.findById(id);
//     }

//     public List<AuthorDto> listExternalAuthors() {
//         if (authorServiceUrl == null || authorServiceUrl.isBlank()) return Collections.emptyList();
//         try {
//             AuthorDto[] arr = rest.getForObject(authorServiceUrl, AuthorDto[].class);
//             return arr == null ? Collections.emptyList() : Arrays.asList(arr);
//         } catch (Exception e) {
//             return Collections.emptyList();
//         }
//     }
// }


@Service
public class AuthorService {

    @Autowired
    private RestTemplate rest;

    @Value("${author.service.url}")
    private String authorServiceUrl;

    public List<AuthorDto> listAuthorsFromApi() {
        try {
            AuthorDto[] arr =
                rest.getForObject(authorServiceUrl, AuthorDto[].class);
            return arr == null ? List.of() : Arrays.asList(arr);
        } catch (Exception e) {
            return List.of();
        }
    }

     // SAVE author via Application 2
    public void saveAuthorToApi(AuthorDto author) {
        rest.postForObject(authorServiceUrl, author, AuthorDto.class);
    }
}

