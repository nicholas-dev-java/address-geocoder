package com.geocoder.strategy;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Реестр стратегий геокодирования, собираемый Spring из всех реализаций {@link GeocodingStrategy}.
 */
@Component
public class GeocodingStrategyRegistry {

    private final Map<GeocodingProvider, GeocodingStrategy> strategies;

    /**
     * Собирает реестр из всех Spring-бинов {@link GeocodingStrategy}.
     *
     * @param strategyList список зарегистрированных стратегий
     */
    public GeocodingStrategyRegistry(List<GeocodingStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toUnmodifiableMap(
                        GeocodingStrategy::getProvider,
                        Function.identity()
                ));
    }

    /**
     * Возвращает стратегию для указанного провайдера.
     *
     * @param provider тип провайдера
     * @return стратегия геокодирования
     */
    public GeocodingStrategy get(GeocodingProvider provider) {
        GeocodingStrategy strategy = strategies.get(provider);
        if (strategy == null) {
            throw new IllegalStateException("Стратегия геокодирования не зарегистрирована для провайдера: " + provider);
        }
        return strategy;
    }
}
