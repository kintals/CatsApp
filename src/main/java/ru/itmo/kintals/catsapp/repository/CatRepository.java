package ru.itmo.kintals.catsapp.repository;

import ru.itmo.kintals.catsapp.entity.Color;
import ru.itmo.kintals.catsapp.entity.Cat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface CatRepository extends JpaRepository<Cat, Long> {
    Page<Cat> findAllByColor(Color color, Pageable pageable);

    @Query("select p.friends from Cat p where p.id = :catId")
    Page<Cat> findAllFriends(@Param("catId") Long catId, Pageable pageable);

    @Query("select p from Cat p where p.owner.id = :ownerId")
    Page<Cat> findByOwnerId(@Param("ownerId") Long ownerId, Pageable pageable);

    Page<Cat> findByBreedContainingAndBirthDateBetween(
            String breed,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );
}
