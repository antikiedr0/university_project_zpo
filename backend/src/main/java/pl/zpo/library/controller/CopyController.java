package pl.zpo.library.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.zpo.library.service.CopyService;
import pl.zpo.library.dto.CopyResponse;

@RestController
@RequestMapping("/api/copies")
public class CopyController {

    private final CopyService copyService;

    public CopyController(CopyService copyService) {
        this.copyService = copyService;
    }

    @GetMapping("/{id}")
    public CopyResponse get(@PathVariable Long id) {
        return copyService.getCopy(id);
    }

    /** FR-09: wycofanie egzemplarza z obiegu. Wypozyczonego lub odlozonego nie mozna wycofac (BR-11). */
    @PatchMapping("/{id}/withdraw")
    public CopyResponse withdraw(@PathVariable Long id) {
        return copyService.withdraw(id);
    }
}
