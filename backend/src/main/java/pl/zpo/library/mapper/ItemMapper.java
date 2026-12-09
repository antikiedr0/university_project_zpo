package pl.zpo.library.mapper;

import org.springframework.stereotype.Component;
import pl.zpo.library.model.Author;
import pl.zpo.library.model.Book;
import pl.zpo.library.model.LibraryItem;
import pl.zpo.library.model.Magazine;
import pl.zpo.library.dto.ItemDetailsResponse;
import pl.zpo.library.dto.ItemDetailsResponse.BookDetails;
import pl.zpo.library.dto.ItemDetailsResponse.MagazineDetails;
import pl.zpo.library.dto.ItemSummaryResponse;

import java.util.List;

@Component
public class ItemMapper {

    private final CategoryMapper categoryMapper;
    private final AuthorMapper authorMapper;

    public ItemMapper(CategoryMapper categoryMapper, AuthorMapper authorMapper) {
        this.categoryMapper = categoryMapper;
        this.authorMapper = authorMapper;
    }

    public ItemSummaryResponse toSummary(LibraryItem item, CopyCounts counts) {
        List<String> authors = item instanceof Book book
                ? book.getAuthors().stream().map(Author::getFullName).toList()
                : List.of();
        return new ItemSummaryResponse(item.getId(), item.getType(), item.getTitle(), item.getPublicationYear(),
                categoryMapper.toResponse(item.getCategory()), authors, counts.available(), counts.total());
    }

    public ItemDetailsResponse toDetails(LibraryItem item, CopyCounts counts) {
        BookDetails book = null;
        MagazineDetails magazine = null;
        switch (item) {
            case Book b -> book = new BookDetails(b.getIsbn().value(), b.getPublisher(), b.getPageCount(),
                    authorMapper.toResponses(b.getAuthors()));
            case Magazine m -> magazine = new MagazineDetails(m.getIssn(), m.getIssueNumber());
            default -> throw new IllegalStateException("Nieznany typ pozycji: " + item.getClass());
        }
        return new ItemDetailsResponse(item.getId(), item.getType(), item.getTitle(), item.getPublicationYear(),
                categoryMapper.toResponse(item.getCategory()), item.getDescription(),
                item.getLoanPeriod().getDays(), counts.available(), counts.total(), book, magazine);
    }
}
