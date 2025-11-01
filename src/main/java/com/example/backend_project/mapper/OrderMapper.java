package com.example.backend_project.mapper;

import com.example.backend_project.dto.response.OrderDto;
import com.example.backend_project.entity.Order;
import org.mapstruct.*;


@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {

    // DTO -> Entity (nếu bạn muốn dùng sau này)
    Order toEntity(OrderDto.Create dto);

    // Update từ DTO.Update vào entity (chỉ cập nhật các field != null)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateFromDto(OrderDto.Update dto, @MappingTarget Order entity);
}
