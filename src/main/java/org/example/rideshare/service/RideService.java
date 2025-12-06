package org.example.rideshare.service;

import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.exception.NotFoundException;
import org.example.rideshare.model.Ride;
import org.example.rideshare.model.User;
import org.example.rideshare.repository.RideRepository;
import org.example.rideshare.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {

    private final RideRepository rideRepository;
    private final UserRepository userRepository;

    public RideService(RideRepository rideRepository, UserRepository userRepository) {
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
    }

    // ========== HELPERS ==========

    private User getLoggedInUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object principal = auth != null ? auth.getPrincipal() : null;
        if (principal instanceof User) {
            return (User) principal;
        }
        throw new BadRequestException("Invalid authentication");
    }

    private RideResponse mapToResponse(Ride ride) {
        return new RideResponse(
                ride.getId(),
                ride.getUserId(),
                ride.getDriverId(),
                ride.getPickupLocation(),
                ride.getDropLocation(),
                ride.getStatus(),
                ride.getCreatedAt()
        );
    }

    // ========== USER FEATURES ==========

    public RideResponse createRide(CreateRideRequest request) {
        User user = getLoggedInUser();

        if (!"ROLE_USER".equals(user.getRole())) {
            throw new BadRequestException("Only passengers (ROLE_USER) can request rides");
        }

        Ride ride = new Ride();
        ride.setUserId(user.getId());
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setStatus("REQUESTED");
        ride.setCreatedAt(new Date());

        Ride saved = rideRepository.save(ride);
        return mapToResponse(saved);
    }

    public List<RideResponse> getUserRides() {
        User user = getLoggedInUser();
        List<Ride> rides = rideRepository.findByUserId(user.getId());
        return rides.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ========== DRIVER FEATURES ==========

    public List<RideResponse> getPendingRidesForDriver() {
        User driver = getLoggedInUser();
        if (!"ROLE_DRIVER".equals(driver.getRole())) {
            throw new BadRequestException("Only drivers can view pending ride requests");
        }

        List<Ride> rides = rideRepository.findByStatus("REQUESTED");
        return rides.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public RideResponse acceptRide(String rideId) {
        User driver = getLoggedInUser();
        if (!"ROLE_DRIVER".equals(driver.getRole())) {
            throw new BadRequestException("Only drivers can accept rides");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride is not in REQUESTED status");
        }

        ride.setStatus("ACCEPTED");
        ride.setDriverId(driver.getId());
        Ride saved = rideRepository.save(ride);

        return mapToResponse(saved);
    }

    // ========== COMPLETE RIDE (user or driver) ==========

    public RideResponse completeRide(String rideId) {
        User current = getLoggedInUser();

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!"ACCEPTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride must be ACCEPTED to be completed");
        }

        // Anyone with valid JWT (user or driver) can complete; spec says USER/DRIVER
        ride.setStatus("COMPLETED");
        Ride saved = rideRepository.save(ride);

        return mapToResponse(saved);
    }
}
