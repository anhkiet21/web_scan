package com.project.webscanvuln.user.mapper;

import org.mapstruct.Builder;
import org.mapstruct.BeanMapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.project.webscanvuln.user.dto.request.*;
import com.project.webscanvuln.user.dto.response.*;
import com.project.webscanvuln.user.entity.user;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface userMapper {

    user toEntity(userUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(userUpdateRequest request, @MappingTarget user entity);

    userResponse toResponse(user entity);
}
