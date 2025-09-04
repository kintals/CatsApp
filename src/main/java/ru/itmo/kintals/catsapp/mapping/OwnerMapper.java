package ru.itmo.kintals.catsapp.mapping;

import ru.itmo.kintals.catsapp.dto.OwnerDTO;
import ru.itmo.kintals.catsapp.entity.Owner;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OwnerMapper {
    @Mapping(target = "cats", ignore = true)
    OwnerDTO toDto(Owner owner);

    @Mapping(target = "cats", ignore = true)
    Owner toEntity(OwnerDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cats", ignore = true)
    void updateEntity(Owner source, @MappingTarget Owner target);
}