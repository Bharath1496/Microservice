package com.dyashin.inventoryservice.service;

import com.netflix.discovery.converters.Auto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class CacheInspectionService {

    @Autowired
    public CacheManager cacheManager;

    public void getCache(String name){
      Cache cache=  cacheManager.getCache(name);
      if(cache != null){
          System.out.println("Cache found");
          System.out.println(Objects.requireNonNull(cache.getNativeCache()).toString());
      }else{
          System.out.println("Cache not found");
      }
    }


}
