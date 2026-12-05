package com.shree.Service;

import com.shree.payload.request.AircraftRequest;
import com.shree.payload.response.AircraftResponse;

import java.util.List;

public interface AircraftService {
    AircraftResponse createAircraft(AircraftRequest request, Long ownerId) throws Exception;
    AircraftResponse getById(Long aircraftId) throws Exception;
    List<AircraftResponse> listAircraftByOwner(Long ownerId) throws Exception;
    AircraftResponse updateAircraft(AircraftRequest request, Long ownerId);
    void deleteAircraft(Long aircraftId, Long ownerId);


}
