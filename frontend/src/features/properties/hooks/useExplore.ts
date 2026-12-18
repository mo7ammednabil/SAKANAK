import { ExploreQuery } from "../../../types";
import { useQuery } from "../../../hooks/useQuery";
import { propertyEndpoints } from "../../../services/endpoints";

export function useExplore(query: ExploreQuery) {
    const key = JSON.stringify(query);
    return useQuery(async (signal) => (await propertyEndpoints.explore(query, signal)).data, [key]);
}
