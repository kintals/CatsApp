package ru.itmo.kintals.catsapp.service;

import ru.itmo.kintals.catsapp.entity.Color;
import ru.itmo.kintals.catsapp.entity.Cat;
import ru.itmo.kintals.catsapp.exception.CatNotFoundException;
import ru.itmo.kintals.catsapp.mapping.CatMapper;
import ru.itmo.kintals.catsapp.repository.CatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CatService {
    private final CatRepository catRepository;
    private final CatMapper catMapper;
    private final OwnerService ownerService;

    @Transactional(readOnly = true)
    public Cat getCatById(Long id) {
        return catRepository.findById(id)
                .orElseThrow(() -> new CatNotFoundException("Cat not found"));
    }

    @Transactional(readOnly = true)
    public Page<Cat> getCatsByColor(Color color, Pageable pageable) {
        return catRepository.findAllByColor(color, pageable);
    }

    @Transactional
    public Cat createCat(Cat cat) {
        return catRepository.save(cat);
    }

    @Transactional
    public Cat updateCat(Long id, Cat cat) {
        Cat existingCat = catRepository.findById(id)
                .orElseThrow(() -> new CatNotFoundException("Cat not found"));
        catMapper.updateEntity(cat, existingCat);
        return catRepository.save(existingCat);
    }

    @Transactional
    public void deleteCat(Long id) {
        catRepository.deleteById(id);
    }

    @Transactional
    public Cat addFriend(Long catId, Long friendId) {
        Cat cat = catRepository.findById(catId)
                .orElseThrow(() -> new CatNotFoundException("Cat not found"));
        Cat friend = catRepository.findById(friendId)
                .orElseThrow(() -> new CatNotFoundException("Friend not found"));
        cat.addFriend(friend);
        friend.addFriend(cat);
        catRepository.saveAll(List.of(cat, friend));
        return catRepository.save(cat);
    }

    @Transactional
    public Cat removeFriend(Long catId, Long friendId) {
        Cat cat = catRepository.findById(catId)
                .orElseThrow(() -> new CatNotFoundException("Cat not found"));
        Cat friend = catRepository.findById(friendId)
                .orElseThrow(() -> new CatNotFoundException("Friend not found"));

        cat.getFriends().remove(friend);
        friend.getFriends().remove(cat);
        catRepository.saveAll(List.of(cat, friend));
        return catRepository.save(cat);
    }

    @Transactional(readOnly = true)
    public Page<Cat> getFriends(Long catId, Pageable pageable) {
        Cat cat = catRepository.findById(catId)
                .orElseThrow(() -> new CatNotFoundException("Cat not found"));
        return catRepository.findAllFriends(cat.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Cat> searchCats(
            String breed,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    ) {
        return catRepository.findByBreedContainingAndBirthDateBetween(breed, startDate, endDate, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Cat> getCatsByOwnerId(Long ownerId, Pageable pageable) {
        return catRepository.findByOwnerId(ownerId, pageable);
    }

    public boolean isOwner(Long catId, Long ownerId) {
        Cat cat = catRepository.findById(catId)
                .orElseThrow(() -> new CatNotFoundException("Cat not found"));
        return cat.getOwner().getId().equals(ownerId);
    }
}