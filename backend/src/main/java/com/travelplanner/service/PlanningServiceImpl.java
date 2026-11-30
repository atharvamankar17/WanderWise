package com.travelplanner.service;

import com.travelplanner.dto.HotelDTO;
import com.travelplanner.dto.ItineraryDayDTO;
import com.travelplanner.dto.ItineraryResponse;
import com.travelplanner.dto.PlanRequest;
import com.travelplanner.dto.SelectedAttractionDTO;
import com.travelplanner.util.BoundingBox;
import com.travelplanner.util.DistanceCalculator;
import com.travelplanner.util.QuadTree;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PlanningServiceImpl implements PlanningService {

    @Override
    public ItineraryResponse generateItinerary(PlanRequest request) {
        if (request.getDays() <= 0) {
            throw new IllegalArgumentException("Days must be greater than 0");
        }
        if (request.getAttractions() == null || request.getAttractions().isEmpty()) {
            throw new IllegalArgumentException("Attractions list cannot be empty");
        }

        List<SelectedAttractionDTO> attractions = new ArrayList<>(request.getAttractions());
        int targetDays = request.getDays();
        int totalAttractions = attractions.size();

        // Refine coordinates with canonical ground truth to eliminate LLM hallucinations
        for (SelectedAttractionDTO a : attractions) {
            double[] canonical = com.travelplanner.util.LocationRegistry.getCanonicalCoordinates(a.getName());
            if (canonical != null) {
                a.setLatitude(canonical[0]);
                a.setLongitude(canonical[1]);
            }
        }

        if (request.getHotel() == null) {
            double[] centroid = getCentroid(attractions);
            HotelDTO defaultHotel = new HotelDTO(
                "Central Stay, " + (request.getDestination() != null ? request.getDestination() : "City"),
                centroid[0],
                centroid[1],
                2500.0
            );
            defaultHotel.setDistance(0.0);
            request.setHotel(defaultHotel);
        }

        double hotelLat = request.getHotel().getLatitude();
        double hotelLng = request.getHotel().getLongitude();

        // 1. Build QuadTree (Unit 5 ADS: Multidimensional Spatial Data Structure)
        BoundingBox bounds = new BoundingBox(-90, 90, -180, 180);
        QuadTree qt = new QuadTree(bounds);
        for (SelectedAttractionDTO a : attractions) {
            qt.insert(a);
        }

        // 2. Compute balanced capacity limits per day
        // E.g. 10 attractions for 3 days -> maxPerDay = 4, minPerDay = 3 (4 + 3 + 3 = 10)
        int maxPerDay = (int) Math.ceil((double) totalAttractions / targetDays);
        int minPerDay = totalAttractions / targetDays;

        // 3. Form K balanced spatial clusters
        List<List<SelectedAttractionDTO>> clusters = createBalancedSpatialClusters(attractions, targetDays, maxPerDay, minPerDay);

        // 4. Sort days chronologically: start Day 1 with the cluster closest to hotel
        clusters.sort(Comparator.comparingDouble(c -> {
            if (c.isEmpty()) return Double.MAX_VALUE;
            double[] cent = getCentroid(c);
            return DistanceCalculator.calculateDistance(hotelLat, hotelLng, cent[0], cent[1]);
        }));

        // 5. Order attractions within each day using Greedy TSP (Min-Heap / PriorityQueue - Unit 2 ADS)
        List<ItineraryDayDTO> itineraryDays = new ArrayList<>();
        for (int i = 0; i < targetDays; i++) {
            List<SelectedAttractionDTO> daily = i < clusters.size() ? clusters.get(i) : new ArrayList<>();
            List<SelectedAttractionDTO> orderedDaily = new ArrayList<>();

            if (!daily.isEmpty()) {
                // Pick the attraction closest to hotel as the starting point for the day
                SelectedAttractionDTO current = daily.stream().min(Comparator.comparingDouble(a -> 
                    DistanceCalculator.calculateDistance(hotelLat, hotelLng, a.getLatitude(), a.getLongitude())
                )).orElse(daily.get(0));

                orderedDaily.add(current);
                daily.remove(current);

                // Use Min-Heap (PriorityQueue) to greedily pick the nearest next attraction
                while (!daily.isEmpty()) {
                    final SelectedAttractionDTO prev = current;
                    PriorityQueue<SelectedAttractionDTO> pq = new PriorityQueue<>(
                        Comparator.comparingDouble(a -> DistanceCalculator.calculateDistance(
                            prev.getLatitude(), prev.getLongitude(), a.getLatitude(), a.getLongitude()
                        ))
                    );
                    pq.addAll(daily);
                    current = pq.poll();
                    orderedDaily.add(current);
                    daily.remove(current);
                }
            }
            itineraryDays.add(new ItineraryDayDTO(i + 1, orderedDaily));
        }

        return new ItineraryResponse(request.getHotel(), itineraryDays);
    }

    private List<List<SelectedAttractionDTO>> createBalancedSpatialClusters(
            List<SelectedAttractionDTO> attractions, int k, int maxPerDay, int minPerDay) {

        List<List<SelectedAttractionDTO>> clusters = new ArrayList<>();
        if (attractions.isEmpty() || k <= 0) return clusters;

        if (k == 1) {
            clusters.add(new ArrayList<>(attractions));
            return clusters;
        }

        // If attractions <= k, give 1 attraction to each day
        if (attractions.size() <= k) {
            for (SelectedAttractionDTO a : attractions) {
                List<SelectedAttractionDTO> single = new ArrayList<>();
                single.add(a);
                clusters.add(single);
            }
            while (clusters.size() < k) {
                clusters.add(new ArrayList<>());
            }
            return clusters;
        }

        // Initialize K geographic seeds using Farthest-First Traversal across the attractions
        List<SelectedAttractionDTO> seeds = new ArrayList<>();
        seeds.add(attractions.get(0));

        while (seeds.size() < k) {
            SelectedAttractionDTO bestCandidate = null;
            double maxMinDist = -1;

            for (SelectedAttractionDTO a : attractions) {
                if (seeds.contains(a)) continue;
                double minDistToSeeds = Double.MAX_VALUE;
                for (SelectedAttractionDTO s : seeds) {
                    double d = DistanceCalculator.calculateDistance(a.getLatitude(), a.getLongitude(), s.getLatitude(), s.getLongitude());
                    if (d < minDistToSeeds) {
                        minDistToSeeds = d;
                    }
                }
                if (minDistToSeeds > maxMinDist) {
                    maxMinDist = minDistToSeeds;
                    bestCandidate = a;
                }
            }

            if (bestCandidate != null) {
                seeds.add(bestCandidate);
            } else {
                break;
            }
        }

        // Maintain centroids for each of the K clusters
        double[][] centroids = new double[k][2];
        for (int i = 0; i < k; i++) {
            if (i < seeds.size()) {
                centroids[i][0] = seeds.get(i).getLatitude();
                centroids[i][1] = seeds.get(i).getLongitude();
            } else {
                centroids[i][0] = seeds.get(0).getLatitude();
                centroids[i][1] = seeds.get(0).getLongitude();
            }
            clusters.add(new ArrayList<>());
        }

        // Iterative spatial assignment with capacity balancing
        for (int iter = 0; iter < 10; iter++) {
            for (List<SelectedAttractionDTO> c : clusters) {
                c.clear();
            }

            // Assign each attraction to its nearest cluster centroid
            for (SelectedAttractionDTO a : attractions) {
                int bestCluster = 0;
                double bestDist = Double.MAX_VALUE;
                for (int j = 0; j < k; j++) {
                    double d = DistanceCalculator.calculateDistance(a.getLatitude(), a.getLongitude(), centroids[j][0], centroids[j][1]);
                    if (d < bestDist) {
                        bestDist = d;
                        bestCluster = j;
                    }
                }
                clusters.get(bestCluster).add(a);
            }

            // Balance cluster sizes so no cluster exceeds maxPerDay and none is below minPerDay
            balanceClusters(clusters, centroids, maxPerDay, minPerDay);

            // Recompute centroids for next iteration
            for (int j = 0; j < k; j++) {
                if (!clusters.get(j).isEmpty()) {
                    double[] c = getCentroid(clusters.get(j));
                    centroids[j][0] = c[0];
                    centroids[j][1] = c[1];
                }
            }
        }

        return clusters;
    }

    private void balanceClusters(List<List<SelectedAttractionDTO>> clusters, double[][] centroids, int maxPerDay, int minPerDay) {
        int k = clusters.size();

        // 1. Relieve oversized clusters (> maxPerDay) using Minimum Distortion Delta
        boolean changed = true;
        int maxPasses = 50;
        while (changed && maxPasses-- > 0) {
            changed = false;
            for (int i = 0; i < k; i++) {
                if (clusters.get(i).size() > maxPerDay) {
                    SelectedAttractionDTO bestItem = null;
                    int targetCluster = -1;
                    double minDelta = Double.MAX_VALUE;

                    for (SelectedAttractionDTO a : clusters.get(i)) {
                        double currentDist = DistanceCalculator.calculateDistance(a.getLatitude(), a.getLongitude(), centroids[i][0], centroids[i][1]);
                        for (int j = 0; j < k; j++) {
                            if (i == j || clusters.get(j).size() >= maxPerDay) continue;
                            double newDist = DistanceCalculator.calculateDistance(a.getLatitude(), a.getLongitude(), centroids[j][0], centroids[j][1]);
                            double delta = newDist - currentDist;
                            if (delta < minDelta) {
                                minDelta = delta;
                                bestItem = a;
                                targetCluster = j;
                            }
                        }
                    }

                    if (bestItem != null && targetCluster != -1) {
                        clusters.get(i).remove(bestItem);
                        clusters.get(targetCluster).add(bestItem);
                        changed = true;
                    }
                }
            }
        }

        // 2. Boost undersized clusters (< minPerDay) using Minimum Distortion Delta
        maxPasses = 50;
        changed = true;
        while (changed && maxPasses-- > 0) {
            changed = false;
            for (int i = 0; i < k; i++) {
                if (clusters.get(i).size() < minPerDay) {
                    SelectedAttractionDTO bestItem = null;
                    int sourceCluster = -1;
                    double minDelta = Double.MAX_VALUE;

                    for (int j = 0; j < k; j++) {
                        if (i == j || clusters.get(j).size() <= minPerDay) continue;
                        for (SelectedAttractionDTO a : clusters.get(j)) {
                            double currentDist = DistanceCalculator.calculateDistance(a.getLatitude(), a.getLongitude(), centroids[j][0], centroids[j][1]);
                            double newDist = DistanceCalculator.calculateDistance(a.getLatitude(), a.getLongitude(), centroids[i][0], centroids[i][1]);
                            double delta = newDist - currentDist;
                            if (delta < minDelta) {
                                minDelta = delta;
                                bestItem = a;
                                sourceCluster = j;
                            }
                        }
                    }

                    if (bestItem != null && sourceCluster != -1) {
                        clusters.get(sourceCluster).remove(bestItem);
                        clusters.get(i).add(bestItem);
                        changed = true;
                    }
                }
            }
        }
    }

    private double[] getCentroid(List<SelectedAttractionDTO> cluster) {
        if (cluster.isEmpty()) return new double[]{0, 0};
        double sumLat = 0, sumLng = 0;
        for (SelectedAttractionDTO a : cluster) {
            sumLat += a.getLatitude();
            sumLng += a.getLongitude();
        }
        return new double[]{sumLat / cluster.size(), sumLng / cluster.size()};
    }
}
