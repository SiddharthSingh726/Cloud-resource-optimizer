package com.optimizer.repository;

import com.optimizer.model.CloudAccount;
import com.optimizer.model.enums.CloudProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CloudAccountRepository extends JpaRepository<CloudAccount, Long> {

    List<CloudAccount> findByProvider(CloudProvider provider);

    List<CloudAccount> findByActiveTrue();

    List<CloudAccount> findByProviderAndActiveTrue(CloudProvider provider);
}
