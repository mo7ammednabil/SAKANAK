import { api } from "../api/client";
import { Paginated, PropertyCard } from "../../types";

export const favoriteEndpoints = {
    list: (page = 1, limit = 12) => api.get<Paginated<PropertyCard>>("/favorite", { page, limit }),
    add: (propertyId: string) => api.post<{ propertyId: string; isFavorite: boolean }>(`/favorite/${propertyId}`),
    remove: (propertyId: string) => api.delete<{ propertyId: string; isFavorite: boolean }>(`/favorite/${propertyId}`),
};
