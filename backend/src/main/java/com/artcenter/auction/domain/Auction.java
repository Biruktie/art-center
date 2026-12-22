package com.artcenter.auction.domain;

import com.artcenter.common.exception.DomainException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auctions")
public class Auction {

    @Id
    private UUID id;

    @Column(name = "artwork_id", nullable = false, unique = true)
    private UUID artworkId;

    @Column(name = "artist_id", nullable = false)
    private UUID artistId;

    @Column(name = "starting_price", nullable = false, precision = 14, scale = 2)
    private BigDecimal startingPrice;

    @Column(name = "reserve_price", precision = 14, scale = 2)
    private BigDecimal reservePrice;

    @Column(name = "buy_now_price", precision = 14, scale = 2)
    private BigDecimal buyNowPrice;

    @Column(name = "bid_increment", nullable = false, precision = 14, scale = 2)
    private BigDecimal bidIncrement;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AuctionStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Auction() {
    }

    private Auction(
            UUID id,
            UUID artworkId,
            UUID artistId,
            BigDecimal startingPrice,
            BigDecimal reservePrice,
            BigDecimal buyNowPrice,
            BigDecimal bidIncrement,
            Instant startsAt,
            Instant endsAt
    ) {
        this.id = id;
        this.artworkId = artworkId;
        this.artistId = artistId;
        this.startingPrice = startingPrice;
        this.reservePrice = reservePrice;
        this.buyNowPrice = buyNowPrice;
        this.bidIncrement = bidIncrement;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.status = AuctionStatus.PENDING_REVIEW;
    }

    public static Auction create(
            UUID id,
            UUID artworkId,
            UUID artistId,
            BigDecimal startingPrice,
            BigDecimal reservePrice,
            BigDecimal buyNowPrice,
            BigDecimal bidIncrement,
            Instant startsAt,
            Instant endsAt
    ) {
        return new Auction(
                id,
                artworkId,
                artistId,
                startingPrice,
                reservePrice,
                buyNowPrice,
                bidIncrement,
                startsAt,
                endsAt
        );
    }

    public void updatePricing(
            BigDecimal startingPrice,
            BigDecimal reservePrice,
            BigDecimal buyNowPrice,
            BigDecimal bidIncrement
    ) {
        if (status != AuctionStatus.PENDING_REVIEW
                && status != AuctionStatus.REJECTED) {
            throw new DomainException(
                    HttpStatus.CONFLICT,
                    "AUCTION_PRICING_LOCKED",
                    "Pricing can only be modified while an auction is pending review or rejected."
            );
        }

        this.startingPrice = startingPrice;
        this.reservePrice = reservePrice;
        this.buyNowPrice = buyNowPrice;
        this.bidIncrement = bidIncrement;
    }

    public void approve() {
        if (this.status != AuctionStatus.PENDING_REVIEW) {
            throw new DomainException(
                    HttpStatus.CONFLICT,
                    "AUCTION_NOT_PENDING_REVIEW",
                    "Only auctions pending review can be approved."
            );
        }

        this.status = AuctionStatus.APPROVED;
    }

    public void reject() {
        if (this.status != AuctionStatus.PENDING_REVIEW) {
            throw new DomainException(
                    HttpStatus.CONFLICT,
                    "AUCTION_NOT_PENDING_REVIEW",
                    "Only auctions pending review can be rejected."
            );
        }

        this.status = AuctionStatus.REJECTED;
    }


    public void schedule() {
        if (this.status != AuctionStatus.APPROVED) {
            throw new DomainException(
                    HttpStatus.CONFLICT,
                    "AUCTION_NOT_APPROVED",
                    "Only approved auctions can be scheduled."
            );
        }

        this.status = AuctionStatus.SCHEDULED;
    }

    public void activate() {
        if (this.status != AuctionStatus.APPROVED
                && this.status != AuctionStatus.SCHEDULED) {
            throw new DomainException(
                    HttpStatus.CONFLICT,
                    "AUCTION_NOT_READY_TO_ACTIVATE",
                    "Only approved or scheduled auctions can be activated."
            );
        }

        this.status = AuctionStatus.ACTIVE;
    }

    public void close() {
        if (this.status != AuctionStatus.ACTIVE) {
            throw new DomainException(
                    HttpStatus.CONFLICT,
                    "AUCTION_NOT_ACTIVE",
                    "Only active auctions can be closed."
            );
        }

        this.status = AuctionStatus.CLOSED;
    }


    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getArtworkId() {
        return artworkId;
    }

    public UUID getArtistId() {
        return artistId;
    }

    public BigDecimal getStartingPrice() {
        return startingPrice;
    }

    public BigDecimal getReservePrice() {
        return reservePrice;
    }

    public BigDecimal getBuyNowPrice() {
        return buyNowPrice;
    }

    public BigDecimal getBidIncrement() {
        return bidIncrement;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public AuctionStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
