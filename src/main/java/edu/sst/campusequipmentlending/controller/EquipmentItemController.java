package edu.sst.campusequipmentlending.controller;
import edu.sst.campusequipmentlending.dto.*;import edu.sst.campusequipmentlending.service.EquipmentItemService;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.http.*;import org.springframework.validation.annotation.Validated;import org.springframework.web.bind.annotation.*;
@RestController @Validated @RequestMapping("/api/listings") public class EquipmentItemController {
 private final EquipmentItemService service;public EquipmentItemController(EquipmentItemService s){service=s;}
 @PostMapping public ResponseEntity<EquipmentItemResponse> create(@Valid @RequestBody EquipmentItemCreateRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @GetMapping public EquipmentItemPageResponse findAll(@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="10") @Min(1) @Max(100) int size){return service.findAll(page,size);}
 @GetMapping("/{id}") public EquipmentItemResponse findById(@PathVariable @Positive Long id){return service.findById(id);}
 @PutMapping("/{id}") public EquipmentItemResponse replace(@PathVariable @Positive Long id,@Valid @RequestBody EquipmentItemReplaceRequest r){return service.replace(id,r);}
 @PatchMapping("/{id}") public EquipmentItemResponse patch(@PathVariable @Positive Long id,@Valid @RequestBody EquipmentItemPatchRequest r){return service.patch(id,r);}
 @GetMapping("/search") public EquipmentItemPageResponse searchByTag(@RequestParam @NotBlank @Size(min=1,max=40) String tag,@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="10") @Min(1) @Max(100) int size){return service.searchByTag(tag,page,size);}
 @GetMapping("/by-owner/{ownerId}") public EquipmentItemPageResponse findByOwnerId(@PathVariable @Positive Long ownerId,@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="10") @Min(1) @Max(100) int size){return service.findByOwnerId(ownerId,page,size);}
}
