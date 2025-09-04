package ru.itmo.kintals.catsapp.mapping;

import ru.itmo.kintals.catsapp.dto.CatDTO;
import ru.itmo.kintals.catsapp.dto.CatResponseDTO;
import ru.itmo.kintals.catsapp.entity.Cat;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = {OwnerMapper.class})
public interface CatMapper {

    @Mapping(source = "owner.id", target = "ownerId", ignore = true)
    CatDTO toDto(Cat cat);

    @Mapping(source = "friends", target = "friendCount", qualifiedByName = "countFriends", ignore = true)
    @Mapping(source = "owner.id", target = "ownerId", ignore = true)
    CatResponseDTO toResponseDto(Cat cat);

    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "friends", ignore = true)
    Cat toEntity(CatDTO dto);

    @Named("countFriends")
    default int countFriends(List<Cat> friends) {
        return friends != null ? friends.size() : 0;
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "friends", ignore = true)
    void updateEntity(Cat source, @MappingTarget Cat target);

    List<CatDTO> toDtoList(List<Cat> cats);
    List<CatResponseDTO> toResponseDtoList(List<Cat> cats);
}
