package com.example.demo.service;

import com.example.demo.dto.RatingSummary;
import com.example.demo.mapper.RatingMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {
    @Mock
    private RatingMapper ratingMapper;
    @InjectMocks
    private RatingService ratingService;

    @Test
    void returnsZeroSummaryWhenMapperReturnsNull() {
        when(ratingMapper.findSummary(1L)).thenReturn(null);
        assertEquals(0, ratingService.getSummary(1L).getRatingCount());
    }

    @Test
    void savesValidScore() {
        ratingService.rate(1L, 2L, 9);
        verify(ratingMapper).upsert(1L, 2L, 9);
    }

    @Test
    void rejectsOutOfRangeScore() {
        assertThrows(IllegalArgumentException.class, () -> ratingService.rate(1L, 2L, 0));
        assertThrows(IllegalArgumentException.class, () -> ratingService.rate(1L, 2L, 11));
        assertThrows(IllegalArgumentException.class, () -> ratingService.rate(1L, 2L, null));
        verifyNoInteractions(ratingMapper);
    }

    @Test
    void anonymousUserHasNoScore() {
        assertNull(ratingService.getUserScore(1L, null));
        verifyNoInteractions(ratingMapper);
    }

    @Test
    void returnsExistingSummary() {
        RatingSummary summary = new RatingSummary();
        summary.setAverageRating(8.6);
        summary.setRatingCount(5);
        when(ratingMapper.findSummary(1L)).thenReturn(summary);

        RatingSummary result = ratingService.getSummary(1L);
        assertEquals(8.6, result.getAverageRating());
        assertEquals(5, result.getRatingCount());
    }
}
