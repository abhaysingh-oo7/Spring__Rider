package com.abhay.demo.service;

import com.abhay.demo.dto.CreateRideRequest;
import com.abhay.demo.exception.BadRequestException;
import com.abhay.demo.exception.NotFoundException;
import com.abhay.demo.model.Ride;
import com.abhay.demo.model.User;
import com.abhay.demo.repository.RideRepository;
import com.abhay.demo.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Date;
import java.time.ZoneOffset;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class RideService {

    private final RideRepository rideRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;


    public RideService(RideRepository rideRepository, UserRepository userRepository, MongoTemplate mongoTemplate) {
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("Current user not found"));
    }

    public Ride createRide(CreateRideRequest request) {
        // Get the logged-in passenger
        User user = getCurrentUser();

        if (!"ROLE_USER".equals(user.getRole())) {
            throw new BadRequestException("Only passengers can request rides");
        }

        Ride ride = new Ride();
        ride.setUserId(user.getId());
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setStatus("REQUESTED");
        ride.setCreatedAt(new Date());

        // NEW FIELDS (for assignment 2)

        // 1. passenger username
        ride.setPassengerUsername(user.getUsername());

        // 2. Generate random distance between 2 km – 15 km
        double distance = 2 + Math.random() * 13;
        distance = Math.round(distance * 10.0) / 10.0;  // round to 1 decimal
        ride.setDistanceKm(distance);

        // 3. Fare = distance × 20
        double fare = distance * 20;
        fare = Math.round(fare * 10.0) / 10.0;
        ride.setFare(fare);

        return rideRepository.save(ride);
    }
    public List<Ride> filterByDistance(double min, double max) {
        Criteria criteria = Criteria.where("distanceKm").gte(min).lte(max);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }


    public List<Ride> getUserRides() {
        User user = getCurrentUser();
        return rideRepository.findByUserId(user.getId());
    }

    public List<Ride> getPendingRidesForDriver() {
        User driver = getCurrentUser();
        if (!"ROLE_DRIVER".equals(driver.getRole())) {
            throw new BadRequestException("Only drivers can view pending rides");
        }
        return rideRepository.findByStatus("REQUESTED");
    }

    @Transactional
    public Ride acceptRide(String rideId) {
        User driver = getCurrentUser();
        if (!"ROLE_DRIVER".equals(driver.getRole())) {
            throw new BadRequestException("Only drivers can accept rides");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride must be in REQUESTED status");
        }

        // set driver id and username
        ride.setDriverId(driver.getId());
        ride.setDriverUsername(driver.getUsername());

        // ensure passengerUsername exists (in case older rides)
        if (ride.getPassengerUsername() == null || ride.getPassengerUsername().isEmpty()) {
            // try to get passenger username from userId
            if (ride.getUserId() != null) {
                userRepository.findById(ride.getUserId())
                        .ifPresent(u -> ride.setPassengerUsername(u.getUsername()));
            }
        }

        // if distance or fare missing, populate with defaults
        if (ride.getDistanceKm() == null) {
            double distance = 2 + Math.random() * 13;
            distance = roundOneDecimal(distance);
            ride.setDistanceKm(distance);
        }

        if (ride.getFare() == null) {
            double fare = ride.getDistanceKm() * 20;
            fare = roundOneDecimal(fare);
            ride.setFare(fare);
        }

        ride.setStatus("ACCEPTED");
        return rideRepository.save(ride);
    }

    public Ride completeRide(String rideId) {
        User current = getCurrentUser();

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!"ACCEPTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride must be ACCEPTED to complete");
        }

        // Only passenger or assigned driver can complete
        if (!current.getId().equals(ride.getUserId()) &&
                !current.getId().equals(ride.getDriverId())) {
            throw new BadRequestException("You are not part of this ride");
        }

        // Ensure passengerUsername/driverUsername exist for analytics
        if (ride.getPassengerUsername() == null || ride.getPassengerUsername().isEmpty()) {
            if (ride.getUserId() != null) {
                userRepository.findById(ride.getUserId())
                        .ifPresent(u -> ride.setPassengerUsername(u.getUsername()));
            }
        }
        if (ride.getDriverUsername() == null || ride.getDriverUsername().isEmpty()) {
            if (ride.getDriverId() != null) {
                userRepository.findById(ride.getDriverId())
                        .ifPresent(u -> ride.setDriverUsername(u.getUsername()));
            }
        }

        // If fare missing but distance present, compute it
        if (ride.getFare() == null && ride.getDistanceKm() != null) {
            double fare = ride.getDistanceKm() * 20;
            ride.setFare(roundOneDecimal(fare));
        }

        ride.setStatus("COMPLETED");
        return rideRepository.save(ride);
    }
    public List<Ride> searchRidesByPickupOrDrop(String text) {
        if (text == null || text.trim().isEmpty()) {
            return rideRepository.findAll();
        }
        String regex = ".*" + Pattern.quote(text.trim()) + ".*";
        Criteria c1 = Criteria.where("pickupLocation").regex(regex, "i");
        Criteria c2 = Criteria.where("dropLocation").regex(regex, "i");
        Query q = new Query(new Criteria().orOperator(c1, c2));
        return mongoTemplate.find(q, Ride.class, "rides");
    }
    public List<Ride> filterByDateRange(Date start, Date end) {
        Criteria criteria = Criteria.where("createdAt").gte(start).lte(end);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }
    public List<Ride> sortRidesByFare(String order) {
        Sort.Direction dir = "asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Query q = new Query().with(Sort.by(dir, "fare"));
        return mongoTemplate.find(q, Ride.class);
    }


    public List<Ride> getRidesForUserByStatus(String userId, String status) {
        Criteria criteria = Criteria
                .where("userId").is(userId)
                .and("status").is(status);

        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> getDriverActiveRides(String driverId) {
        Criteria criteria = Criteria.where("driverId").is(driverId)
                .and("status").is("ACCEPTED");

        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }



    public List<Ride> filterByStatusAndKeyword(String status, String search) {
        Criteria statusCriteria = Criteria.where("status").is(status);
        Criteria searchCriteria = new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(search, "i"),
                Criteria.where("dropLocation").regex(search, "i")
        );

        Criteria combined = new Criteria().andOperator(statusCriteria, searchCriteria);
        Query query = new Query(combined);
        return mongoTemplate.find(query, Ride.class);
    }






    public List<Ride> advancedSearch(
            String search,
            String status,
            String sort,
            String order,
            int page,
            int size
    ) {
        Query query = new Query();

        // 1️⃣ Keyword search (pickup OR drop)
        if (search != null && !search.trim().isEmpty()) {
            String regex = ".*" + Pattern.quote(search.trim()) + ".*";
            Criteria pickup = Criteria.where("pickupLocation").regex(regex, "i");
            Criteria drop = Criteria.where("dropLocation").regex(regex, "i");
            query.addCriteria(new Criteria().orOperator(pickup, drop));
        }

        // 2️⃣ Status filter
        if (status != null && !status.trim().isEmpty()) {
            query.addCriteria(Criteria.where("status").is(status));
        }

        // 3️⃣ Sorting
        Sort.Direction direction =
                order.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        query.with(Sort.by(direction, sort));

        // 4️⃣ Pagination
        query.skip((long) page * size);
        query.limit(size);

        return mongoTemplate.find(query, Ride.class);
    }


//                          api 13 -- rides BY Date
public List<Ride> ridesByDate(LocalDate date) {

    LocalDateTime start = date.atStartOfDay();
    LocalDateTime end = date.atTime(23, 59, 59);

    Criteria c = Criteria.where("createdAt")
            .gte(start)
            .lte(end);

    Query q = new Query(c);
    return mongoTemplate.find(q, Ride.class);
}










    /** helper - rounds to 1 decimal */
    private double roundOneDecimal(double val) {
        BigDecimal bd = BigDecimal.valueOf(val);
        bd = bd.setScale(1, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

}
