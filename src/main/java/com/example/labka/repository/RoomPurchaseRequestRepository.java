package com.example.labka.repository;

import com.example.labka.model.RequestStatus;
import com.example.labka.model.RoomPurchaseRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomPurchaseRequestRepository extends JpaRepository<RoomPurchaseRequest, Long> {
    List<RoomPurchaseRequest> findByGuestUsernameOrderByCreatedAtDesc(String guestUsername);

    List<RoomPurchaseRequest> findByStatusOrderByCreatedAtAsc(RequestStatus status);

    List<RoomPurchaseRequest> findByStatusOrderByCheckOutAsc(RequestStatus status);

    List<RoomPurchaseRequest> findTop20ByOrderByCreatedAtDesc();
}
