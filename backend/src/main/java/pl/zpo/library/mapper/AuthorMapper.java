package pl.zpo.library.mapper;

import org.springframework.stereotype.Component;
import pl.zpo.library.model.Author;
import pl.zpo.library.dto.AuthorResponse;

@Component
public class AuthorMapper implements Mapper<Author, AuthorResponse> {

    @Override
    public AuthorResponse toResponse(Author author) {
        return new AuthorResponse(author.getId(), author.getFirstName(), author.getLastName());
    }
}
