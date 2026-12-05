package com.shree.Service;

import com.shree.enums.AirlineStatus;
import com.shree.payload.request.AirlineRequest;
import com.shree.payload.response.AirlineDropdownItem;
import com.shree.payload.response.AirlineResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AirlineService {

    AirlineResponse createAirline(AirlineRequest request, Long ownerId);
    AirlineResponse getAirlineByOwner(Long ownerId) throws Exception;
    Page<AirlineResponse> getAllAirlines(Pageable pageable);
    AirlineResponse getAirlineById(Long id) throws Exception;
    AirlineResponse updateAirlines(AirlineRequest request ,Long ownerId) throws Exception;
    void  deleteAirlines(Long id,Long ownerId) throws Exception;

    AirlineResponse changeStatusByAdmin(Long airlineId, AirlineStatus status) throws Exception;

    List<AirlineDropdownItem> getAirlineDropdown();



}
