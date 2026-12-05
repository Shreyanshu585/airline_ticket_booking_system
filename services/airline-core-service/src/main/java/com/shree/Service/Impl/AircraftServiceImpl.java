package com.shree.Service.Impl;

import com.shree.Mapper.AircraftMapper;
import com.shree.Repository.AircraftRepository;
import com.shree.Repository.AirlineRepository;
import com.shree.Service.AircraftService;
import com.shree.model.Aircraft;
import com.shree.model.Airline;
import com.shree.payload.request.AircraftRequest;
import com.shree.payload.response.AircraftResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AircraftServiceImpl implements AircraftService {
   private final AircraftRepository aircraftRepository;

   private final AirlineRepository airlineRepository;

    @Override
    public AircraftResponse createAircraft(AircraftRequest request, Long ownerId) throws Exception {
        Airline airline = airlineRepository.findByOwnerId(ownerId).orElseThrow(()-> new Exception("airline not exist for this ownerId"));

        Aircraft aircraft =  AircraftMapper.toEntity(request,airline);

        if(aircraftRepository.existsByCode(aircraft.getCode())){
            throw new Exception("code already exist");
        }
        if(aircraft.getSeatingCapacity()< aircraft.getTotalSeats()){
            throw new Exception("seating capacity can't exceed to total seat");
        }


        return AircraftMapper.toResponse(
                aircraftRepository.save(aircraft)
        );
    }

    @Override
    public AircraftResponse getById(Long id) throws Exception {
       Aircraft aircraft= aircraftRepository.findById(id).orElseThrow(
                ()-> new Exception("aircraft ot existing with id")
        );
       return AircraftMapper.toResponse(aircraft);
    }

    @Override
    public List<AircraftResponse> listAircraftByOwner(Long ownerId) throws Exception {
        Airline airline = airlineRepository.findByOwnerId(ownerId).orElseThrow(()->
                new Exception("this owner dont have airline"));

        return aircraftRepository.findByAirlineId(airline.getId())
                .stream()
                .map(AircraftMapper::toResponse).toList();

    }

    @Override
    public AircraftResponse updateAircraft(AircraftRequest request, Long ownerId) {
        // These two methods were previously empty stubs (return null; / no
        // body). Implemented here using the aircraft's unique "code" as
        // the lookup key, since neither method's original signature takes
        // an aircraftId - "code" is the same unique business key already
        // used for the duplicate-check in createAircraft. Authorization is
        // enforced by additionally verifying the aircraft's airline
        // belongs to the calling ownerId, mirroring the ownership check
        // createAircraft already performs.
        try {
            Airline airline = airlineRepository.findByOwnerId(ownerId)
                    .orElseThrow(() -> new RuntimeException("this owner dont have airline"));

            Aircraft aircraft = aircraftRepository.findByCode(request.getCode())
                    .orElseThrow(() -> new RuntimeException("aircraft not found with code: " + request.getCode()));

            if (aircraft.getAirline() == null || !aircraft.getAirline().getId().equals(airline.getId())) {
                throw new RuntimeException("this aircraft does not belong to your airline");
            }

            AircraftMapper.updateEntity(aircraft, request);
            return AircraftMapper.toResponse(aircraftRepository.save(aircraft));
        } catch (RuntimeException e) {
            throw e;
        }
    }

    @Override
    public void deleteAircraft(Long aircraftId, Long ownerId) {
        Airline airline = airlineRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new RuntimeException("this owner dont have airline"));

        Aircraft aircraft = aircraftRepository.findById(aircraftId)
                .orElseThrow(() -> new RuntimeException("aircraft not found with id: " + aircraftId));

        if (aircraft.getAirline() == null || !aircraft.getAirline().getId().equals(airline.getId())) {
            throw new RuntimeException("this aircraft does not belong to your airline");
        }

        aircraftRepository.delete(aircraft);
    }
}
