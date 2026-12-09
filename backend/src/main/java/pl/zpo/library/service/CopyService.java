package pl.zpo.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zpo.library.exception.BusinessRuleViolationException;
import pl.zpo.library.exception.ResourceNotFoundException;
import pl.zpo.library.model.Copy;
import pl.zpo.library.model.LibraryItem;
import pl.zpo.library.repository.CopyRepository;
import pl.zpo.library.dto.CopyRequest;
import pl.zpo.library.dto.CopyResponse;
import pl.zpo.library.mapper.CopyMapper;

import java.util.List;

/** Przypadki uzycia egzemplarzy: lista, dodawanie (FR-09) i wycofywanie z obiegu. */
@Service
@Transactional(readOnly = true)
public class CopyService {

    private final CopyRepository copyRepository;
    private final CatalogService catalogService;
    private final CopyMapper copyMapper;

    public CopyService(CopyRepository copyRepository, CatalogService catalogService, CopyMapper copyMapper) {
        this.copyRepository = copyRepository;
        this.catalogService = catalogService;
        this.copyMapper = copyMapper;
    }

    public List<CopyResponse> findByItem(Long itemId) {
        catalogService.require(itemId);
        return copyMapper.toResponses(copyRepository.findByItemIdOrderByInventoryNumber(itemId));
    }

    public CopyResponse getCopy(Long copyId) {
        return copyMapper.toResponse(require(copyId));
    }

    @Transactional
    public CopyResponse addCopy(Long itemId, CopyRequest request) {
        LibraryItem item = catalogService.require(itemId);
        if (copyRepository.existsByInventoryNumber(request.inventoryNumber().strip())) {
            throw new BusinessRuleViolationException("INVENTORY_NUMBER_TAKEN",
                    "Egzemplarz o numerze " + request.inventoryNumber().strip() + " już istnieje.");
        }
        Copy copy = new Copy(item, request.inventoryNumber(), request.shelfLocation(), request.acquiredAt());
        return copyMapper.toResponse(copyRepository.save(copy));
    }

    /** Stan egzemplarza sam decyduje, czy wycofanie jest dozwolone (BR-11). */
    @Transactional
    public CopyResponse withdraw(Long copyId) {
        Copy copy = require(copyId);
        copy.withdraw();
        return copyMapper.toResponse(copy);
    }

    private Copy require(Long copyId) {
        return copyRepository.findById(copyId)
                .orElseThrow(() -> new ResourceNotFoundException("copy", copyId));
    }
}
