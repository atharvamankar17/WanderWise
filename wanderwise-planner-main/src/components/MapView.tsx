import { useEffect } from "react";
import { MapContainer, Marker, Popup, TileLayer, Polyline, Tooltip, useMap } from "react-leaflet";
import L from "leaflet";
import iconRetina from "leaflet/dist/images/marker-icon-2x.png";
import iconUrl from "leaflet/dist/images/marker-icon.png";
import shadowUrl from "leaflet/dist/images/marker-shadow.png";
import type { Attraction, Hotel } from "@/lib/api";

// Default Leaflet icon fix for Vite
L.Icon.Default.mergeOptions({
  iconRetinaUrl: iconRetina,
  iconUrl,
  shadowUrl,
});

const hotelIcon = new L.DivIcon({
  className: "",
  html: `<div style="background: hsl(199 89% 48%); border: 3px solid white; border-radius: 9999px; width: 28px; height: 28px; box-shadow: 0 4px 12px rgba(0,0,0,0.25); display:flex; align-items:center; justify-content:center; color:white; font-weight:700; font-size: 12px;">H</div>`,
  iconSize: [28, 28],
  iconAnchor: [14, 14],
});

const attractionIcon = new L.DivIcon({
  className: "",
  html: `<div style="background: hsl(0 80% 55%); border: 3px solid white; border-radius: 9999px; width: 24px; height: 24px; box-shadow: 0 4px 12px rgba(0,0,0,0.25); display:flex; align-items:center; justify-content:center; color:white; font-weight:700; font-size: 12px;">A</div>`,
  iconSize: [24, 24],
  iconAnchor: [12, 12],
});

const getCoords = (x: { lat?: number; lng?: number; latitude?: number; longitude?: number }) => {
  const lat = x.lat ?? x.latitude;
  const lng = x.lng ?? x.longitude;
  return typeof lat === "number" && typeof lng === "number" ? ([lat, lng] as [number, number]) : null;
};

const FitBounds = ({ points }: { points: [number, number][] }) => {
  const map = useMap();
  useEffect(() => {
    if (!points.length) return;
    const bounds = L.latLngBounds(points);
    map.fitBounds(bounds, { padding: [40, 40], maxZoom: 14 });
  }, [points, map]);
  return null;
};

const RecenterControl = ({ hotelPos }: { hotelPos: [number, number] | null }) => {
  const map = useMap();
  if (!hotelPos) return null;
  
  return (
    <div className="absolute top-4 right-4 z-[400]">
      <button
        onClick={(e) => {
          e.preventDefault();
          e.stopPropagation();
          map.flyTo(hotelPos, 15, { duration: 1.5 });
        }}
        className="flex items-center gap-2 px-3 py-2 bg-card text-foreground rounded-lg shadow-elevated font-medium text-sm hover:text-primary transition-colors border border-border"
      >
        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <circle cx="12" cy="12" r="10"/><circle cx="12" cy="12" r="3"/>
        </svg>
        Locate Hotel
      </button>
    </div>
  );
};

interface Props {
  hotel: Hotel | null;
  attractions: Attraction[];
  height?: number | string;
}

export const MapView = ({ hotel, attractions, height = 520 }: Props) => {
  const hotelPos = hotel ? getCoords(hotel) : null;
  const attractionPoints = attractions
    .map((a) => ({ a, pos: getCoords(a) }))
    .filter((x): x is { a: Attraction; pos: [number, number] } => !!x.pos);

  const points: [number, number][] = [
    ...(hotelPos ? [hotelPos] : []),
    ...attractionPoints.map((p) => p.pos),
  ];

  const center: [number, number] = hotelPos ?? points[0] ?? [20.5937, 78.9629];

  return (
    <div className="rounded-2xl overflow-hidden shadow-elegant border border-border" style={{ height }}>
      <MapContainer center={center} zoom={12} style={{ height: "100%", width: "100%" }} scrollWheelZoom>
        <TileLayer
          attribution='&copy; OpenStreetMap'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        {attractionPoints.map(({ pos }, i) => {
          if (i === attractionPoints.length - 1) return null;
          const nextPos = attractionPoints[i + 1].pos;
          return (
            <Polyline key={`route-${i}`} positions={[pos, nextPos]} color="hsl(0 80% 55%)" weight={3} dashArray="4, 6" opacity={0.7}>
              <Tooltip direction="top" opacity={0.9} offset={[0, -5]}>
                <span className="font-semibold text-xs text-red-500">{haversine(pos, nextPos).toFixed(1)} km</span>
              </Tooltip>
            </Polyline>
          );
        })}
        {hotelPos && attractionPoints.map(({ pos }, i) => (
          <Polyline key={`line-${i}`} positions={[hotelPos, pos]} color="hsl(199 89% 48%)" weight={2} dashArray="5, 8" opacity={0.4}>
            <Tooltip direction="top" opacity={0.9} offset={[0, -5]}>
              <span className="font-semibold text-xs text-blue-500">{haversine(hotelPos, pos).toFixed(1)} km from Hotel</span>
            </Tooltip>
          </Polyline>
        ))}
        {hotelPos && hotel && (
          <Marker position={hotelPos} icon={hotelIcon}>
            <Popup>
              <div>
                <p className="font-semibold">{hotel.name}</p>
                {hotel.address && <p className="text-xs">{hotel.address}</p>}
              </div>
            </Popup>
          </Marker>
        )}
        {attractionPoints.map(({ a, pos }, i) => (
          <Marker key={`${a.id ?? a.name}-${i}`} position={pos} icon={attractionIcon}>
            <Popup>
              <div className="min-w-[180px]">
                <p className="font-semibold">{a.name}</p>
                {a.description && <p className="text-xs mt-1">{a.description}</p>}
                {hotelPos && (
                  <p className="text-xs mt-2 text-primary font-medium">
                    {haversine(hotelPos, pos).toFixed(2)} km from hotel
                  </p>
                )}
              </div>
            </Popup>
          </Marker>
        ))}
        <FitBounds points={points} />
        <RecenterControl hotelPos={hotelPos} />
      </MapContainer>
    </div>
  );
};

function haversine([lat1, lng1]: [number, number], [lat2, lng2]: [number, number]) {
  const R = 6371;
  const toRad = (d: number) => (d * Math.PI) / 180;
  const dLat = toRad(lat2 - lat1);
  const dLng = toRad(lng2 - lng1);
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
  return 2 * R * Math.asin(Math.sqrt(a));
}
