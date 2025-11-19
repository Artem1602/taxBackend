package com.taxes.taxBackend.repositories;

import com.taxes.taxBackend.entities.TaxEntity;
import com.taxes.taxBackend.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaxRepository extends JpaRepository<TaxEntity, Long> {
    List<TaxEntity> findByUser(UserEntity user);

}
