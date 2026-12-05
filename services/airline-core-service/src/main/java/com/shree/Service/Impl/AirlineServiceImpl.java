package com.shree.Service.Impl;

import com.shree.Mapper.AirlineMapper;
import com.shree.Repository.AirlineRepository;
import com.shree.Service.AirlineService;
import com.shree.enums.AirlineStatus;
import com.shree.model.Airline;
import com.shree.payload.request.AirlineRequest;
import com.shree.payload.response.AirlineDropdownItem;
import com.shree.payload.response.AirlineResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AirlineServiceImpl implements AirlineService {
    private final AirlineRepository airlineRepository;


    @Override
    public AirlineResponse createAirline(AirlineRequest request, Long ownerId) {
        Airline airline = AirlineMapper.toEntity(request, ownerId);
        Airline savedAirline = airlineRepository.save(airline);


        return AirlineMapper.toResponse(savedAirline);
    }

    @Override
    public AirlineResponse getAirlineByOwner(Long ownerId) throws Exception {
        Airline airline = airlineRepository.findByOwnerId(ownerId).orElseThrow(() -> new Exception("airline not fount with ownerId " + ownerId));


        return AirlineMapper.toResponse(airline);

    }

    @Override
    public Page<AirlineResponse> getAllAirlines(Pageable pageable) {
        return airlineRepository.findAll(pageable).map(AirlineMapper::toResponse);
    }

    @Override
    public AirlineResponse getAirlineById(Long id) throws Exception {
        Airline airline = airlineRepository.findById(id).orElseThrow(() -> new Exception("airline not fount with Id " + id));


        return AirlineMapper.toResponse(airline);
    }

    @Override
    public AirlineResponse updateAirlines(AirlineRequest request, Long ownerId) throws Exception {
        Airline airline = airlineRepository.findByOwnerId(ownerId).orElseThrow(() -> new Exception("airline not fount with ownerId " + ownerId));

        AirlineMapper.updateEntity(airline, request);
        Airline savedAirline = airlineRepository.save(airline);
        return AirlineMapper.toResponse(savedAirline);
    }

    @Override
    public void deleteAirlines(Long id, Long ownerId) throws Exception {
        Airline airline = airlineRepository.findByOwnerId(ownerId).orElseThrow(() -> new Exception("airline not fount with ownerId " + ownerId));


        airlineRepository.delete(airline);
    }

    @Override
    public AirlineResponse changeStatusByAdmin(Long airlineId, AirlineStatus status) throws Exception {

        Airline airline = airlineRepository.findById(airlineId).orElseThrow(() -> new Exception("airline not fount with airlineId " + airlineId));

        airline.setStatus(status);
        Airline updatedAirline = airlineRepository.save(airline);


        return AirlineMapper.toResponse(updatedAirline);
    }

    @Override
    public List<AirlineDropdownItem> getAirlineDropdown() {
       return airlineRepository.findByStatus(AirlineStatus.ACTIVE)
                .stream()
                .map( a -> AirlineDropdownItem.builder()
                        .id(a.getId())
                        .name(a.getName())
                        .iataCode(a.getIataCode())
                        .icaoCode(a.getIcaoCode())
                        .logourl(a.getLogoUrl())
                        .build()

                ).toList();

    }
}
