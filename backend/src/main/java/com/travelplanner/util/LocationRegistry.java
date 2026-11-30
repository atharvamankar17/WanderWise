package com.travelplanner.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Ground-truth canonical geocoding registry for major tourist destinations.
 * Eliminates LLM coordinate hallucinations by matching landmark names
 * against verified GPS coordinates.
 */
public class LocationRegistry {

    private static final Map<String, double[]> KNOWN_LOCATIONS = new HashMap<>();
    private static final Map<String, String> KNOWN_IMAGES = new HashMap<>();

    static {
        // --- GOA CANONICAL LANDMARKS & EXACT REAL-WORLD PHOTOS ---
        addLandmark("fort aguada", 15.4989, 73.7686, "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/ad/Fort_aguada.jpg/960px-Fort_aguada.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("baga beach", 15.5553, 73.7517, "https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?auto=format&fit=crop&w=800&q=80");
        addLandmark("calangute beach", 15.5434, 73.7554, "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/81/Sunset_at_Calangute.jpg/960px-Sunset_at_Calangute.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("basilica of bom jesus", 15.5009, 73.9116, "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/9e/Front_Elevation_of_Basilica_of_Bom_Jesus.jpg/960px-Front_Elevation_of_Basilica_of_Bom_Jesus.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("dudhsagar falls", 15.3144, 74.3143, "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0b/Doodhsagar_Fall.jpg/960px-Doodhsagar_Fall.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("dudhsagar", 15.3144, 74.3143, "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0b/Doodhsagar_Fall.jpg/960px-Doodhsagar_Fall.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("anjuna flea market", 15.5828, 73.7438, "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/cf/Anjuna_Beach%2C_Goa%2C_India%2C_Legendary_Curlies_beach_shack.jpg/960px-Anjuna_Beach%2C_Goa%2C_India%2C_Legendary_Curlies_beach_shack.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("anjuna beach", 15.5828, 73.7438, "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/cf/Anjuna_Beach%2C_Goa%2C_India%2C_Legendary_Curlies_beach_shack.jpg/960px-Anjuna_Beach%2C_Goa%2C_India%2C_Legendary_Curlies_beach_shack.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("chapora fort", 15.6058, 73.7380, "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/35/Fort_Chapora_26012016.jpg/960px-Fort_Chapora_26012016.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("palolem beach", 15.0150, 74.0250, "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/9c/Palolem_Beach%2C_South_Goa.jpg/960px-Palolem_Beach%2C_South_Goa.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("se cathedral", 15.5038, 73.9125, "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/2a/Se_Cathedral_from_Rua_Direita.jpg/960px-Se_Cathedral_from_Rua_Direita.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("colva beach", 15.2793, 73.9221, "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80");
        addLandmark("panjim city center", 15.4989, 73.8278, "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d9/Panaji_City.JPG/960px-Panaji_City.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("panjim", 15.4989, 73.8278, "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d9/Panaji_City.JPG/960px-Panaji_City.JPG?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("miramar beach", 15.4862, 73.8078, "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/bb/Miramar_24022016.jpg/960px-Miramar_24022016.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("dona paula viewpoint", 15.4529, 73.8052, "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/db/Fishing_Boats_anchored_at_Dona_Paula_%2C_Goa.jpg/960px-Fishing_Boats_anchored_at_Dona_Paula_%2C_Goa.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("dona paula", 15.4529, 73.8052, "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/db/Fishing_Boats_anchored_at_Dona_Paula_%2C_Goa.jpg/960px-Fishing_Boats_anchored_at_Dona_Paula_%2C_Goa.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");

        // --- PUNE CANONICAL LANDMARKS ---
        addLandmark("shaniwar wada", 18.5196, 73.8553, "https://images.unsplash.com/photo-1609137144822-4467d0187428?auto=format&fit=crop&w=800&q=80");
        addLandmark("shaniwarwada", 18.5196, 73.8553, "https://images.unsplash.com/photo-1609137144822-4467d0187428?auto=format&fit=crop&w=800&q=80");
        addLandmark("rajiv gandhi zoological park", 18.4485, 73.8588, "https://images.unsplash.com/photo-1534567153574-2b12153a87f0?auto=format&fit=crop&w=800&q=80");
        addLandmark("rajiv gandhi zoo", 18.4485, 73.8588, "https://images.unsplash.com/photo-1534567153574-2b12153a87f0?auto=format&fit=crop&w=800&q=80");
        addLandmark("katraj zoo", 18.4485, 73.8588, "https://images.unsplash.com/photo-1534567153574-2b12153a87f0?auto=format&fit=crop&w=800&q=80");
        addLandmark("katraj snake park", 18.4485, 73.8588, "https://images.unsplash.com/photo-1534567153574-2b12153a87f0?auto=format&fit=crop&w=800&q=80");
        addLandmark("dagaduseth", 18.5165, 73.8561, "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=800&q=80");
        addLandmark("dagdusheth", 18.5165, 73.8561, "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=800&q=80");
        addLandmark("dagaduseth halwai ganpati temple", 18.5165, 73.8561, "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=800&q=80");
        addLandmark("lal mahal", 18.5186, 73.8569, "https://images.unsplash.com/photo-1599661046827-dacff0c0f09a?auto=format&fit=crop&w=800&q=80");
        addLandmark("raja dinkar kelkar", 18.5108, 73.8543, "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?auto=format&fit=crop&w=800&q=80");
        addLandmark("kelkar museum", 18.5108, 73.8543, "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?auto=format&fit=crop&w=800&q=80");
        addLandmark("sarasbaug", 18.5009, 73.8530, "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80");
        addLandmark("saras baug", 18.5009, 73.8530, "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80");
        addLandmark("parvati hill", 18.4965, 73.8475, "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80");
        addLandmark("parvati temple", 18.4965, 73.8475, "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=800&q=80");
        addLandmark("aga khan palace", 18.5523, 73.9015, "https://images.unsplash.com/photo-1599661046827-dacff0c0f09a?auto=format&fit=crop&w=800&q=80");
        addLandmark("sinhagad fort", 18.3663, 73.7559, "https://images.unsplash.com/photo-1621252179027-94459d278660?auto=format&fit=crop&w=800&q=80");
        addLandmark("sinhagad", 18.3663, 73.7559, "https://images.unsplash.com/photo-1621252179027-94459d278660?auto=format&fit=crop&w=800&q=80");
        addLandmark("chaturshringi temple", 18.5388, 73.8285, "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=800&q=80");
        addLandmark("chaturshringi", 18.5388, 73.8285, "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=800&q=80");
        addLandmark("vetal tekdi", 18.5255, 73.8180, "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80");
        addLandmark("vetal hill", 18.5255, 73.8180, "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80");
        addLandmark("pataleshwar cave temple", 18.5273, 73.8517, "https://images.unsplash.com/photo-1603816245457-36e395722429?auto=format&fit=crop&w=800&q=80");
        addLandmark("pataleshwar", 18.5273, 73.8517, "https://images.unsplash.com/photo-1603816245457-36e395722429?auto=format&fit=crop&w=800&q=80");
        addLandmark("khadakwasla dam", 18.4357, 73.7656, "https://images.unsplash.com/photo-1432405972618-c60b0225b8f9?auto=format&fit=crop&w=800&q=80");

        // --- MUMBAI CANONICAL LANDMARKS ---
        addLandmark("gateway of india", 18.9220, 72.8347, "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/3a/Mumbai_03-2016_30_Gateway_of_India.jpg/960px-Mumbai_03-2016_30_Gateway_of_India.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("marine drive", 18.9432, 72.8230, "https://images.unsplash.com/photo-1567157577867-05ccb1388e66?auto=format&fit=crop&w=800&q=80");
        addLandmark("elephanta caves", 18.9633, 72.9315, "https://images.unsplash.com/photo-1603816245457-36e395722429?auto=format&fit=crop&w=800&q=80");
        addLandmark("elephanta", 18.9633, 72.9315, "https://images.unsplash.com/photo-1603816245457-36e395722429?auto=format&fit=crop&w=800&q=80");
        addLandmark("csmt", 18.9401, 72.8354, "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?auto=format&fit=crop&w=800&q=80");
        addLandmark("juhu beach", 19.0988, 72.8264, "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80");
        addLandmark("siddhivinayak temple", 19.0170, 72.8302, "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=800&q=80");
        addLandmark("bandra-worli sea link", 19.0368, 72.8172, "https://images.unsplash.com/photo-1567157577867-05ccb1388e66?auto=format&fit=crop&w=800&q=80");

        // --- DELHI CANONICAL LANDMARKS ---
        addLandmark("india gate", 28.6129, 77.2295, "https://images.unsplash.com/photo-1587474260584-136574528ed5?auto=format&fit=crop&w=800&q=80");
        addLandmark("red fort", 28.6562, 77.2410, "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/2a/Delhi_fort.jpg/960px-Delhi_fort.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("qutub minar", 28.5245, 77.1855, "https://images.unsplash.com/photo-1564507592333-c60657eea523?auto=format&fit=crop&w=800&q=80");
        addLandmark("lotus temple", 28.5535, 77.2588, "https://images.unsplash.com/photo-1583394838336-acd977736f90?auto=format&fit=crop&w=800&q=80");
        addLandmark("humayun's tomb", 28.5933, 77.2507, "https://images.unsplash.com/photo-1599661046827-dacff0c0f09a?auto=format&fit=crop&w=800&q=80");
        addLandmark("akshardham temple", 28.6127, 77.2773, "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=800&q=80");
        addLandmark("chandni chowk", 28.6506, 77.2303, "https://images.unsplash.com/photo-1533900298318-6b8da08a523e?auto=format&fit=crop&w=800&q=80");

        // --- JAIPUR CANONICAL LANDMARKS ---
        addLandmark("hawa mahal", 26.9239, 75.8267, "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/41/East_facade_Hawa_Mahal_Jaipur_from_ground_level_%28July_2022%29_-_img_01.jpg/960px-East_facade_Hawa_Mahal_Jaipur_from_ground_level_%28July_2022%29_-_img_01.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail");
        addLandmark("amber palace", 26.9855, 75.8513, "https://images.unsplash.com/photo-1599661046827-dacff0c0f09a?auto=format&fit=crop&w=800&q=80");
        addLandmark("amer fort", 26.9855, 75.8513, "https://images.unsplash.com/photo-1599661046827-dacff0c0f09a?auto=format&fit=crop&w=800&q=80");
        addLandmark("city palace", 26.9258, 75.8237, "https://images.unsplash.com/photo-1585123334904-845d60e97b29?auto=format&fit=crop&w=800&q=80");
        addLandmark("jantar mantar", 26.9248, 75.8246, "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?auto=format&fit=crop&w=800&q=80");
        addLandmark("jal mahal", 26.9656, 75.8457, "https://images.unsplash.com/photo-1575089776834-8be34696ffb9?auto=format&fit=crop&w=800&q=80");
        addLandmark("nahargarh fort", 26.9373, 75.8156, "https://images.unsplash.com/photo-1602216056096-3b40cc0c9944?auto=format&fit=crop&w=800&q=80");
    }

    private static void addLandmark(String key, double lat, double lng, String imageUrl) {
        String k = key.toLowerCase().trim();
        KNOWN_LOCATIONS.put(k, new double[]{lat, lng});
        if (imageUrl != null) {
            KNOWN_IMAGES.put(k, imageUrl);
        }
    }

    private static void addLocation(String key, double lat, double lng) {
        addLandmark(key, lat, lng, null);
    }

    /**
     * Checks if a canonical landmark matches the given name.
     * Returns [latitude, longitude] if verified, or null if unknown.
     */
    public static double[] getCanonicalCoordinates(String attractionName) {
        if (attractionName == null) return null;
        String name = attractionName.toLowerCase().trim();

        // Exact match
        if (KNOWN_LOCATIONS.containsKey(name)) {
            return KNOWN_LOCATIONS.get(name);
        }

        // Substring / keyword matching
        for (Map.Entry<String, double[]> entry : KNOWN_LOCATIONS.entrySet()) {
            if (name.contains(entry.getKey()) || entry.getKey().contains(name)) {
                return entry.getValue();
            }
        }

        return null;
    }

    /**
     * Resolves a verified landmark photo URL from known attractions or provides
     * a smart contextual category image based on landmark name keywords.
     */
    public static String getLandmarkImageUrl(String attractionName, String destination) {
        if (attractionName == null) attractionName = "";
        String name = attractionName.toLowerCase().trim();

        // 1. Direct registry lookup
        if (KNOWN_IMAGES.containsKey(name)) {
            return KNOWN_IMAGES.get(name);
        }

        // Substring match
        for (Map.Entry<String, String> entry : KNOWN_IMAGES.entrySet()) {
            if (name.contains(entry.getKey()) || entry.getKey().contains(name)) {
                return entry.getValue();
            }
        }

        // 2. Keyword-based contextual travel photo resolution
        if (name.contains("beach") || name.contains("coast") || name.contains("cove")) {
            return "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80";
        }
        if (name.contains("fort") || name.contains("palace") || name.contains("castle") || name.contains("mahal")) {
            return "https://images.unsplash.com/photo-1599661046827-dacff0c0f09a?auto=format&fit=crop&w=800&q=80";
        }
        if (name.contains("church") || name.contains("basilica") || name.contains("cathedral") || name.contains("temple") || name.contains("mandir") || name.contains("dargah") || name.contains("mosque")) {
            return "https://images.unsplash.com/photo-1548013146-72479768bada?auto=format&fit=crop&w=800&q=80";
        }
        if (name.contains("market") || name.contains("bazaar") || name.contains("flea") || name.contains("street") || name.contains("mall")) {
            return "https://images.unsplash.com/photo-1533900298318-6b8da08a523e?auto=format&fit=crop&w=800&q=80";
        }
        if (name.contains("fall") || name.contains("water") || name.contains("lake") || name.contains("river") || name.contains("dam")) {
            return "https://images.unsplash.com/photo-1432405972618-c60b0225b8f9?auto=format&fit=crop&w=800&q=80";
        }
        if (name.contains("hill") || name.contains("mountain") || name.contains("tekdi") || name.contains("view") || name.contains("point") || name.contains("park") || name.contains("garden") || name.contains("zoo")) {
            return "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80";
        }

        // 3. Destination based scenic fallbacks
        if (destination != null) {
            String dest = destination.toLowerCase().trim();
            if (dest.contains("goa")) {
                return "https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?auto=format&fit=crop&w=800&q=80";
            }
            if (dest.contains("jaipur") || dest.contains("rajasthan") || dest.contains("udaipur")) {
                return "https://images.unsplash.com/photo-1609949279531-cf48d64bed89?auto=format&fit=crop&w=800&q=80";
            }
            if (dest.contains("mumbai")) {
                return "https://images.unsplash.com/photo-1570168007204-dfb528c6958f?auto=format&fit=crop&w=800&q=80";
            }
            if (dest.contains("delhi")) {
                return "https://images.unsplash.com/photo-1587474260584-136574528ed5?auto=format&fit=crop&w=800&q=80";
            }
            if (dest.contains("pune")) {
                return "https://images.unsplash.com/photo-1609137144822-4467d0187428?auto=format&fit=crop&w=800&q=80";
            }
        }

        // Default travel scenery
        return "https://images.unsplash.com/photo-1488646953014-85cb44e25828?auto=format&fit=crop&w=800&q=80";
    }
}
