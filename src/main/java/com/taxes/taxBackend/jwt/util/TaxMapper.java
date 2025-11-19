package com.taxes.taxBackend.jwt.util;

import com.taxes.taxBackend.entities.TaxEntity;
import com.taxes.taxBackend.model.TaxModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TaxMapper {

    TaxMapper INSTANCE = Mappers.getMapper(TaxMapper.class);

    @Mapping(target = "user", ignore = true)
    TaxEntity toEntity(TaxModel model);

    @Mapping(source = "user.id", target = "userId")
    TaxModel toModel(TaxEntity entity);
}