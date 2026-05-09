package org.example.elibrary.mapper;

import org.example.elibrary.entity.Loan;
import org.example.elibrary.model.LoanResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LoanMapper {

    @Mapping(target = "bookId", source = "book.id")
    @Mapping(target = "readerId", source = "reader.id")
    LoanResponse entityToResponse(Loan loan);
}
