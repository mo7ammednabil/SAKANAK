import { useState } from "react";
import { BookingFilter } from "../../../types";
import { useQuery } from "../../../hooks/useQuery";
import { bookingEndpoints } from "../../../services/endpoints";

export function useMyBookings() {
    const [status, setStatus] = useState<BookingFilter | undefined>(undefined);
    const [page, setPage] = useState(1);
    const query = useQuery(async () => (await bookingEndpoints.mine({ ...(status ? { status } : {}), page, limit: 8 })).data, [status, page]);
    const changeStatus = (next: BookingFilter | undefined) => {
        setStatus(next);
        setPage(1);
    };
    return { ...query, status, changeStatus, page, setPage };
}
