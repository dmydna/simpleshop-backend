package com.techlab.store.mapper;

import java.util.List;

import org.mapstruct.AfterMapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

import com.techlab.store.dto.CreateOrderDTO;
import com.techlab.store.dto.OrderItemDto;
import com.techlab.store.entity.Listing;
import com.techlab.store.entity.Order;
import com.techlab.store.entity.OrderItem;
import com.techlab.store.enums.OrderStatus;
import com.techlab.store.service.HashidService;
import com.techlab.store.service.ListingService;
import com.techlab.store.utils.EnumUtils;
import com.techlab.store.utils.HashUtil;
import com.techlab.store.utils.OrderItemHelper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderMappingHelper {

	private final ListingService listingService;
    private final HashidService hashidService;

    @AfterMapping
    public void orderAfterMapping(CreateOrderDTO dto, @MappingTarget Order order) {
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(java.time.LocalDateTime.now());
        order.setOperationNumber(HashUtil.generateOperationNumber());
        for(OrderItem item : order.getItems()){
        	item.setOrder(order);
        }
    }

    @AfterMapping
    public void orderItemAfterMapping(OrderItemDto dto, @MappingTarget OrderItem orderItem) {
        Listing listing = listingService.getById(hashidService.decode(dto.listingId()));
        orderItem.setListing(listing);
        orderItem.setThumbnail(listing.getThumbnail());
    }



    @Named("statusToString")
    public String statusToString(OrderStatus status){
        return EnumUtils.orderStatusToString(status);
    }


    @Named("getFailedItems")
    public List<OrderItem> getFaileOrderItems(List<OrderItem> items){
        return OrderItemHelper.getFailedItems(items);
    }

    @Named("getValidItems")
    public List<OrderItem> getValidItems(List<OrderItem> items){
        return OrderItemHelper.getValidItems(items);
    }

    @Named("calculateTotalQuantity")
    public Integer calculateTotalQuantity(List<OrderItem> items) {
        List<OrderItem> validItems = OrderItemHelper.getFailedItems(items);
        //return items == null ? 0 : items.stream().mapToInt(OrderItem::getQuantity).sum();
        return validItems == null ? 0 : validItems.stream().mapToInt(OrderItem::getQuantity).sum();
    }
}