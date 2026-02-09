package com.codewitben.inventory_service.service;

import com.codewitben.inventory_service.dto.InventoryResponse;
import com.codewitben.inventory_service.model.Inventory;
import com.codewitben.inventory_service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toList;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {
private final InventoryRepository inventoryRepository;

@Transactional(readOnly = true)
@SneakyThrows
    public List<InventoryResponse> isInstock(List<String> skuCode) {

      return   inventoryRepository.findBySkuCodeIn(skuCode).stream()
              .map(inventory ->
                  InventoryResponse.builder()
                          .skuCode(inventory.getSkuCode())
                          .instock(inventory.getQuantity()>0)
                          .build()
              ).toList();


    }
}
