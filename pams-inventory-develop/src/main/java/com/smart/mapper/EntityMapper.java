package com.smart.mapper;

import org.mapstruct.Mapping;

import java.util.List;

public interface EntityMapper<D, E> {

    @Mapping(target = "deleted", defaultValue = "0")
    E toEntity(D dto);

    D toDto(E entity);

    List<E> toEntity(List<D> dtoList);

    List<D> toDto(List<E> entityList);
}