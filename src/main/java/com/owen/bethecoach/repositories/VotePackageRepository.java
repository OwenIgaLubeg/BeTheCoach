package com.owen.bethecoach.repositories;

import com.owen.bethecoach.models.VotePackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VotePackageRepository extends JpaRepository<VotePackage, Long> {
    List<VotePackage> findByIsActiveTrue();
    List<VotePackage> findByIsActiveTrueOrderByPriceAsc();
    Optional<VotePackage> findByName(VotePackage.PackageName name);
}
