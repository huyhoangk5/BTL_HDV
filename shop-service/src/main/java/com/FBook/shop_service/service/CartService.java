package com.FBook.shop_service.service;

import com.FBook.shop_service.client.CatalogClient;
import com.FBook.shop_service.dto.BookDTO;
import com.FBook.shop_service.dto.OrderDTO;
import com.FBook.shop_service.dto.OrderItemDTO;
import com.FBook.shop_service.entity.Order;
import com.FBook.shop_service.entity.OrderItem;
import com.FBook.shop_service.entity.OrderStatus;
import com.FBook.shop_service.repository.OrderItemRepository;
import com.FBook.shop_service.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CatalogClient catalogClient;

    public CartService(OrderRepository orderRepository, OrderItemRepository orderItemRepository, CatalogClient catalogClient) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.catalogClient = catalogClient;
    }

    // Lấy giỏ hàng hiện tại của user
    public Order getCart(Long userId) {
        List<Order> carts = orderRepository.findByUserIdAndStatus(userId, OrderStatus.CART);
        return carts.isEmpty() ? null : carts.get(0);
    }

    // Thêm sách vào giỏ hàng
    public Order addToCart(Long userId, Long bookId, Integer quantity) {
        // Lấy thông tin sách từ Catalog
        BookDTO book = catalogClient.getBookById(bookId);

        // Kiểm tra tồn kho
        if (book.getStock() < quantity) {
            throw new IllegalArgumentException("Sách không đủ tồn kho");
        }

        // Nếu đủ tồn kho thì tạo OrderItem
        OrderItem item = new OrderItem();
        item.setBookId(bookId);
        item.setQuantity(quantity);
        item.setPrice(book.getPrice());

        // Lưu vào giỏ hàng (status = CART)
        Order cart = findOrCreateCart(userId);
        cart.addItem(item);
        return orderRepository.save(cart);
    }

    @Transactional
    public Order checkout(Long userId) {
        Order order = orderRepository.findByUserIdAndStatus(userId, OrderStatus.CART)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        // Kiểm tra tồn kho trước
        for (OrderItem item : order.getItems()) {
            BookDTO book = catalogClient.getBookById(item.getBookId());
            if (book.getStock() < item.getQuantity()) {
                throw new IllegalArgumentException("Không đủ tồn kho cho sách: " + book.getTitle());
            }
        }

        // Nếu tất cả đều đủ tồn kho thì giảm
        for (OrderItem item : order.getItems()) {
            catalogClient.decreaseStock(item.getBookId(), item.getQuantity());
        }

        // Cập nhật trạng thái và tổng tiền
        order.setStatus(OrderStatus.PAID);
        order.setTotalAmount(order.getItems().stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        return orderRepository.save(order);
    }

    private Order findOrCreateCart(Long userId) {
        return orderRepository.findByUserIdAndStatus(userId, OrderStatus.CART)
                .stream().findFirst()
                .orElseGet(() -> {
                    Order newOrder = new Order();
                    newOrder.setUserId(userId);
                    newOrder.setStatus(OrderStatus.CART);
                    newOrder.setTotalAmount(BigDecimal.ZERO);
                    return orderRepository.save(newOrder);
                });
    }

    // Cập nhật số lượng
    public void updateItemQuantity(Long orderId, Long orderItemId, int quantity) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order không tồn tại"));

        OrderItem item = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new RuntimeException("OrderItem không tồn tại"));

        if (!item.getOrder().getOrderId().equals(order.getOrderId())) {
            throw new RuntimeException("Item không thuộc về Order này");
        }

        // Kiểm tra tồn kho
        BookDTO book = catalogClient.getBookById(item.getBookId());
        if (book.getStock() < quantity) {
            throw new IllegalArgumentException("Không đủ tồn kho cho sách: " + book.getTitle());
        }

        item.setQuantity(quantity);
        orderItemRepository.save(item);

        // Cập nhật lại tổng tiền
        BigDecimal newTotal = order.getItems().stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(newTotal);

        orderRepository.save(order);
    }

    // Xóa item trong giỏ hàng
    public void deleteItem(Long orderId, Long orderItemId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order không tồn tại"));

        OrderItem item = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new RuntimeException("OrderItem không tồn tại"));

        if (!item.getOrder().getOrderId().equals(order.getOrderId())) {
            throw new RuntimeException("Item không thuộc về Order này");
        }

        order.getItems().remove(item);
        orderItemRepository.delete(item);

        // Cập nhật lại tổng tiền
        BigDecimal newTotal = order.getItems().stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(newTotal);

        orderRepository.save(order);
    }

    // Lấy tất cả giỏ hàng (status = CART) của user, kèm thông tin sách
    public List<OrderDTO> getOrdersByUser(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);

        return orders.stream().map(order -> {
            List<OrderItemDTO> itemDTOs = order.getItems().stream().map(item -> {
                BookDTO book = catalogClient.getBookById(item.getBookId());

                OrderItemDTO dto = new OrderItemDTO();
                dto.setOrderItemId(item.getOrderItemId());
                dto.setBookId(item.getBookId());
                dto.setQuantity(item.getQuantity());
                dto.setPrice(item.getPrice());
                dto.setTitle(book.getTitle());
                dto.setImageUrl(book.getCoverImageUrl());
                return dto;
            }).collect(Collectors.toList());

            return new OrderDTO(order.getOrderId(), order.getStatus().toString(), order.getTotalAmount(), itemDTOs);
        }).collect(Collectors.toList());
    }

    public OrderDTO getOrderWithBookInfo(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order không tồn tại"));

        List<OrderItemDTO> itemDTOs = order.getItems().stream().map(item -> {
            BookDTO book = catalogClient.getBookById(item.getBookId());
            OrderItemDTO dto = new OrderItemDTO();
            dto.setOrderItemId(item.getOrderItemId());
            dto.setBookId(item.getBookId());
            dto.setQuantity(item.getQuantity());
            dto.setPrice(item.getPrice());
            dto.setTitle(book.getTitle());
            dto.setImageUrl(book.getCoverImageUrl());
            return dto;
        }).collect(Collectors.toList());

        return new OrderDTO(order.getOrderId(), order.getStatus().toString(), order.getTotalAmount(), itemDTOs);
    }
}
