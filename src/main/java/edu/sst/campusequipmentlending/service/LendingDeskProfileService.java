package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.*;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import java.util.*;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class LendingDeskProfileService {
 private final LendingDeskProfileRepository repository;
 public LendingDeskProfileService(LendingDeskProfileRepository repository){this.repository=repository;}
 public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest r){validate(r.name(),r.contactEmail(),r.equipmentSummary(),r.supportedCategories()); email(r.contactEmail(),null); LendingDeskProfile p=new LendingDeskProfile(); apply(p,r.name(),r.contactEmail(),r.equipmentSummary(),r.supportedCategories()); return save(p);}
 @Transactional(readOnly=true) public LendingDeskProfilePageResponse findAll(int page,int size){return page(repository.findAll(sorted(page,size)));}
 @Transactional(readOnly=true) public LendingDeskProfileResponse findById(Long id){positive(id,"id");return response(repository.findById(id).orElseThrow(()->missing(id)));}
 public LendingDeskProfileResponse replace(Long id,LendingDeskProfileReplaceRequest r){positive(id,"id"); validate(r.name(),r.contactEmail(),r.equipmentSummary(),r.supportedCategories()); LendingDeskProfile p=repository.findById(id).orElseThrow(()->missing(id)); email(r.contactEmail(),id);apply(p,r.name(),r.contactEmail(),r.equipmentSummary(),r.supportedCategories());return save(p);}
 public LendingDeskProfileResponse patch(Long id,LendingDeskProfilePatchRequest r){positive(id,"id"); LendingDeskProfile p=repository.findById(id).orElseThrow(()->missing(id)); if(r.isNameSet())p.setName(text(r.getName(),"name",2,100)); if(r.isContactEmailSet()){String v=text(r.getContactEmail(),"contactEmail",1,254);if(!Pattern.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$",v))throw new InvalidRequestException("contactEmail must be a valid email");email(v,id);p.setContactEmail(v.toLowerCase(Locale.ROOT));} if(r.isEquipmentSummarySet())p.setEquipmentSummary(text(r.getEquipmentSummary(),"equipmentSummary",5,1000)); if(r.isSupportedCategoriesSet())p.setSupportedCategories(tags(r.getSupportedCategories(),"supportedCategories")); return save(p);}
 @Transactional(readOnly=true) public LendingDeskProfilePageResponse searchByTag(String tag,int page,int size){return page(repository.findDistinctByTag(tag(tag),sorted(page,size)));}
 private Pageable sorted(int page,int size){if(page<0||size<1||size>100)throw new InvalidRequestException("page must be >= 0 and size must be between 1 and 100");return PageRequest.of(page,size,Sort.by("id").ascending());}
 private LendingDeskProfilePageResponse page(Page<LendingDeskProfile> p){return new LendingDeskProfilePageResponse(p.getContent().stream().map(this::response).toList(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages(),p.isFirst(),p.isLast());}
 private LendingDeskProfileResponse save(LendingDeskProfile p){try{return response(repository.saveAndFlush(p));}catch(DataIntegrityViolationException e){throw new DuplicateLendingDeskProfileEmailException("Contact email already belongs to another profile");}}
 private void email(String e,Long except){repository.findByEmailIgnoreCase(e.trim()).ifPresent(x->{if(except==null||!x.getId().equals(except))throw new DuplicateLendingDeskProfileEmailException("Contact email already belongs to another profile");});}
 private void validate(String n,String e,String s,Set<String> t){text(n,"name",2,100);String em=text(e,"contactEmail",1,254);if(!Pattern.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$",em))throw new InvalidRequestException("contactEmail must be a valid email");text(s,"equipmentSummary",5,1000);tags(t,"supportedCategories");}
 private String text(String v,String f,int min,int max){if(v==null)throw new InvalidRequestException(f+" is required");String x=v.trim();if(x.length()<min||x.length()>max)throw new InvalidRequestException(f+" must be between "+min+" and "+max+" characters");return x;}
 private Set<String> tags(Set<String> a,String f){if(a==null||a.size()>10)throw new InvalidRequestException(f+" must contain 0 to 10 tags");Set<String> out=new LinkedHashSet<>();for(String x:a)out.add(text(x,f+" tag",1,40));return out;}
 private String tag(String t){return text(t,"tag",1,40);}
 private void positive(Long id,String f){if(id==null||id<=0)throw new InvalidRequestException(f+" must be positive");}
 private void apply(LendingDeskProfile p,String n,String e,String s,Set<String> t){p.setName(n.trim());p.setContactEmail(e.trim().toLowerCase(Locale.ROOT));p.setEquipmentSummary(s.trim());p.setSupportedCategories(tags(t,"supportedCategories"));}
 private LendingDeskProfileResponse response(LendingDeskProfile p){return new LendingDeskProfileResponse(p.getId(),p.getName(),p.getContactEmail(),p.getEquipmentSummary(),p.getSupportedCategories());}
 private LendingDeskProfileNotFoundException missing(Long id){return new LendingDeskProfileNotFoundException("Lending desk profile "+id+" not found");}
}
