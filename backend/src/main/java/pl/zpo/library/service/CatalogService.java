package pl.zpo.library.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zpo.library.exception.BusinessRuleViolationException;
import pl.zpo.library.exception.ResourceNotFoundException;
import pl.zpo.library.model.Author;
import pl.zpo.library.model.Book;
import pl.zpo.library.model.Category;
import pl.zpo.library.model.CopyStatus;
import pl.zpo.library.model.Isbn;
import pl.zpo.library.model.LibraryItem;
import pl.zpo.library.model.Magazine;
import pl.zpo.library.repository.AuthorRepository;
import pl.zpo.library.repository.CopyCountView;
import pl.zpo.library.repository.CopyRepository;
import pl.zpo.library.repository.ItemSearchCriteria;
import pl.zpo.library.repository.ItemSpecifications;
import pl.zpo.library.repository.LibraryItemRepository;
import pl.zpo.library.dto.AuthorRequest;
import pl.zpo.library.dto.BookRequest;
import pl.zpo.library.dto.ItemDetailsResponse;
import pl.zpo.library.dto.ItemRequest;
import pl.zpo.library.dto.ItemSummaryResponse;
import pl.zpo.library.dto.MagazineRequest;
import pl.zpo.library.dto.PageResponse;
import pl.zpo.library.mapper.CopyCounts;
import pl.zpo.library.mapper.ItemMapper;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** Przypadki uzycia katalogu: wyszukiwanie, szczegoly, dodawanie, edycja i usuwanie pozycji. */
@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final LibraryItemRepository itemRepository;
    private final CopyRepository copyRepository;
    private final AuthorRepository authorRepository;
    private final CategoryService categoryService;
    private final LibraryItemFactory itemFactory;
    private final ItemMapper itemMapper;

    public CatalogService(LibraryItemRepository itemRepository, CopyRepository copyRepository,
                          AuthorRepository authorRepository, CategoryService categoryService,
                          LibraryItemFactory itemFactory, ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.copyRepository = copyRepository;
        this.authorRepository = authorRepository;
        this.categoryService = categoryService;
        this.itemFactory = itemFactory;
        this.itemMapper = itemMapper;
    }

    public PageResponse<ItemSummaryResponse> search(ItemSearchCriteria criteria, Pageable pageable) {
        Page<LibraryItem> page = itemRepository.findAll(ItemSpecifications.matching(criteria), pageable);
        Map<Long, CopyCounts> counts = countCopies(page.map(LibraryItem::getId).getContent());
        return PageResponse.of(page,
                item -> itemMapper.toSummary(item, counts.getOrDefault(item.getId(), CopyCounts.NONE)));
    }

    public ItemDetailsResponse getItem(Long id) {
        return toDetails(require(id));
    }

    @Transactional
    public ItemDetailsResponse create(ItemRequest request) {
        Category category = categoryService.require(request.categoryId());
        if (request instanceof BookRequest book) {
            ensureIsbnIsFree(Isbn.of(book.isbn()), null);
        }
        LibraryItem item = itemFactory.create(request, category, authorsOf(request));
        return toDetails(itemRepository.save(item));
    }

    @Transactional
    public ItemDetailsResponse update(Long id, ItemRequest request) {
        LibraryItem item = require(id);
        Category category = categoryService.require(request.categoryId());
        // typ pozycji nie moze sie zmienic: ksiazka zostaje ksiazka
        switch (request) {
            case BookRequest r when item instanceof Book book -> {
                Isbn isbn = Isbn.of(r.isbn());
                ensureIsbnIsFree(isbn, book.getId());
                book.updateDetails(isbn, r.publisher(), r.pageCount(), resolveAuthors(r.authors()));
            }
            case MagazineRequest r when item instanceof Magazine magazine ->
                    magazine.updateDetails(r.issn(), r.issueNumber());
            default -> throw new BusinessRuleViolationException("ITEM_TYPE_MISMATCH",
                    "Nie można zmienić typu pozycji " + item.getType() + ".");
        }
        item.updateBasicInfo(request.title(), request.publicationYear(), category, request.description());
        return toDetails(item);
    }

    /** BR-11: nie mozna usunac pozycji, ktorej egzemplarz jest wypozyczony lub odlozony. */
    @Transactional
    public void delete(Long id) {
        LibraryItem item = require(id);
        if (copyRepository.existsByItemIdAndStatusIn(id, List.of(CopyStatus.LOANED, CopyStatus.RESERVED))) {
            throw new BusinessRuleViolationException("ITEM_HAS_COPIES_IN_CIRCULATION",
                    "Nie można usunąć pozycji, której egzemplarze są wypożyczone lub zarezerwowane.");
        }
        copyRepository.deleteByItemId(id);
        itemRepository.delete(item);
    }

    LibraryItem require(Long id) {
        return itemRepository.findWithCategoryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("item", id));
    }

    private ItemDetailsResponse toDetails(LibraryItem item) {
        CopyCounts counts = countCopies(List.of(item.getId())).getOrDefault(item.getId(), CopyCounts.NONE);
        return itemMapper.toDetails(item, counts);
    }

    private Map<Long, CopyCounts> countCopies(Collection<Long> itemIds) {
        if (itemIds.isEmpty()) {
            return Map.of();
        }
        return copyRepository.countByItemIds(itemIds).stream()
                .collect(Collectors.toMap(CopyCountView::getItemId,
                        v -> new CopyCounts(v.getTotal(), v.getAvailable())));
    }

    private void ensureIsbnIsFree(Isbn isbn, Long ownId) {
        itemRepository.findBookIdByIsbn(isbn)
                .filter(existingId -> !Objects.equals(existingId, ownId))
                .ifPresent(existingId -> {
                    throw new BusinessRuleViolationException("ISBN_ALREADY_EXISTS",
                            "Książka z ISBN " + isbn + " już jest w katalogu.");
                });
    }

    private List<Author> authorsOf(ItemRequest request) {
        return request instanceof BookRequest book ? resolveAuthors(book.authors()) : List.of();
    }

    /** Uzywa istniejacego autora o tym samym imieniu i nazwisku albo tworzy nowego. */
    private List<Author> resolveAuthors(List<AuthorRequest> requests) {
        return requests.stream()
                .map(a -> authorRepository
                        .findFirstByFirstNameIgnoreCaseAndLastNameIgnoreCase(a.firstName().strip(), a.lastName().strip())
                        .orElseGet(() -> authorRepository.save(new Author(a.firstName(), a.lastName()))))
                .distinct()
                .toList();
    }
}
