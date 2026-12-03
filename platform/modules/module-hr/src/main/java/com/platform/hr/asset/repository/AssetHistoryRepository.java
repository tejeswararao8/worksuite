package com.platform.hr.asset.repository;

import com.platform.hr.asset.entity.AssetHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AssetHistoryRepository extends JpaRepository<AssetHistory, UUID> {
    List<AssetHistory> findByAssetIdOrderByEventAtDesc(UUID assetId);
}
