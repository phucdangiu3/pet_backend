package com.example.backend_project.mapper;

import com.example.backend_project.dto.response.UserDto;
import com.example.backend_project.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {


    default UserDto.View toView(User u) {
        if (u == null) return null;
        UserDto.View v = new UserDto.View();
        v.setId(u.getId());
        v.setName(u.getName());
        v.setEmail(u.getEmail());
        v.setIsAdmin(u.getIsAdmin());
        v.setPhone(u.getPhone());
        v.setAddress(u.getAddress());
        v.setAvatar(u.getAvatar());
        v.setCity(u.getCity());
        return v;
    }

    User fromSignUp(UserDto.SignUp dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUserFromDto(UserDto.Update dto, @MappingTarget User entity);
}
