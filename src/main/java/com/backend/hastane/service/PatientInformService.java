package com.backend.hastane.service;


import com.backend.hastane.dto.PatientFormRequest;
import com.backend.hastane.dto.PatientFormResponse;
import com.backend.hastane.model.PatientInform;
import com.backend.hastane.model.User;
import com.backend.hastane.repository.PatientInformRepository;
import com.backend.hastane.repository.UserRepository;
import com.backend.hastane.security.SessionUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.List;


@Service @RequiredArgsConstructor @Transactional
public class PatientInformService {
    private final PatientInformRepository repo;
    private final UserRepository userRepo;


    /* ───────────────────── PATIENT (me) ───────────────────── */
    public PatientFormResponse getMe() { return repo.findByUserId(currentUserId()).map(this::toRes).orElseThrow(this::notFound); }
    public void deleteMe() { repo.deleteByUserId(currentUserId()); }


    public PatientFormResponse createMe(PatientFormRequest r){ validateReq(r);
        Long uid=currentUserId(); if(repo.existsByUserId(uid)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Zaten kayıt var");
        return toRes(repo.save(mapFromReq(r,userRepo.getReferenceById(uid)))); }


    public PatientFormResponse updateMe(PatientFormRequest r){ validateReq(r);
        PatientInform pi=repo.findByUserId(currentUserId()).orElseThrow(this::notFound);
        patchEntity(pi,r); return toRes(repo.save(pi)); }


    /* ───────────────────── EXTRA end‑points (doktor) ───────────────────── */
    public PatientFormResponse create(PatientFormRequest r){ validateReq(r); User u=getCurrentUser();
        if(repo.existsByEmail(u.getEmail())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Bu kullanıcıda kayıt var");
        return toRes(repo.save(mapFromReq(r,u))); }


    public PatientFormResponse update(Long id,PatientFormRequest r){ validateReq(r);
        PatientInform pi=repo.findById(id).orElseThrow(this::notFound);
        if(!pi.getUser().getId().equals(currentUserId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Bu kaydı güncelleyemezsiniz");
        patchEntity(pi,r); return toRes(repo.save(pi)); }


    @Transactional(readOnly=true) public List<PatientFormResponse> list(){ return repo.findAll().stream().map(this::toRes).toList(); }
    @Transactional(readOnly=true) public PatientFormResponse get(Long id){ return repo.findById(id).map(this::toRes).orElseThrow(this::notFound); }
    public void delete(Long id){ if(!repo.existsById(id)) throw notFound(); repo.deleteById(id); }


    /* ───────────────────── Helper Methods ───────────────────── */
    private PatientInform mapFromReq(PatientFormRequest r,User u){ PatientInform e=new PatientInform(); e.setUser(u);
        e.setIdentity(r.identity().trim()); e.setName(defaultString(u.getFirstName(),"Ad yok"));
        e.setSurname(defaultString(u.getLastName(),"Soyad yok")); e.setEmail(u.getEmail()); patchEntity(e,r); return e; }


    private void patchEntity(PatientInform p,PatientFormRequest r){
        p.setPhone(defaultString(r.phone(),"Belirtilmedi")); p.setAddress(defaultString(r.address(),"Belirtilmedi"));
        p.setAlergy(defaultString(r.alergy(),"Belirtilmedi")); p.setDiases(defaultString(r.diases(),"Belirtilmedi"));
        p.setMedicine(defaultString(r.medicine(),"Belirtilmedi"));
        p.setMedicineDate(parseDate(r.medicineDate(),"İlaç tarihi")); p.setMedicineTime(parseTime(r.medicineTime(),"İlaç saati"));
        p.setBirthDate(parseDate(r.birthDate(),"Doğum tarihi")); }


    private PatientFormResponse toRes(PatientInform p){ return new PatientFormResponse(
            p.getId(), p.getIdentity(), p.getName(), p.getSurname(), p.getEmail(), p.getPhone(), p.getAddress(),
            p.getAlergy(), p.getDiases(), p.getMedicine(), toStr(p.getMedicineDate()), toStr(p.getMedicineTime()), toStr(p.getBirthDate())); }


    private void validateReq(PatientFormRequest r){ if(!StringUtils.hasText(r.identity())||!StringUtils.hasText(r.birthDate()))
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"TC Kimlik No ve doğum tarihi zorunlu"); }


    private User getCurrentUser(){ return userRepo.findById(currentUserId()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Kullanıcı bulunamadı")); }
    private Long currentUserId(){ Object p=SecurityContextHolder.getContext().getAuthentication().getPrincipal(); if(p instanceof SessionUser s) return s.id(); throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Kimlik doğrulanamadı"); }


    private LocalDate parseDate(String s,String f){ if(s==null||s.isBlank()) return null; try{ return LocalDate.parse(s);}catch(DateTimeParseException e){ throw new ResponseStatusException(HttpStatus.BAD_REQUEST,f+" yyyy-MM-dd formatında olmalı"); }}
    private LocalTime parseTime(String s,String f){ if(s==null||s.isBlank()) return null; try{ return LocalTime.parse(s);}catch(DateTimeParseException e){ throw new ResponseStatusException(HttpStatus.BAD_REQUEST,f+" HH:mm formatında olmalı"); }}
    private String toStr(Object o){ return o==null?null:o.toString(); }
    private ResponseStatusException notFound(){ return new ResponseStatusException(HttpStatus.NOT_FOUND,"Kayıt bulunamadı"); }
    private String defaultString(String v,String fb){ return (v==null||v.isBlank())?fb:v.trim(); }
}