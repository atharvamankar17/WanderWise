package com.travelplanner.util;

import com.travelplanner.dto.SelectedAttractionDTO;

import java.util.ArrayList;
import java.util.List;

public class QuadTree {
    private static final int CAPACITY = 4;
    
    private BoundingBox boundary;
    private List<SelectedAttractionDTO> attractions;
    private QuadTree nw, ne, sw, se;
    private boolean divided;

    public QuadTree(BoundingBox boundary) {
        this.boundary = boundary;
        this.attractions = new ArrayList<>();
        this.divided = false;
    }

    public boolean insert(SelectedAttractionDTO attraction) {
        if (!boundary.contains(attraction.getLatitude(), attraction.getLongitude())) {
            return false;
        }

        if (attractions.size() < CAPACITY && !divided) {
            attractions.add(attraction);
            return true;
        }

        if (!divided) {
            subdivide();
        }

        if (nw.insert(attraction)) return true;
        if (ne.insert(attraction)) return true;
        if (sw.insert(attraction)) return true;
        if (se.insert(attraction)) return true;

        return false;
    }

    private void subdivide() {
        double midLat = (boundary.getMinLat() + boundary.getMaxLat()) / 2.0;
        double midLng = (boundary.getMinLng() + boundary.getMaxLng()) / 2.0;

        nw = new QuadTree(new BoundingBox(midLat, boundary.getMaxLat(), boundary.getMinLng(), midLng));
        ne = new QuadTree(new BoundingBox(midLat, boundary.getMaxLat(), midLng, boundary.getMaxLng()));
        sw = new QuadTree(new BoundingBox(boundary.getMinLat(), midLat, boundary.getMinLng(), midLng));
        se = new QuadTree(new BoundingBox(boundary.getMinLat(), midLat, midLng, boundary.getMaxLng()));

        divided = true;

        // Redistribute existing attractions
        for (SelectedAttractionDTO a : attractions) {
            if (nw.insert(a)) continue;
            if (ne.insert(a)) continue;
            if (sw.insert(a)) continue;
            se.insert(a);
        }
        attractions.clear();
    }

    public void queryRadius(double centerLat, double centerLng, double radiusKm, List<SelectedAttractionDTO> found) {
        // Approximate BoundingBox for the radius
        double latDiff = radiusKm / 111.0;
        double lngDiff = radiusKm / (111.0 * Math.cos(Math.toRadians(centerLat)));
        
        BoundingBox range = new BoundingBox(
            centerLat - latDiff, centerLat + latDiff,
            centerLng - lngDiff, centerLng + lngDiff
        );

        if (!boundary.intersects(range)) {
            return;
        }

        if (!divided) {
            for (SelectedAttractionDTO a : attractions) {
                double dist = DistanceCalculator.calculateDistance(centerLat, centerLng, a.getLatitude(), a.getLongitude());
                if (dist <= radiusKm) {
                    found.add(a);
                }
            }
        } else {
            nw.queryRadius(centerLat, centerLng, radiusKm, found);
            ne.queryRadius(centerLat, centerLng, radiusKm, found);
            sw.queryRadius(centerLat, centerLng, radiusKm, found);
            se.queryRadius(centerLat, centerLng, radiusKm, found);
        }
    }
}
