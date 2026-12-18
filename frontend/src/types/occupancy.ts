import { BedStatus, PropertyStatus } from "./enums";

export interface OccupancyBed {
    _id: string;
    label: string;
    price: number;
    status: BedStatus;
    tenant: { _id: string; fullName: string; image: string | null } | null;
    booking: { _id: string; code: string; moveInDate: string; durationMonths: number } | null;
}

export interface OccupancyRoom {
    _id: string;
    name: string;
    label: string | null;
    summary: { total: number; occupied: number };
    beds: OccupancyBed[];
}

export interface OccupancyView {
    property: { _id: string; title: string; address: string | null; status: PropertyStatus };
    summary: { total: number; occupied: number; pending: number; available: number; occupancyRate: number };
    rooms: OccupancyRoom[];
}
