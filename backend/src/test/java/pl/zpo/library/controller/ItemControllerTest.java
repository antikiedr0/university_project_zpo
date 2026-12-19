package pl.zpo.library.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.zpo.library.dto.PageResponse;
import pl.zpo.library.exception.IllegalStateTransitionException;
import pl.zpo.library.exception.ResourceNotFoundException;
import pl.zpo.library.model.ItemType;
import pl.zpo.library.repository.ItemSearchCriteria;
import pl.zpo.library.security.JwtAuthenticationFilter;
import pl.zpo.library.service.CatalogService;
import pl.zpo.library.service.CopyService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// testy warstwy web: walidacja, mapowanie bledow i parametry, serwisy sa zamockowane
// jwt filter wylaczony, bo potrzebuje calej reszty security - to sprawdzamy osobno w testach integracyjnych
@WebMvcTest(controllers = {ItemController.class, CopyController.class},
        excludeFilters = @Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class))
class ItemControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CatalogService catalogService;

    @MockitoBean
    private CopyService copyService;

    @Test
    void invalidBookIsRejectedWithFieldErrors() throws Exception {
        String body = """
                {"type": "BOOK", "title": "", "categoryId": 1, "isbn": "9780132350884", "authors": []}
                """;

        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[?(@.field == 'title')]").exists())
                .andExpect(jsonPath("$.errors[?(@.field == 'authors')]").exists());
        verifyNoInteractions(catalogService);
    }

    @Test
    void requestWithoutTypeIsMalformed() throws Exception {
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON).content("{\"title\": \"X\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void missingItemReturns404() throws Exception {
        when(catalogService.getItem(99L)).thenThrow(new ResourceNotFoundException("item", 99L));

        mvc.perform(get("/api/items/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("ITEM_NOT_FOUND"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void illegalStateTransitionReturns409() throws Exception {
        when(copyService.withdraw(5L)).thenThrow(new IllegalStateTransitionException("LOANED", "wycofanie"));

        mvc.perform(patch("/api/copies/5/withdraw"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ILLEGAL_STATE_TRANSITION"));
    }

    @Test
    void searchParametersArePassedToService() throws Exception {
        when(catalogService.search(any(), any())).thenReturn(new PageResponse<>(List.of(), 0, 5, 0, 0));

        mvc.perform(get("/api/items")
                        .param("query", "tolkien")
                        .param("type", "BOOK")
                        .param("availableOnly", "true")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        ArgumentCaptor<ItemSearchCriteria> criteria = ArgumentCaptor.forClass(ItemSearchCriteria.class);
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(catalogService).search(criteria.capture(), pageable.capture());
        assertThat(criteria.getValue()).isEqualTo(new ItemSearchCriteria("tolkien", null, ItemType.BOOK, true));
        assertThat(pageable.getValue().getPageSize()).isEqualTo(5);
        assertThat(pageable.getValue().getSort().getOrderFor("title")).isNotNull();
    }

    @Test
    void invalidEnumParameterReturns400() throws Exception {
        mvc.perform(get("/api/items").param("type", "DVD"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }
}
