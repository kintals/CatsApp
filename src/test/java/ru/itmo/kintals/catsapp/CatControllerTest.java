package ru.itmo.kintals.catsapp;

import ru.itmo.kintals.catsapp.config.JwtConfig;
import ru.itmo.kintals.catsapp.controller.CatController;
import ru.itmo.kintals.catsapp.dto.CatResponseDTO;
import ru.itmo.kintals.catsapp.entity.Cat;
import ru.itmo.kintals.catsapp.mapping.CatMapper;
import ru.itmo.kintals.catsapp.service.CatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("removal")
@WebMvcTest(CatController.class)
class CatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CatService catService;

    @MockBean
    private CatMapper catMapper;

    @MockBean
    private JwtConfig jwtConfig;

    @Test
    @WithMockUser(roles = "USER")
    void getCat_ExistingId_ReturnsCat() throws Exception {
        Cat cat = new Cat();
        CatResponseDTO dto = new CatResponseDTO();
        when(catService.getCatById(1L)).thenReturn(cat);
        when(catMapper.toResponseDto(cat)).thenReturn(dto);

        mockMvc.perform(get("/api/cats/1")
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCat_ValidInput_ReturnsCreated() throws Exception {
        Cat cat = new Cat();
        CatResponseDTO dto = new CatResponseDTO();
        when(catMapper.toEntity(any())).thenReturn(cat);
        when(catService.createCat(any())).thenReturn(cat);
        when(catMapper.toResponseDto(cat)).thenReturn(dto);

        mockMvc.perform(post("/api/cats")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Buddy\", \"ownerId\":1}"))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "USER")
    void searchCats_WithParams_ReturnsPage() throws Exception {
        Page<Cat> page = new PageImpl<>(List.of(new Cat()));
        when(catService.searchCats(any(), any(), any(), any())).thenReturn(page);
        when(catMapper.toResponseDto(any())).thenReturn(new CatResponseDTO());

        mockMvc.perform(get("/api/cats/search")
                        .with(csrf()))
                .andExpect(status().isOk());
    }
}