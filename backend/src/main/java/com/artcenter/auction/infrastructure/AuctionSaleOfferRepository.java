package com.artcenter.auction.infrastructure;

import com.artcenter.auction.domain.AuctionOfferStatus;
import com.artcenter.auction.domain.AuctionSaleOffer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AuctionSaleOfferRepository extends JpaRepository<AuctionSaleOffer, UUID> {

    List<AuctionSaleOffer> findAllByAuctionIdOrderByCreatedAtAscIdAsc(UUID auctionId);

    List<AuctionSaleOffer> findAllByAuctionIdAndStatusOrderByCreatedAtAsc(
            UUID auctionId,
            AuctionOfferStatus status
    );

    List<AuctionSaleOffer> findAllByStatusAndResponseDeadlineAtLessThanEqual(
            AuctionOfferStatus status,
            Instant deadline
    );

    List<AuctionSaleOffer> findAllByStatusAndPaymentReportDeadlineAtLessThanEqual(
            AuctionOfferStatus status,
            Instant deadline
    );
}