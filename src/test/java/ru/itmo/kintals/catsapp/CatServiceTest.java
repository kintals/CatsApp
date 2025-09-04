package ru.itmo.kintals.catsapp;

import ru.itmo.kintals.catsapp.entity.Cat;
import ru.itmo.kintals.catsapp.exception.CatNotFoundException;
import ru.itmo.kintals.catsapp.repository.CatRepository;
import ru.itmo.kintals.catsapp.service.CatService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatServiceTest {

    @Mock
    private CatRepository catRepository;

    @InjectMocks
    private CatService catService;

    @Test
    void getCatById_ExistingId_ReturnsCat() {
        Cat cat = new Cat();
        when(catRepository.findById(1L)).thenReturn(Optional.of(cat));

        Cat result = catService.getCatById(1L);
        assertNotNull(result);
    }

    @Test
    void getCatById_NonExistingId_ThrowsException() {
        when(catRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(CatNotFoundException.class, () -> catService.getCatById(999L));
    }

    @Test
    void createCat_ValidEntity_ReturnsSavedCat() {
        Cat cat = new Cat();
        when(catRepository.save(cat)).thenReturn(cat);

        Cat result = catService.createCat(cat);
        assertNotNull(result);
    }

    @Test
    void addFriend_ValidIds_UpdatesFriends() {
        Cat cat = new Cat();
        Cat friend = new Cat();
        when(catRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(catRepository.findById(2L)).thenReturn(Optional.of(friend));

        catService.addFriend(1L, 2L);

        assertTrue(cat.getFriends().contains(friend));
        verify(catRepository).saveAll(List.of(cat, friend));
    }
}