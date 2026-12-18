import { useState } from "react";
import { useQuery } from "../../../hooks/useQuery";
import { propertyEndpoints } from "../../../services/endpoints";

export function useReviewQueue() {
    const [page, setPage] = useState(1);
    const query = useQuery(async () => (await propertyEndpoints.reviewQueue(page, 8)).data, [page]);
    return { ...query, page, setPage };
}
