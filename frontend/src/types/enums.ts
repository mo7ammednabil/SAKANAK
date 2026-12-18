// every value here mirrors an enum of the backend (common/utils/enum/*)
export type Role = "student" | "owner" | "admin";
export type Language = "en" | "ar";
export type Gender = "male" | "female";
export type GenderPolicy = "male" | "female" | "any";
// the same values as UniversityEnum of the backend
export const UNIVERSITIES = ["du_nuba", "du_coll", "du_nati", "cairo_univ", "ain_shams", "alex_univ", "mansoura_univ", "tanta_univ", "zagazig_univ", "assiut_univ", "menoufia_univ", "benha_univ", "helwan_univ", "suez_canal", "minia_univ", "fayoum_univ", "beni_suef", "sohag_univ", "aswan_univ", "port_said", "suez_univ", "damietta_univ", "kafr_el_sheikh", "sadat_city", "matrouh_univ", "new_valley", "luxor_univ", "south_valley", "arish_univ", "other"] as const;
export type University = (typeof UNIVERSITIES)[number];
export type PropertyType = "apartment" | "sharedRoom";
export type PropertyStatus = "draft" | "underReview" | "active" | "rejected" | "archived";
export type BedStatus = "available" | "pending" | "occupied";
export type BookingStatus = "pending" | "approved" | "rejected" | "cancelled" | "movedIn" | "movedOut";
export type BookingFilter = "pending" | "approved" | "rejected" | "cancelled";
export type Amenity = "wifi" | "ac" | "washingMachine" | "desk" | "kitchen" | "heater";
export type HouseRule = "noSmoking" | "quietHours" | "universityId" | "noPets";
export type PropertySort = "recommended" | "priceAsc" | "priceDesc" | "newest";
export type NotificationType = "booking" | "roommate" | "message" | "property" | "system";
export type NotificationFilter = "all" | "unread" | "booking" | "roommate";

export const AMENITIES: Amenity[] = ["wifi", "ac", "washingMachine", "desk", "kitchen", "heater"];
export const HOUSE_RULES: HouseRule[] = ["noSmoking", "quietHours", "universityId", "noPets"];
export const DURATIONS = [3, 6, 9, 12] as const;
