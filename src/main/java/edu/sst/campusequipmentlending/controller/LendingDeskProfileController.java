package edu.sst.campusequipmentlending.controller;
import edu.sst.campusequipmentlending.dto.*;import edu.sst.campusequipmentlending.service.LendingDeskProfileService;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.http.*;import org.springframework.validation.annotation.Validated;import org.springframework.web.bind.annotation.*;
@RestController @Validated @RequestMapping("/api/profiles") public class LendingDeskProfileController {
 private final LendingDeskProfileService service; public LendingDeskProfileController(LendingDeskProfileService s){service=s;}
 @PostMapping public ResponseEntity<LendingDeskProfileResponse> create(@Valid @RequestBody LendingDeskProfileCreateRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @GetMapping public LendingDeskProfilePageResponse findAll(@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="10") @Min(1) @Max(100) int size){return service.findAll(page,size);}
 @GetMapping("/{id}") public LendingDeskProfileResponse findById(@PathVariable @Positive Long id){return service.findById(id);}
 @PutMapping("/{id}") public LendingDeskProfileResponse replace(@PathVariable @Positive Long id,@Valid @RequestBody LendingDeskProfileReplaceRequest r){return service.replace(id,r);}
 @PatchMapping("/{id}") public LendingDeskProfileResponse patch(@PathVariable @Positive Long id,@Valid @RequestBody LendingDeskProfilePatchRequest r){return service.patch(id,r);}
 @GetMapping("/search") public LendingDeskProfilePageResponse searchByTag(@RequestParam @NotBlank @Size(min=1,max=40) String tag,@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="10") @Min(1) @Max(100) int size){return service.searchByTag(tag,page,size);}
}
