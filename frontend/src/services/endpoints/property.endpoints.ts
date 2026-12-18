import { api } from "../api/client";
import {
    CreatePropertyInput,
    ExploreQuery,
    NewRoomInput,
    OwnerDashboard,
    OwnerSummary,
    Paginated,
    PropertyCard,
    PropertyDetails,
    PropertyStatus,
    ReviewQueueItem,
    UpdatePropertyInput,
} from "../../types";

type Mine = OwnerSummary & Paginated<PropertyCard>;

export const propertyEndpoints = {
    // student
    explore: (query: ExploreQuery, signal?: AbortSignal) => api.get<Paginated<PropertyCard>>("/property/explore", { ...query }, signal),
    recommended: (limit = 4) => api.get<PropertyCard[]>("/property/recommended", { limit }),
    recent: (limit = 6) => api.get<PropertyCard[]>("/property/recent", { limit }),
    details: (id: string) => api.get<PropertyDetails>(`/property/${id}`),

    // owner
    mine: (query: { status?: PropertyStatus; page?: number; limit?: number }) => api.get<Mine>("/property/mine", { ...query }),
    dashboard: () => api.get<OwnerDashboard>("/property/dashboard"),
    create: (input: CreatePropertyInput) => api.post<{ _id: string }>("/property", input),
    update: (id: string, input: UpdatePropertyInput) => api.patch<PropertyDetails>(`/property/${id}`, input),
    remove: (id: string) => api.delete<null>(`/property/${id}`),
    submit: (id: string) => api.patch<{ _id: string; status: PropertyStatus }>(`/property/${id}/submit`),
    addRoom: (id: string, input: NewRoomInput) => api.post<unknown>(`/property/${id}/rooms`, input),
    deleteRoom: (id: string, roomId: string) => api.delete<unknown>(`/property/${id}/rooms/${roomId}`),
    addBed: (id: string, roomId: string, price: number) => api.post<unknown>(`/property/${id}/rooms/${roomId}/beds`, { price }),
    updateBed: (id: string, bedId: string, price: number) => api.patch<unknown>(`/property/${id}/beds/${bedId}`, { price }),
    deleteBed: (id: string, bedId: string) => api.delete<unknown>(`/property/${id}/beds/${bedId}`),
    uploadPhotos: (id: string, files: File[]) => {
        const form = new FormData();
        files.forEach((file) => form.append("attachment", file));
        return api.upload<string[]>(`/property/${id}/photos`, form);
    },
    deletePhotos: (id: string, keys: string[]) => api.delete<string[]>(`/property/${id}/photos`, { keys }),

    // admin
    reviewQueue: (page = 1, limit = 10) => api.get<Paginated<ReviewQueueItem>>("/property/review-queue", { page, limit }),
    review: (id: string, decision: "approve" | "reject", reason?: string) =>
        api.patch<{ _id: string; status: PropertyStatus }>(`/property/${id}/review`, { decision, ...(reason ? { reason } : {}) }),
};
