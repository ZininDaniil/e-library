package org.example.elibrary.mapper;

import org.example.elibrary.entity.Book;
import org.example.elibrary.model.BookCreateRequest;
import org.example.elibrary.model.BookResponse;
import org.example.elibrary.model.BookUpdateRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface BookMapper {

    BookResponse entityToResponse(Book book);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "availableCopies", source = "bookCreateRequest.totalCopies")
    Book createRequestToEntity(BookCreateRequest bookCreateRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "availableCopies", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(BookUpdateRequest bookUpdateRequest, @MappingTarget Book book);
}
