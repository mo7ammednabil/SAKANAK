import { useMemo, useState } from "react";
import { Amenity, ExploreQuery, PropertySort, PropertyType, University } from "../../../types";
import { useDebounce } from "../../../hooks/useDebounce";

export interface ExploreFilters {
    search: string;
    type: PropertyType | "";
    university: University | "";
    maxPrice: number | "";
    amenities: Amenity[];
    sort: PropertySort;
    page: number;
}

const INITIAL: ExploreFilters = { search: "", type: "", university: "", maxPrice: "", amenities: [], sort: "recommended", page: 1 };

// holds the filter state and builds the exact query the backend validates (empty values are removed)
export function useExploreFilters(limit = 9) {
    const [filters, setFilters] = useState<ExploreFilters>(INITIAL);
    const debouncedSearch = useDebounce(filters.search);

    const update = (patch: Partial<ExploreFilters>) => setFilters((prev) => ({ ...prev, ...patch, page: patch.page ?? 1 }));
    const reset = () => setFilters(INITIAL);

    const query = useMemo<ExploreQuery>(() => {
        const q: ExploreQuery = { sort: filters.sort, page: filters.page, limit };
        if (debouncedSearch.trim()) q.search = debouncedSearch.trim();
        if (filters.type) q.type = filters.type;
        if (filters.university) q.university = filters.university;
        if (filters.maxPrice !== "") q.maxPrice = filters.maxPrice;
        if (filters.amenities.length) q.amenities = filters.amenities;
        return q;
    }, [debouncedSearch, filters.type, filters.university, filters.maxPrice, filters.amenities, filters.sort, filters.page, limit]);

    return { filters, update, reset, query };
}
