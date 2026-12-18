import { useQuery } from "../../../hooks/useQuery";
import { occupancyEndpoints } from "../../../services/endpoints";

export const useOccupancy = (propertyId: string) => useQuery(async () => (await occupancyEndpoints.property(propertyId)).data, [propertyId]);
