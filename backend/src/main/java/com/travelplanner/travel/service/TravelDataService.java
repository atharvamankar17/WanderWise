package com.travelplanner.travel.service;

import com.travelplanner.travel.dto.FlightDTO;
import com.travelplanner.travel.dto.TrainDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Generates realistic mock travel data for flights and trains.
 * This is the PRIMARY data source. The architecture allows plugging
 * in real API integrations later without changing the service interface.
 */
@Service
public class TravelDataService {

    private final Random random = new Random();

    // --- Airline and Train master data ---
    private static final String[] AIRLINES = {"IndiGo", "Air India", "Vistara"};
    private static final String[] AIRLINE_CODES = {"6E", "AI", "UK"};

    private static final String[] TRAIN_NAMES = {
            "Rajdhani Express", "Shatabdi Express", "Duronto Express"
    };
    private static final String[] TRAIN_NUMBERS = {"12951", "12009", "12263"};

    // Realistic departure hours for flights (6 AM to 9 PM)
    private static final int[] FLIGHT_DEPARTURE_HOURS = {6, 8, 10, 12, 14, 16, 18, 21};

    // Realistic departure hours for trains (5 AM to 11 PM)
    private static final int[] TRAIN_DEPARTURE_HOURS = {5, 7, 11, 15, 17, 20, 23};

    /**
     * Generates a list of mock flight options for the given route.
     * Each airline gets multiple flights with randomized but realistic timings and prices.
     *
     * @param source      departure city
     * @param destination arrival city
     * @return list of FlightDTO objects
     */
    public List<FlightDTO> generateFlights(String source, String destination) {
        List<FlightDTO> flights = new ArrayList<>();

        for (int i = 0; i < AIRLINES.length; i++) {
            // Each airline offers 2 flights on this route
            for (int slot = 0; slot < 2; slot++) {
                int depHourIdx = (i * 2 + slot) % FLIGHT_DEPARTURE_HOURS.length;
                int depHour = FLIGHT_DEPARTURE_HOURS[depHourIdx];

                // Flight duration: 1.5 to 3.5 hours (realistic for domestic India)
                double duration = 1.5 + (random.nextDouble() * 2.0);
                duration = Math.round(duration * 10.0) / 10.0; // round to 1 decimal

                int arrHour = depHour + (int) duration;
                int arrMinute = (int) ((duration - (int) duration) * 60);

                String departureTime = String.format("%02d:%02d", depHour, random.nextInt(4) * 15);
                String arrivalTime = String.format("%02d:%02d", arrHour % 24, arrMinute);

                // Pricing: base price varies by airline class + randomization
                double basePrice = switch (i) {
                    case 0 -> 3500 + random.nextInt(2000);  // IndiGo  (budget)
                    case 1 -> 4500 + random.nextInt(2500);  // Air India (mid)
                    case 2 -> 5500 + random.nextInt(3000);  // Vistara  (premium)
                    default -> 4000 + random.nextInt(2000);
                };

                String flightNumber = AIRLINE_CODES[i] + "-" + (100 + random.nextInt(900));

                FlightDTO flight = new FlightDTO();
                flight.setAirline(AIRLINES[i] + " (" + flightNumber + ")");
                flight.setDepartureTime(departureTime);
                flight.setArrivalTime(arrivalTime);
                flight.setDuration(duration);
                flight.setPrice(basePrice);
                flight.setSource(source);
                flight.setDestination(destination);
                flight.setScore(0); // will be set by ranking service

                flights.add(flight);
            }
        }

        return flights;
    }

    /**
     * Generates a list of mock train options for the given route.
     * Each train type gets a realistic schedule with randomized pricing.
     *
     * @param source      departure station city
     * @param destination arrival station city
     * @return list of TrainDTO objects
     */
    public List<TrainDTO> generateTrains(String source, String destination) {
        List<TrainDTO> trains = new ArrayList<>();

        for (int i = 0; i < TRAIN_NAMES.length; i++) {
            // Each train type runs 2 services on this route
            for (int slot = 0; slot < 2; slot++) {
                int depHourIdx = (i * 2 + slot) % TRAIN_DEPARTURE_HOURS.length;
                int depHour = TRAIN_DEPARTURE_HOURS[depHourIdx];

                // Train duration: 6 to 18 hours (realistic for intercity India)
                double duration = 6.0 + (random.nextDouble() * 12.0);
                duration = Math.round(duration * 10.0) / 10.0;

                int arrHour = (depHour + (int) duration) % 24;
                int arrMinute = (int) ((duration - (int) duration) * 60);

                String departureTime = String.format("%02d:%02d", depHour, random.nextInt(4) * 15);
                String arrivalTime = String.format("%02d:%02d", arrHour, arrMinute);

                // Pricing: trains are cheaper than flights
                double basePrice = switch (i) {
                    case 0 -> 1800 + random.nextInt(1200);  // Rajdhani  (premium train)
                    case 1 -> 1200 + random.nextInt(800);   // Shatabdi  (mid)
                    case 2 -> 1500 + random.nextInt(1000);  // Duronto   (express)
                    default -> 1000 + random.nextInt(800);
                };

                String trainId = TRAIN_NUMBERS[i] + (slot == 0 ? "" : "A");

                TrainDTO train = new TrainDTO();
                train.setTrainName(TRAIN_NAMES[i] + " (" + trainId + ")");
                train.setDepartureTime(departureTime);
                train.setArrivalTime(arrivalTime);
                train.setDuration(duration);
                train.setPrice(basePrice);
                train.setSource(source);
                train.setDestination(destination);
                train.setScore(0); // will be set by ranking service

                trains.add(train);
            }
        }

        return trains;
    }
}
