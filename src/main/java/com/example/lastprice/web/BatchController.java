
package com.example.lastprice.web;

import com.example.lastprice.dto.StartBatchResponse;
import com.example.lastprice.dto.UploadChunkRequest;
import com.example.lastprice.exception.BadRequestException;
import com.example.lastprice.service.PriceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/batches")
public class BatchController {

    private final PriceService priceService;

    public BatchController(PriceService priceService) {
        this.priceService = priceService;
    }

    @PostMapping("/start")
    public ResponseEntity<StartBatchResponse> startBatch() {
        String batchId = priceService.startBatch();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new StartBatchResponse(batchId, "IN_PROGRESS"));
    }


 // src/main/java/com/example/lastprice/web/BatchController.java

 @PostMapping("/{batchId}/chunks")
 @ResponseStatus(HttpStatus.ACCEPTED)
 public void uploadChunk(@PathVariable("batchId") String batchId,   // <-- add ("batchId")
                         @Valid @RequestBody UploadChunkRequest request) {
     if (request.getRecords() == null || request.getRecords().isEmpty()) {
         throw new BadRequestException("records must not be empty");
     }
     priceService.uploadBatchChunk(batchId, request.getRecords());
 }

 @PostMapping("/{batchId}/complete")
 @ResponseStatus(HttpStatus.NO_CONTENT)
 public void complete(@PathVariable("batchId") String batchId) {     // <-- add ("batchId")
     priceService.completeBatch(batchId);
 }

 @PostMapping("/{batchId}/cancel")
 @ResponseStatus(HttpStatus.NO_CONTENT)
 public void cancel(@PathVariable("batchId") String batchId) {       // <-- add ("batchId")
     priceService.cancelBatch(batchId);
 }

}
