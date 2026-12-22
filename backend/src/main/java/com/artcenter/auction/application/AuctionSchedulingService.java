package com.artcenter.auction.application;

import com.artcenter.auction.domain.Auction;
import com.artcenter.auction.domain.AuctionStatus;
import com.artcenter.auction.infrastructure.AuctionRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AuctionSchedulingService {

    private final AuctionRepository auctionRepository;

    public AuctionSchedulingService(AuctionRepository auctionRepository) {
        this.auctionRepository = auctionRepository;
    }

    @Scheduled(
            fixedDelayString =
                    "${artcenter.auction.scheduling.interval-ms:30000}"
    )
    @Transactional
    public void processAuctionSchedules() {

        Instant now = Instant.now();

        // 1. Mark approved auctions with future start times as scheduled.
        List<Auction> approvedFutureAuctions =
                auctionRepository.findByStatusAndStartsAtAfter(
                        AuctionStatus.APPROVED,
                        now
                );

        for (Auction auction : approvedFutureAuctions) {
            auction.schedule();
        }

        // 2. Activate approved auctions whose start time has arrived.
        activateDueAuctions(AuctionStatus.APPROVED, now);

        // 3. Activate scheduled auctions whose start time has arrived.
        activateDueAuctions(AuctionStatus.SCHEDULED, now);

        // 4. Close active auctions whose end time has arrived.
        List<Auction> endedAuctions =
                auctionRepository.findByStatusAndEndsAtLessThanEqual(
                        AuctionStatus.ACTIVE,
                        now
                );

        for (Auction auction : endedAuctions) {
            auction.close();
        }
    }

    private void activateDueAuctions(
            AuctionStatus status,
            Instant now
    ) {
        List<Auction> dueAuctions =
                auctionRepository.findByStatusAndStartsAtLessThanEqual(
                        status,
                        now
                );

        for (Auction auction : dueAuctions) {
            auction.activate();
        }
    }
}
