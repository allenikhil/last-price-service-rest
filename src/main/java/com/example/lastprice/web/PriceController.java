
package com.example.lastprice.web;

import com.example.lastprice.exception.NotFoundException;
import com.example.lastprice.model.PriceRecord;
import com.example.lastprice.service.PriceService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prices")
public class PriceController {

    private final PriceService priceService;

    public PriceController(PriceService priceService) {
        this.priceService = priceService;
    }

    @GetMapping(value = "/{instrumentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public PriceRecord getLast(@PathVariable String instrumentId) {
        return priceService.getLastPrice(instrumentId)
                .orElseThrow(() -> new NotFoundException("No price for id: " + instrumentId));
    }
}
