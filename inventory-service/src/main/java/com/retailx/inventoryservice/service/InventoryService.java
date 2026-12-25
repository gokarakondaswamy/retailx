package com.retailx.inventoryservice.service;

import com.retailx.inventoryservice.constants.InventoryConstants;
import com.retailx.inventoryservice.dto.InventoryReservationResponse;
import com.retailx.inventoryservice.dto.InventoryReserveBatchResponse;
import com.retailx.inventoryservice.dto.ReserveInventoryBatchRequest;
import com.retailx.inventoryservice.dto.ReserveInventoryRequest;
import com.retailx.inventoryservice.entity.Inventory;
import com.retailx.inventoryservice.entity.InventoryReservation;
import com.retailx.inventoryservice.enums.ReservationStatus;
import com.retailx.inventoryservice.exception.*;
import com.retailx.inventoryservice.repository.InventoryRepository;
import com.retailx.inventoryservice.repository.InventoryReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InventoryService {
    private  final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository inventoryReservationRepository;
    public InventoryService(InventoryRepository inventoryRepository,InventoryReservationRepository inventoryReservationRepository){
        this.inventoryRepository=inventoryRepository;
        this.inventoryReservationRepository=inventoryReservationRepository;
    }

    @Transactional
    public InventoryReserveBatchResponse  reserveInventory(ReserveInventoryBatchRequest request) {
        Set<Long> uniqueOfferIds = request.getItems().stream().map(ReserveInventoryRequest :: getOfferId).collect(Collectors.toSet());
        if(uniqueOfferIds.size() != request.getItems().size()){
            throw new DuplicateReservationException(
                    InventoryConstants.DUPLICATE_OFFER_IDS
            );
        }
        List<InventoryReservation> existingReservations  = inventoryReservationRepository.findAllByOrderId( request.getOrderId());
        Map<Long, InventoryReservation> reservationMap =   existingReservations.stream()
                .collect(Collectors.toMap(
                        InventoryReservation::getOfferId,
                        Function.identity()
                ));

        List<ReserveInventoryRequest> reserveInventoryRequestList =
                request.getItems().stream()
                        .sorted(Comparator.comparing(ReserveInventoryRequest::getOfferId))
                        .toList();
        InventoryReserveBatchResponse response=new InventoryReserveBatchResponse();
        response.setOrderId(request.getOrderId());
        Map<Long, Inventory> inventoryMap = new HashMap<>();
        for(ReserveInventoryRequest inventoryRequest:reserveInventoryRequestList) {
            Inventory inventory = inventoryRepository
                    .findByOfferIdForUpdate(inventoryRequest.getOfferId())
                    .orElseThrow(
                            () -> new InventoryNotFoundException(
                                    String.format(
                                            InventoryConstants.INVENTORY_NOT_FOUND,
                                            inventoryRequest.getOfferId()
                                    )
                            )
                    );

            inventoryMap.put(inventoryRequest.getOfferId(), inventory);
        }
        if (!reservationMap.isEmpty()) {
            if (validateExistingReservations(reserveInventoryRequestList, reservationMap)) {

                response.setOrderId(request.getOrderId());

                for (ReserveInventoryRequest item : reserveInventoryRequestList) {
                    InventoryReservation existing =
                            reservationMap.get(item.getOfferId());

                    response.addItem(new InventoryReservationResponse(
                            existing.getOrderId(),
                            existing.getOfferId(),
                            existing.getStatus()
                    ));
                }

                return response;
            }
        }
        for(ReserveInventoryRequest inventoryRequest:reserveInventoryRequestList) {
            Inventory inventory = inventoryMap.get(inventoryRequest.getOfferId());
            int availableQuantity =
                    inventory.getTotalQuantity() - inventory.getReservedQuantity();

            if (availableQuantity < inventoryRequest.getQuantity()) {
                throw new InsufficientStockException(
                        String.format(
                                InventoryConstants.INSUFFICIENT_STOCK,
                                inventoryRequest.getOfferId(),
                                inventoryRequest.getQuantity(),
                                availableQuantity
                        )
                );
            }
        }
        for(ReserveInventoryRequest inventoryRequest:reserveInventoryRequestList) {
            Inventory inventory = inventoryMap.get(inventoryRequest.getOfferId());
            inventory.setReservedQuantity(
                    inventory.getReservedQuantity() + inventoryRequest.getQuantity()
            );

            InventoryReservation inventoryReservation= new InventoryReservation();
            inventoryReservation.setInventory(inventory);
            inventoryReservation.setOfferId(inventoryRequest.getOfferId());
            inventoryReservation.setOrderId(request.getOrderId());
            inventoryReservation.setQuantity(inventoryRequest.getQuantity());
            inventoryReservation.setStatus(ReservationStatus.RESERVED);
            LocalDateTime createdAt = LocalDateTime.now();
            inventoryReservation.setCreatedAt(createdAt);
            inventoryReservation.setExpiresAt(
                    createdAt.plusMinutes(
                            InventoryConstants.RESERVATION_EXPIRY_MINUTES
                    )
            );
            InventoryReservation savedReservation = inventoryReservationRepository.save(inventoryReservation);
            response.addItem(new InventoryReservationResponse(
                    savedReservation.getOrderId(),
                    savedReservation.getOfferId(),
                    savedReservation.getStatus()
                    )
                    );

        }


        return response;

    }

    @Transactional
    public InventoryReservationResponse releaseInventory(Long orderId,Long offerId){

        Inventory inventory = inventoryRepository
                .findByOfferIdForUpdate(offerId)
                .orElseThrow(
                        () -> new InventoryNotFoundException(
                                String.format(
                                        InventoryConstants.INVENTORY_NOT_FOUND,
                                        offerId
                                )
                        )
                );
        InventoryReservation inventoryReservation=inventoryReservationRepository
                .findByOrderIdAndOfferId(orderId,offerId)
                .orElseThrow(
                        () ->
                                new ReservationNotFoundException(
                                        String.format(
                                                InventoryConstants.RESERVATION_NOT_FOUND,
                                                orderId,
                                                offerId
                                        )
                                )
                );
        if(inventoryReservation.getStatus() == ReservationStatus.RELEASED){
            InventoryReservationResponse response= new InventoryReservationResponse(
                    inventoryReservation.getOrderId(),
                    inventoryReservation.getOfferId(),
                    inventoryReservation.getStatus()
            );
            return response;


        }
        else if(inventoryReservation.getStatus() == ReservationStatus.EXPIRED){
            InventoryReservationResponse response= new InventoryReservationResponse(
                    inventoryReservation.getOrderId(),
                    inventoryReservation.getOfferId(),
                    inventoryReservation.getStatus()
            );
            return response;

        }
        else if(inventoryReservation.getStatus() == ReservationStatus.CONFIRMED){
            throw  new InvalidReservationStateException(
                    String.format(
                            InventoryConstants.CONFIRMED_RESERVATION_CANNOT_BE_RELEASED,
                            orderId,
                            offerId
                    )
            );
        }
        if (inventory.getReservedQuantity()
                < inventoryReservation.getQuantity()) {

            throw new InventoryConsistencyException(
                    String.format(
                            InventoryConstants.INCONSISTENT_RESERVED_QUANTITY,
                            offerId,
                            inventory.getReservedQuantity(),
                            inventoryReservation.getQuantity()
                    )
            );
        }
        int realsedQuantity=inventory.getReservedQuantity()-inventoryReservation.getQuantity();
        inventory.setReservedQuantity(realsedQuantity);
        inventoryReservation.setStatus(ReservationStatus.RELEASED);

        InventoryReservationResponse response= new InventoryReservationResponse(
                inventoryReservation.getOrderId(),
                inventoryReservation.getOfferId(),
                inventoryReservation.getStatus()
        );
        return response;

    }


    @Transactional
    public void expireReservation(Long orderId,Long offerId){

        Inventory inventory = inventoryRepository
                .findByOfferIdForUpdate(offerId)
                .orElseThrow(
                        () -> new InventoryNotFoundException(
                                String.format(
                                        InventoryConstants.INVENTORY_NOT_FOUND,
                                        offerId
                                )
                        )
                );

        InventoryReservation inventoryReservation=inventoryReservationRepository
                .findByOrderIdAndOfferId(orderId,offerId)
                .orElseThrow(
                        () ->
                                new ReservationNotFoundException(
                                        String.format(
                                                InventoryConstants.RESERVATION_NOT_FOUND,
                                                orderId,
                                                offerId
                                        )
                                )
                );
        ReservationStatus status = inventoryReservation.getStatus();

        if( status != ReservationStatus.RESERVED  ){
            return;

        }

        LocalDateTime presentTime = LocalDateTime.now();
        if (inventoryReservation.getExpiresAt().isAfter(presentTime)) {
            return;
        }
        if (inventory.getReservedQuantity()
                < inventoryReservation.getQuantity()) {

            throw new InventoryConsistencyException(
                    String.format(
                            InventoryConstants.INCONSISTENT_RESERVED_QUANTITY,
                            offerId,
                            inventory.getReservedQuantity(),
                            inventoryReservation.getQuantity()
                    )
            );
        }
        inventory.setReservedQuantity(inventory.getReservedQuantity()-inventoryReservation.getQuantity());
        inventoryReservation.setStatus(ReservationStatus.EXPIRED);

    }
    @Transactional
    public InventoryReservationResponse confirmReservation(Long orderId, Long offerId){
        Inventory inventory = inventoryRepository
                .findByOfferIdForUpdate(offerId)
                .orElseThrow(
                        () -> new InventoryNotFoundException(
                                String.format(
                                        InventoryConstants.INVENTORY_NOT_FOUND,
                                        offerId
                                )
                        )
                );

        InventoryReservation inventoryReservation=inventoryReservationRepository
                .findByOrderIdAndOfferId(orderId,offerId)
                .orElseThrow(
                        () ->
                                new ReservationNotFoundException(
                                        String.format(
                                                InventoryConstants.RESERVATION_NOT_FOUND,
                                                orderId,
                                                offerId
                                        )
                                )
                );

        if(inventoryReservation.getStatus() == ReservationStatus.CONFIRMED){
            InventoryReservationResponse response= new InventoryReservationResponse(orderId,
                    offerId,
                    ReservationStatus.CONFIRMED
                    );

            return response;


        }

        if(inventoryReservation.getStatus() == ReservationStatus.RELEASED){
            throw  new InvalidReservationStateException(
                   String.format(
                           InventoryConstants.RELEASED_RESERVATION_CANNOT_BE_CONFIRMED,
                           orderId,
                           offerId
                   )
            );

        }
        if(inventoryReservation.getStatus() == ReservationStatus.EXPIRED){
            throw  new ReservationExpiredException(
                    String.format(
                            InventoryConstants.EXPIRED_RESERVATION_CANNOT_BE_CONFIRMED,
                            orderId,
                            offerId
                    )
            );
        }

        LocalDateTime presentTime = LocalDateTime.now();

        if(!inventoryReservation.getExpiresAt().isAfter(presentTime)){
            throw  new ReservationExpiredException(
                    String.format(
                            InventoryConstants.EXPIRED_RESERVATION_CANNOT_BE_CONFIRMED,
                            orderId,
                            offerId
                    )
            );

        }
        int reservationQuantity =
                inventoryReservation.getQuantity();

        if (inventory.getReservedQuantity() < reservationQuantity
                || inventory.getTotalQuantity() < reservationQuantity) {

            throw new InventoryConsistencyException(
                    String.format(
                            InventoryConstants
                                    .INCONSISTENT_CONFIRMATION_QUANTITY,
                            offerId,
                            inventory.getTotalQuantity(),
                            inventory.getReservedQuantity(),
                            reservationQuantity
                    )
            );
        }

        inventory.setReservedQuantity(inventory.getReservedQuantity() - reservationQuantity);

        inventory.setTotalQuantity(inventory.getTotalQuantity() - reservationQuantity);

        inventoryReservation.setStatus(ReservationStatus.CONFIRMED);

        InventoryReservationResponse response= new InventoryReservationResponse(orderId,
                offerId,
                ReservationStatus.CONFIRMED
                );

        return response;

    }
    public boolean validateExistingReservations(
            List<ReserveInventoryRequest> requestList,
            Map<Long, InventoryReservation> reservationMap) {

        if (requestList.size() != reservationMap.size()) {
            throw new InventoryConsistencyException(
                  String.format(
                          InventoryConstants.RESERVATION_ALREADY_EXISTS
                  )
            );
        }

        for (ReserveInventoryRequest inventory : requestList) {

            InventoryReservation existingInventory =
                    reservationMap.get(inventory.getOfferId());

            if (existingInventory == null ||
                    !inventory.getQuantity().equals(existingInventory.getQuantity()) ||
                    existingInventory.getStatus() != ReservationStatus.RESERVED) {
                System.out.println("@@@@@@@@@@@@@@@");

                throw new InventoryConsistencyException(
                        InventoryConstants.RESERVATION_ALREADY_EXISTS
                );
            }
        }

        return true;
    }

}
