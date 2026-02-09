package com.codewitben.order_service.service;

import com.codewitben.order_service.dto.InventoryResponse;
import com.codewitben.order_service.dto.OrderLineItemsDto;
import com.codewitben.order_service.dto.OrderRequest;
import com.codewitben.order_service.event.OrderPlacedEvent;
import com.codewitben.order_service.model.Order;
import com.codewitben.order_service.model.OrderLineItems;
import com.codewitben.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final WebClient.Builder webclientBuilder;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    public String placeOrder(OrderRequest orderRequest){

    Order order = new Order();
    order.setOrderNumber(UUID.randomUUID().toString());

    List<OrderLineItems> orderLineItems= orderRequest.getOrderLineItemsDtoList()
            .stream()
            .map(this::mapToDto)
            .toList();
    order.setOrderLineItemsList(orderLineItems);

    List<String> skuCodes= order.getOrderLineItemsList().stream()
            .map(OrderLineItems::getSkuCode)
            .toList();

    //Call Inventory Service and place order if
        // the product is in the stock
    InventoryResponse[] inventoryResponsesArray = webclientBuilder.build().get()
            .uri("http://inventory-service/api/inventory",
                    uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                    .retrieve()
                            .bodyToMono(InventoryResponse[].class)
                                    .block();
    boolean allProductInStock =Arrays.stream(inventoryResponsesArray).allMatch(InventoryResponse::isInstock);

    if(allProductInStock){
        orderRepository.save(order);
        kafkaTemplate.send("notificationTopic", new OrderPlacedEvent(order.getOrderNumber()));
        return "Order placed Successfully!";
    }else {
        throw new IllegalArgumentException("Product is not in stock , please try again later");
    }
    }

    private OrderLineItems mapToDto(OrderLineItemsDto orderLineItemsDto) {
        OrderLineItems orderLineItems = new OrderLineItems();
        orderLineItems.setSkuCode(orderLineItemsDto.getSkuCode());
        orderLineItems.setQuantity(orderLineItemsDto.getQuantity());
        orderLineItems.setPrice(orderLineItemsDto.getPrice());
        return orderLineItems;
    }
}
