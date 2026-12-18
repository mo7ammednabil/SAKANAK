import { Amenity, BedStatus, GenderPolicy, HouseRule, PropertySort, PropertyStatus, PropertyType, University } from "./enums";

export interface ApproxLocation { lat: number; lng: number }

export interface PropertyCard {
    _id: string;
    title: string;
    type: PropertyType;
    price: number;
    status: PropertyStatus;
    university: University | null;
    area: string | null;
    city: string | null;
    distanceMinutes: number | null;
    bedrooms: number;
    bedsTotal: number;
    bedsAvailable: number;
    amenities: Amenity[];
    cover: string | null;
    isVerified: boolean;
    isNew: boolean;
    isFavorite: boolean;
    approxLocation: ApproxLocation | null;
}

export interface BedOption { _id: string; label: string; price: number; isAvailable: boolean }
export interface RoomOption { _id: string; name: string; label: string | null; beds: BedOption[] }

export interface PropertyDetails {
    _id: string;
    title: string;
    description: string | null;
    type: PropertyType;
    price: number;
    status: PropertyStatus;
    rejectReason: string | null;
    university: University | null;
    area: string | null;
    city: string | null;
    distanceMinutes: number | null;
    genderPolicy: GenderPolicy;
    bathrooms: number;
    bedrooms: number;
    bedsTotal: number;
    bedsAvailable: number;
    amenities: Amenity[];
    houseRules: HouseRule[];
    quietHoursFrom: string | null;
    photos: string[];
    isVerified: boolean;
    isFavorite: boolean;
    rooms: RoomOption[];
    address: string | null;
    location: ApproxLocation | null;
    owner: {
        _id: string;
        fullName: string | null;
        image: string | null;
        isVerified: boolean;
        responseRate: number | null;
        phone: string | null;
    };
}

export interface ExploreQuery {
    search?: string;
    areas?: string[];
    university?: University;
    minPrice?: number;
    maxPrice?: number;
    bedrooms?: number;
    capacity?: number;
    type?: PropertyType;
    amenities?: Amenity[];
    sort?: PropertySort;
    page?: number;
    limit?: number;
}

export interface OwnerSummary {
    summary: { totalListings: number; bedsTotal: number; bedsAvailable: number; estMonthlyRevenue: number };
    counts: { all: number; active: number; underReview: number; draft: number; rejected: number };
}

export interface OwnerDashboard {
    properties: { total: number; active: number };
    beds: { total: number; available: number; pending: number; occupied: number };
    pendingRequests: number;
    occupancyRate: number;
    occupancyTarget: number;
    recentActivity: { type: "booking" | "property"; message: string; createdAt: string }[];
}

export interface CreatePropertyInput { title: string; type: PropertyType; price: number }

export interface UpdatePropertyInput {
    title?: string;
    type?: PropertyType;
    price?: number;
    description?: string;
    university?: University;
    area?: string;
    city?: string;
    distanceMinutes?: number;
    address?: string;
    location?: { lat: number; lng: number };
    genderPolicy?: GenderPolicy;
    bathrooms?: number;
    amenities?: Amenity[];
    houseRules?: HouseRule[];
    quietHoursFrom?: string;
}

export interface ReviewQueueItem {
    _id: string;
    title: string;
    type: PropertyType;
    price: number;
    area?: string;
    city?: string;
    photos: string[];
    bedsTotal: number;
    updatedAt: string;
    owner: { _id: string; fullName: string; email: string; image?: string; verifiedAt?: string } | null;
}

export interface OwnedBed { _id: string; label: string; price: number; status: BedStatus }
export interface NewRoomInput { name: string; label?: string; beds: { price: number; label?: string }[] }
