import { useState } from "react";
import { useQuery } from "../../../hooks/useQuery";
import { bookingEndpoints } from "../../../services/endpoints";

type Tab = "pending" | "approved" | "rejected";

export function useOwnerRequests() {
    const [tab, setTab] = useState<Tab>("pending");
    const [page, setPage] = useState(1);
    const query = useQuery(async () => (await bookingEndpoints.requests({ status: tab, page, limit: 8 })).data, [tab, page]);
    const changeTab = (next: Tab) => {
        setTab(next);
        setPage(1);
    };
    return { ...query, tab, changeTab, page, setPage };
}
