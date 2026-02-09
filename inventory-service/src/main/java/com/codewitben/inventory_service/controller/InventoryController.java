package com.codewitben.inventory_service.controller;

import com.codewitben.inventory_service.dto.InventoryResponse;
import com.codewitben.inventory_service.repository.InventoryRepository;
import com.codewitben.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    //http://localhost:8082/api/inventory?skuCode=iphone-13&skuCode=iphone13-red

    private final InventoryService inventoryService;
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<InventoryResponse> isInStock(@RequestParam List<String> skuCode ) {

        return inventoryService.isInstock(skuCode);
    }
}
