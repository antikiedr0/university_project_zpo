package pl.zpo.library.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.zpo.library.model.ItemType;
import pl.zpo.library.repository.ItemSearchCriteria;
import pl.zpo.library.service.CatalogService;
import pl.zpo.library.service.CopyService;
import pl.zpo.library.dto.CopyRequest;
import pl.zpo.library.dto.CopyResponse;
import pl.zpo.library.dto.ItemDetailsResponse;
import pl.zpo.library.dto.ItemRequest;
import pl.zpo.library.dto.ItemSummaryResponse;
import pl.zpo.library.dto.PageResponse;

import java.net.URI;
import java.util.List;

/** Katalog pozycji i ich egzemplarze. */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final CatalogService catalogService;
    private final CopyService copyService;

    public ItemController(CatalogService catalogService, CopyService copyService) {
        this.catalogService = catalogService;
        this.copyService = copyService;
    }

    /** FR-05, FR-06: katalog z wyszukiwaniem, filtrami i paginacja. */
    @GetMapping
    public PageResponse<ItemSummaryResponse> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) ItemType type,
            @RequestParam(defaultValue = "false") boolean availableOnly,
            @PageableDefault(size = 20, sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {
        return catalogService.search(new ItemSearchCriteria(query, categoryId, type, availableOnly), pageable);
    }

    /** FR-07: szczegoly pozycji z liczba dostepnych egzemplarzy. */
    @GetMapping("/{id}")
    public ItemDetailsResponse get(@PathVariable Long id) {
        return catalogService.getItem(id);
    }

    /** FR-08: dodanie ksiazki lub czasopisma (pole "type" w JSON). */
    @PostMapping
    public ResponseEntity<ItemDetailsResponse> create(@Valid @RequestBody ItemRequest request) {
        ItemDetailsResponse created = catalogService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ItemDetailsResponse update(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return catalogService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        catalogService.delete(id);
    }

    @GetMapping("/{id}/copies")
    public List<CopyResponse> copies(@PathVariable Long id) {
        return copyService.findByItem(id);
    }

    /** FR-09: dodanie egzemplarza pozycji. */
    @PostMapping("/{id}/copies")
    public ResponseEntity<CopyResponse> addCopy(@PathVariable Long id, @Valid @RequestBody CopyRequest request) {
        CopyResponse created = copyService.addCopy(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/copies/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }
}
