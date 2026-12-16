package com.pe.yapez_customer.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ReviewTest {

    @Test
    void newReview_shouldHaveExpectedDefaultValues() {
        Review review = new Review();

        assertThat(review.getId()).isNull();
        assertThat(review.getStatus()).isEqualTo(Review.ReviewStatus.PENDING);
        assertThat(review.getIsVerifiedPurchase()).isFalse();
        assertThat(review.getLikesCount()).isZero();
        assertThat(review.getReported()).isFalse();
    }
}
