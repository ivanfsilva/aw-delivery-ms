package br.com.ivanferreira.awdelivery.courier.management.domain.service;

import br.com.ivanferreira.awdelivery.courier.management.domain.exception.DomainException;
import br.com.ivanferreira.awdelivery.courier.management.domain.model.Courier;
import br.com.ivanferreira.awdelivery.courier.management.domain.repository.CourierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CourierDeliveryService {

    private final CourierRepository courierRepository;

    public void assign(UUID deliveryId) {
        Courier courier = courierRepository.findTop1ByOrderByLastFulfilledDeliveryAtAsc()
                .orElseThrow(() -> new DomainException("No available courier found"));

        courier.assign(deliveryId);
        courierRepository.saveAndFlush(courier);

        log.info("Courier {} assigned to delivery {}", courier.getId(), deliveryId);
    }

    public void fulfill(UUID deliveryId) {
        Courier courier = courierRepository.findByPendingDeliveries_Id(deliveryId)
                .orElseThrow(() -> new DomainException("Courier not found for delivery " + deliveryId));

        courier.fulfill(deliveryId);
        courierRepository.saveAndFlush(courier);

        log.info("Courier {} fulfilled delivery {}", courier.getId(), deliveryId);
    }
}