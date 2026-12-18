import { api, requestBlob } from "../api/client";
import { OccupancyView } from "../../types";

export const occupancyEndpoints = {
    property: (propertyId: string) => api.get<OccupancyView>(`/occupancy/property/${propertyId}`),
    moveIn: (bedId: string) => api.patch<unknown>(`/occupancy/beds/${bedId}/move-in`),
    moveOut: (bedId: string) => api.patch<unknown>(`/occupancy/beds/${bedId}/move-out`),
    exportCsv: (propertyId: string) => requestBlob(`/occupancy/property/${propertyId}/export`),
};
