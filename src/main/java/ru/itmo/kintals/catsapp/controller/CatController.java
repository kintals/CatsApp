package ru.itmo.kintals.catsapp.controller;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import ru.itmo.kintals.catsapp.dto.CatDTO;
import ru.itmo.kintals.catsapp.dto.CatResponseDTO;
import ru.itmo.kintals.catsapp.entity.Color;
import ru.itmo.kintals.catsapp.entity.Cat;
import ru.itmo.kintals.catsapp.mapping.CatMapper;
import ru.itmo.kintals.catsapp.service.CatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/cats")
@RequiredArgsConstructor
@Tag(name = "Cats", description = "API для работы с питомцами")
public class CatController {
    private final CatService catService;
    private final CatMapper catMapper;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    @Operation(summary = "Получить питомца по ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Питомец найден"),
                    @ApiResponse(responseCode = "404", description = "Питомец не найден")
            })
    public CatResponseDTO getCat(@PathVariable Long id) {
        return catMapper.toResponseDto(catService.getCatById(id));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    @Operation(summary = "Получить питомцев с фильтрацией и пагинацией",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Питомцы найдены"),
                    @ApiResponse(responseCode = "404", description = "Питомцы не найдены")
            })
    public Page<CatResponseDTO> getCats(
            @RequestParam(required = false)
            @Parameter(description = "Цвет питомца") Color color,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name,asc") String sort
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        return catService.getCatsByColor(color, pageable)
                .map(catMapper::toResponseDto);
    }

    @PreAuthorize("hasRole('ADMIN') or #dto.ownerId == authentication.principal.id")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать нового питомца",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Питомец создан"),
                    @ApiResponse(responseCode = "400", description = "Питомец не создан")
            })
    public CatResponseDTO createCat(@Valid @RequestBody CatDTO dto) {
        Cat cat = catMapper.toEntity(dto);
        Cat savedCat = catService.createCat(cat);
        return catMapper.toResponseDto(savedCat);
    }

    @PreAuthorize("hasRole('ADMIN') or @catService.isOwner(#id, authentication.principal.owner.id)")
    @PutMapping("/{id}")
    @Operation(summary = "Обновить данные питомца",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Данные питомца обновлены"),
                    @ApiResponse(responseCode = "400", description = "Данные питомца не обновлены")
            })
    public CatResponseDTO updateCat(
            @PathVariable Long id,
            @Valid @RequestBody CatDTO catDTO
    ) {
        return catMapper.toResponseDto(catService.updateCat(id, catMapper.toEntity(catDTO)));
    }

    @PreAuthorize("hasRole('ADMIN') or @catService.isOwner(#id, authentication.principal.owner.id)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить питомца по ID",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Питомца удалён"),
                    @ApiResponse(responseCode = "400", description = "Питомца не удалён")
            })
    public void deleteCat(@PathVariable Long id) {
        catService.deleteCat(id);
    }

    @PreAuthorize("@catService.isOwner(#catId, authentication.principal.owner.id)")
    @PostMapping("/{catId}/friends/{friendId}")
    @Operation(summary = "Добавить друга питомцу",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Друг питомца добавлен"),
                    @ApiResponse(responseCode = "400", description = "Друг питомца не добавлен")
            })
    public CatResponseDTO addFriend(
            @PathVariable Long catId,
            @PathVariable Long friendId
    ) {
        return catMapper.toResponseDto(catService.addFriend(catId, friendId));
    }

    @PreAuthorize("@catService.isOwner(#catId, authentication.principal.owner.id)")
    @DeleteMapping("/{catId}/friends/{friendId}")
    @Operation(summary = "Удалить друга у питомца",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Друг питомца удалён"),
                    @ApiResponse(responseCode = "400", description = "Друг питомца не удалён")
            })
    public CatResponseDTO removeFriend(
            @PathVariable Long catId,
            @PathVariable Long friendId
    ) {
        return catMapper.toResponseDto(catService.removeFriend(catId, friendId));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{catId}/friends")
    @Operation(summary = "Получить друзей питомца",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Друзья питомца получены"),
                    @ApiResponse(responseCode = "404", description = "Друзья питомца не получены")
            })
    public Page<CatResponseDTO> getFriends(
            @PathVariable Long catId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name,asc") String sort
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        return catService.getFriends(catId, pageable)
                .map(catMapper::toResponseDto);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/search")
    @Operation(summary = "Расширенный поиск питомцев",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Питомец найден"),
                    @ApiResponse(responseCode = "404", description = "Питомец не найден")
            })
    public Page<CatResponseDTO> searchCats(
            @RequestParam(required = false) String breed,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthdayStartDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthdayEndDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name,asc") String sort
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        return catService.searchCats(breed, birthdayStartDate, birthdayEndDate, pageable)
                .map(catMapper::toResponseDto);
    }
}