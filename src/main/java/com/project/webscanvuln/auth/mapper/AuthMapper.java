package com.project.webscanvuln.auth.mapper;

import org.mapstruct.Builder;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

import com.project.webscanvuln.auth.dto.request.RegisterRequest;
import com.project.webscanvuln.user.entity.user;


@Mapper(builder = @Builder(disableBuilder = true), componentModel = "spring")
public interface AuthMapper {
    
    @Mapping(target = "passwordHash", source = "password")
    public user toUser(RegisterRequest registerRequest);

}
