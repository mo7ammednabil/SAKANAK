import { useState } from "react";
import { University } from "../../../types";
import { useQuery } from "../../../hooks/useQuery";
import { communityEndpoints } from "../../../services/endpoints";

export function useGroups(search: string, university: University | "") {
    const [page, setPage] = useState(1);
    const query = useQuery(
        async () => (await communityEndpoints.list({ ...(search ? { search } : {}), ...(university ? { university } : {}), page, limit: 8 })).data,
        [search, university, page]
    );
    return { ...query, page, setPage };
}

export const useGroup = (id: string) => useQuery(async () => (await communityEndpoints.get(id)).data, [id]);
