package ru.aggregator.marketplaceaggregator.enums;

import lombok.Getter;

@Getter
public enum Marketplace {
    OZON("Ozon", "https://www.ozon.ru"),
    WILDBERRIES("Wildberries", "https://www.wildberries.ru");

    private final String displayName;
    private final String baseUrl;

    Marketplace(String displayName, String baseUrl) {
        this.displayName = displayName;
        this.baseUrl = baseUrl;
    }
}
