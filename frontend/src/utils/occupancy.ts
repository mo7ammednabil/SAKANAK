import { BedStatus, BookingStatus } from "../types";

// UI tab groups of the backend: approved also contains movedIn and movedOut
export const bookingGroupOf = (status: BookingStatus): "pending" | "approved" | "rejected" | "cancelled" =>
    status === "movedIn" || status === "movedOut" ? "approved" : status;

export const BOOKING_LABEL: Record<BookingStatus, string> = {
    pending: "Pending",
    approved: "Approved",
    rejected: "Rejected",
    cancelled: "Cancelled",
    movedIn: "Moved in",
    movedOut: "Moved out",
};

export const BED_LABEL: Record<BedStatus, string> = { available: "Available", pending: "Reserved", occupied: "Occupied" };

// the contact (phone / chat) is unlocked only by these statuses (same rule as the backend)
export const contactUnlocked = (status: BookingStatus): boolean => status === "approved" || status === "movedIn";
