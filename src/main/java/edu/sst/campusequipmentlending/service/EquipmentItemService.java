package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.*;
import edu.sst.campusequipmentlending.exception.*;
import edu.sst.campusequipmentlending.repository.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class EquipmentItemService {
 private final EquipmentItemRepository repository; private final LendingDeskProfileRepository profileRepository;
 public EquipmentItemService(EquipmentItemRepository r,LendingDeskProfileRepository p){repository=r;profileRepository=p;}
 public EquipmentItemResponse create(EquipmentItemCreateRequest r){validate(r.assetName(),r.description(),r.categories());EquipmentItem i=new EquipmentItem();apply(i,r.assetName(),r.description(),r.categories(),owner(r.ownerId()));return response(repository.save(i));}
 @Transactional(readOnly=true) public EquipmentItemPageResponse findAll(int page,int size){return page(repository.findAll(sorted(page,size)));}
 @Transactional(readOnly=true) public EquipmentItemResponse findById(Long id){positive(id,"id");return response(repository.findById(id).orElseThrow(()->missing(id)));}
 public EquipmentItemResponse replace(Long id,EquipmentItemReplaceRequest r){positive(id,"id");validate(r.assetName(),r.description(),r.categories());LendingDeskProfile o=owner(r.ownerId());EquipmentItem i=repository.findById(id).orElseThrow(()->missing(id));apply(i,r.assetName(),r.description(),r.categories(),o);return response(repository.save(i));}
 public EquipmentItemResponse patch(Long id,EquipmentItemPatchRequest r){positive(id,"id");EquipmentItem i=repository.findById(id).orElseThrow(()->missing(id));if(r.isAssetNameSet())i.setAssetName(text(r.getAssetName(),"assetName",2,100));if(r.isDescriptionSet())i.setDescription(text(r.getDescription(),"description",5,1000));if(r.isCategoriesSet())i.setCategories(tags(r.getCategories()));if(r.isOwnerIdSet())i.setOwner(owner(r.getOwnerId()));return response(repository.save(i));}
 @Transactional(readOnly=true) public EquipmentItemPageResponse searchByTag(String tag,int page,int size){return page(repository.findDistinctByTag(text(tag,"tag",1,40),sorted(page,size)));}
 @Transactional(readOnly=true) public EquipmentItemPageResponse findByOwnerId(Long ownerId,int page,int size){positive(ownerId,"ownerId");LendingDeskProfile o=owner(ownerId);return page(repository.findByOwner_Id(o.getId(),sorted(page,size)));}
 private Pageable sorted(int p,int s){if(p<0||s<1||s>100)throw new InvalidRequestException("page must be >= 0 and size must be between 1 and 100");return PageRequest.of(p,s,Sort.by("id").ascending());}
 private EquipmentItemPageResponse page(Page<EquipmentItem> p){return new EquipmentItemPageResponse(p.getContent().stream().map(this::response).toList(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages(),p.isFirst(),p.isLast());}
 private void validate(String n,String d,Set<String> c){text(n,"assetName",2,100);text(d,"description",5,1000);tags(c);}
 private String text(String v,String f,int min,int max){if(v==null)throw new InvalidRequestException(f+" is required");String x=v.trim();if(x.length()<min||x.length()>max)throw new InvalidRequestException(f+" must be between "+min+" and "+max+" characters");return x;}
 private Set<String> tags(Set<String> a){if(a==null||a.size()>10)throw new InvalidRequestException("categories must contain 0 to 10 tags");Set<String> out=new LinkedHashSet<>();for(String x:a)out.add(text(x,"category",1,40));return out;}
 private void positive(Long id,String f){if(id==null||id<=0)throw new InvalidRequestException(f+" must be positive");}
 private LendingDeskProfile owner(Long id){positive(id,"ownerId");return profileRepository.findById(id).orElseThrow(()->new LendingDeskProfileNotFoundException("Lending desk owner "+id+" not found"));}
 private void apply(EquipmentItem i,String n,String d,Set<String> c,LendingDeskProfile o){i.setAssetName(n.trim());i.setDescription(d.trim());i.setCategories(tags(c));i.setOwner(o);}
 private EquipmentItemResponse response(EquipmentItem i){return new EquipmentItemResponse(i.getId(),i.getAssetName(),i.getDescription(),i.getCategories(),i.getOwner().getId());}
 private EquipmentItemNotFoundException missing(Long id){return new EquipmentItemNotFoundException("Equipment item "+id+" not found");}
}
