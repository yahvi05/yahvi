package com.xeno.crm.repository;

import com.xeno.crm.model.Communication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommunicationRepository extends JpaRepository<Communication, Long> {

    List<Communication> findByCampaignId(Long campaignId);

    @Query("SELECT c.status, COUNT(c) FROM Communication c WHERE c.campaignId = :campaignId GROUP BY c.status")
    List<Object[]> countByCampaignIdGroupByStatus(@Param("campaignId") Long campaignId);

    @Query("SELECT c.status, COUNT(c) FROM Communication c GROUP BY c.status")
    List<Object[]> countAllGroupByStatus();

    long countByCampaignIdAndStatus(Long campaignId, String status);
}
