package com.backend.hastane.controller;


import com.backend.hastane.dto.PatientFormRequest;
import com.backend.hastane.dto.PatientFormResponse;
import com.backend.hastane.service.PatientInformService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.net.URI; import java.util.List;


@CrossOrigin(origins="http://localhost:4200", allowCredentials = "true")
@RestController @RequestMapping("/api/patient-inform") @RequiredArgsConstructor
public class PatientInformController {
    private final PatientInformService svc;


    /* ── PATIENT me */
    @GetMapping("/me") @PreAuthorize("hasRole('PATIENT')") public PatientFormResponse me(){ return svc.getMe(); }
    @PostMapping("/me") @PreAuthorize("hasRole('PATIENT')") @ResponseStatus(HttpStatus.CREATED) public PatientFormResponse createMe(@RequestBody @Valid PatientFormRequest b){ return svc.createMe(b); }
    @PutMapping("/me") @PreAuthorize("hasRole('PATIENT')") public PatientFormResponse updateMe(@RequestBody @Valid PatientFormRequest b){ return svc.updateMe(b); }
    @DeleteMapping("/me") @PreAuthorize("hasRole('PATIENT')") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteMe(){ svc.deleteMe(); }


    /* ── Doktor/admin – id ile */
    @PostMapping @PreAuthorize("hasRole('PATIENT')") public ResponseEntity<PatientFormResponse> create(@RequestBody @Valid PatientFormRequest b){ PatientFormResponse r=svc.create(b); return ResponseEntity.created(URI.create("/api/patient-inform/"+r.id())).body(r);}
    @PutMapping("/{id}") @PreAuthorize("hasRole('PATIENT')") public ResponseEntity<PatientFormResponse> update(@PathVariable Long id,@RequestBody @Valid PatientFormRequest b){ return ResponseEntity.ok(svc.update(id,b)); }
    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('PATIENT','DOCTOR')") public ResponseEntity<PatientFormResponse> get(@PathVariable Long id){ return ResponseEntity.ok(svc.get(id)); }
    @GetMapping @PreAuthorize("hasRole('DOCTOR')") public ResponseEntity<List<PatientFormResponse>> list(){ return ResponseEntity.ok(svc.list()); }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('DOCTOR')") public ResponseEntity<Void> delete(@PathVariable Long id){ svc.delete(id); return ResponseEntity.noContent().build(); }
}