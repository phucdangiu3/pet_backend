// src/main/java/com/example/backend_project/service/OrderService.java
package com.example.backend_project.service;

import com.example.backend_project.dto.response.OrderDto;
import com.example.backend_project.entity.Order;
import com.example.backend_project.entity.OrderItem;
import com.example.backend_project.mapper.OrderMapper;
import com.example.backend_project.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repo;
    private final OrderMapper mapper;


    @Transactional
    public Map<String, Object> create(OrderDto.Create req, Long userId) {
        // Kiểm tra input cơ bản
        if (req.getPaymentMethod() == null ||
                req.getItemsPrice() == null ||
                req.getShippingPrice() == null ||
                req.getTotalPrice() == null ||
                req.getShippingAddress() == null ||
                req.getShippingAddress().getFullName() == null ||
                req.getShippingAddress().getAddress() == null ||
                req.getShippingAddress().getCity() == null ||
                req.getShippingAddress().getPhone() == null ||
                req.getOrderItems() == null ||
                req.getOrderItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thiếu dữ liệu bắt buộc");
        }


        Order order = new Order();
        order.setUserId(userId); // ✅ backend gắn userId
        order.setPaymentMethod(req.getPaymentMethod());
        order.setItemsPrice(req.getItemsPrice());
        order.setShippingPrice(req.getShippingPrice());
        order.setTotalPrice(req.getTotalPrice());
        order.setDiscountCode(req.getDiscountCode());
        order.setIsPaid(false);
        order.setIsDelivered(false);
        order.setFullName(req.getShippingAddress().getFullName());
        order.setAddress(req.getShippingAddress().getAddress());
        order.setCity(req.getShippingAddress().getCity());
        order.setPhone(req.getShippingAddress().getPhone());


        List<OrderItem> itemEntities = req.getOrderItems().stream().map(dto -> {
            OrderItem oi = new OrderItem();
            oi.setName(dto.getName());
            oi.setAmount(dto.getAmount());
            oi.setImage(dto.getImage());
            oi.setPrice(dto.getPrice());
            oi.setDiscount(dto.getDiscount());
            oi.setProductId(dto.getProductId());
            oi.setOrder(order);
            return oi;
        }).toList();
        order.setOrderItems(itemEntities);


        Order saved = repo.save(order);


        OrderDto.View view = toViewManual(saved);

        return Map.of(
                "status", "OK",
                "message", "Đặt hàng thành công",
                "orderId", saved.getId(),
                "data", view
        );
    }


    private OrderDto.View toViewManual(Order saved) {
        OrderDto.View view = new OrderDto.View();
        view.setId(saved.getId());
        view.setUserId(saved.getUserId());
        view.setPaymentMethod(saved.getPaymentMethod());
        view.setItemsPrice(saved.getItemsPrice());
        view.setShippingPrice(saved.getShippingPrice());
        view.setTotalPrice(saved.getTotalPrice());
        view.setDiscountCode(saved.getDiscountCode());
        view.setIsPaid(saved.getIsPaid());
        view.setIsDelivered(saved.getIsDelivered());

        // shippingAddress
        OrderDto.ShippingAddressDto addrDto = new OrderDto.ShippingAddressDto();
        addrDto.setFullName(saved.getFullName());
        addrDto.setAddress(saved.getAddress());
        addrDto.setCity(saved.getCity());
        addrDto.setPhone(saved.getPhone());
        view.setShippingAddress(addrDto);


        List<OrderDto.OrderItemDto> itemViews = saved.getOrderItems().stream().map(oi -> {
            OrderDto.OrderItemDto itemDto = new OrderDto.OrderItemDto();
            itemDto.setName(oi.getName());
            itemDto.setAmount(oi.getAmount());
            itemDto.setImage(oi.getImage());
            itemDto.setPrice(oi.getPrice());
            itemDto.setDiscount(oi.getDiscount());
            itemDto.setProductId(oi.getProductId());
            return itemDto;
        }).toList();
        view.setOrderItems(itemViews);

        return view;
    }


    @Transactional(readOnly = true)
    public OrderDto.View getById(Long id) {
        Order order = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
        return toViewManual(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDto.View> getByUser(Long userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toViewManual)
                .toList();
    }
    @Transactional(readOnly = true)
    public Map<String, Object> getAllOrderDetails(Long userId) {

        List<Order> orders = repo.findByUserId(
                userId,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "updatedAt"))
        );

        if (orders.isEmpty()) {
            return Map.of(
                    "status", "OK",
                    "message", "No orders found for this user",
                    "data", List.of() // thêm data rỗng cho FE đỡ undefined
            );
        }

        List<OrderDto.View> views = orders.stream()
                .map(this::toViewManual)
                .toList();

        return Map.of(
                "status", "OK",
                "message", "Success",
                "data", views
        );
    }

    @Transactional(readOnly = true)
    public List<OrderDto.View> getAll() {
        return repo.findAll()
                .stream()
                .map(this::toViewManual)
                .toList();
    }


    @Transactional
    public Map<String, Object> update(Long id, OrderDto.Update req) {
        Order order = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
        mapper.updateFromDto(req, order);
        repo.save(order);

        return Map.of(
                "status", "OK",
                "message", "Cập nhật đơn hàng thành công",
                "data", toViewManual(order)
        );
    }

    @Transactional
    public Map<String, Object> cancel(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Đơn hàng không tồn tại");
        }
        repo.deleteById(id);

        return Map.of(
                "status", "OK",
                "message", "Đơn hàng đã bị hủy"
        );
    }
}

