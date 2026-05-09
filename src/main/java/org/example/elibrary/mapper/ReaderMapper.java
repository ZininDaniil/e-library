package org.example.elibrary.mapper;

import org.example.elibrary.entity.Reader;
import org.example.elibrary.model.ReaderCreateRequest;
import org.example.elibrary.model.ReaderResponse;
import org.example.elibrary.model.ReaderUpdateRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ReaderMapper {

    ReaderResponse entityToResponse(Reader reader);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "registrationDate", expression = "java(java.time.LocalDate.now())")
    Reader createRequestToEntity(ReaderCreateRequest readerCreateRequest);

    @Mapping(target = "id", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(ReaderUpdateRequest readerUpdateRequest, @MappingTarget Reader reader);
}
