import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Button } from "../../../components/ui";
import { DURATIONS } from "../../../types";
import { bookingEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";
import { todayISO } from "../../../utils/format";

interface Props { bedId: string; onSent?: () => void }

type Duration = (typeof DURATIONS)[number];

export function BookingRequestForm({ bedId, onSent }: Props) {
    const navigate = useNavigate();
    const [date, setDate] = useState(todayISO());
    const [months, setMonths] = useState<Duration>(9);
    const { run, loading } = useMutation(bookingEndpoints.create, "Request sent to the owner");

    const send = async () => {
        const result = await run({ bedId, moveInDate: date, durationMonths: months });
        if (result) {
            onSent?.();
            navigate("/student/bookings");
        }
    };

    return (
        <div className="card flex gap-2 flex-wrap items-center">
            <input type="date" className="inp w-auto" min={todayISO()} value={date} onChange={(e) => setDate(e.target.value)} />
            <select className="inp w-auto" value={months} onChange={(e) => setMonths(Number(e.target.value) as Duration)}>
                {DURATIONS.map((m) => <option key={m} value={m}>{m} months</option>)}
            </select>
            <Button className="flex-1" disabled={!bedId || !date} loading={loading} onClick={send}>Send Booking Request</Button>
        </div>
    );
}
