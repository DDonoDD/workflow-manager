package it.workflowmanager.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.workflowmanager.integration.metals.MetalPriceResponse;
import it.workflowmanager.service.MetalPriceService;

@RestController
@RequestMapping("/api/market/metals")
public class MetalPriceController {

    private final MetalPriceService metalPriceService;

    public MetalPriceController(MetalPriceService metalPriceService) {
        this.metalPriceService = metalPriceService;
    }

    @GetMapping("/{symbol}")
    public MetalPriceResponse getMetalPrice(
            @PathVariable String symbol) {

        return metalPriceService.getMetalPrice(symbol);
    }
}