import { api } from "../api/client";
import { BookingCounts, BookingListQuery, CreateBookingInput, OwnerRequest, Paginated, StudentBooking } from "../../types";

type WithCounts<T> = Paginated<T> & { counts: BookingCounts };

export const bookingEndpoints = {
    create: (input: CreateBookingInput) => api.post<{ _id: string; code: string }>("/booking", input),
    mine: (query: BookingListQuery) => api.get<WithCounts<StudentBooking>>("/booking/mine", { ...query }),
    requests: (query: BookingListQuery) => api.get<WithCounts<OwnerRequest>>("/booking/requests", { ...query }),
    approve: (id: string) => api.patch<unknown>(`/booking/${id}/approve`),
    reject: (id: string, reason?: string) => api.patch<unknown>(`/booking/${id}/reject`, reason ? { reason } : {}),
    cancel: (id: string) => api.patch<{ _id: string; status: string }>(`/booking/${id}/cancel`),
};
