package com.dyashin.tokengenerator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dyashin.tokengenerator.entity.OTPStore;
import java.util.List;


@Repository
public interface OTPStoreRepository extends JpaRepository<OTPStore, Long>{

	OTPStore findByEmail(String email);

}
