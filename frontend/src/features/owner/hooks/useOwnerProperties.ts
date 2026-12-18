import { useState } from "react";
import { PropertyStatus } from "../../../types";
import { useQuery } from "../../../hooks/useQuery";
import { propertyEndpoints } from "../../../services/endpoints";

type Tab = PropertyStatus | "all";

export function useOwnerProperties() {
    const [tab, setTab] = useState<Tab>("all");
    const [page, setPage] = useState(1);
    const query = useQuery(
        async () => (await propertyEndpoints.mine({ ...(tab === "all" ? {} : { status: tab }), page, limit: 6 })).data,
        [tab, page]
    );
    const changeTab = (next: Tab) => {
        setTab(next);
        setPage(1);
    };
    return { ...query, tab, changeTab, page, setPage };
}
