import { BookingFilter, BookingStatus } from "./enums";

export interface BookingCounts { all: number; pending: number; approved: number; rejected: number; cancelled?: number }

export interface StudentBooking {
    _id: string;
    code: string;
    status: BookingStatus;
    moveInDate: string;
    durationMonths: number;
    pricePerMonth: number;
    rejectReason: string | null;
    createdAt: string;
    property: { _id: string; title: string; type: string; cover: string | null; area: string | null; city: string | null } | null;
    bed: { _id: string; label: string; roomName: string | null } | null;
    owner: { _id: string; fullName: string; image: string | null; phone: string | null } | null;
}

export interface OwnerRequest {
    _id: string;
    code: string;
    status: BookingStatus;
    moveInDate: string;
    durationMonths: number;
    pricePerMonth: number;
    rejectReason: string | null;
    createdAt: string;
    student: { _id: string; fullName: string; image: string | null; university: string | null; faculty: string | null; isVerified: boolean } | null;
    property: { _id: string; title: string } | null;
    bed: { _id: string; label: string } | null;
}

export interface CreateBookingInput { bedId: string; moveInDate: string; durationMonths: 3 | 6 | 9 | 12 }
export interface BookingListQuery { status?: BookingFilter; page?: number; limit?: number }
