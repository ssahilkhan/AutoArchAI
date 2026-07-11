package com.autoarchai.itre.exception;

public class TechnologyRecommendationException extends RuntimeException {
    public TechnologyRecommendationException(String message) {
        super(message);
    }

    public TechnologyRecommendationException(String message, Throwable cause) {
        super(message, cause);
    }
}
