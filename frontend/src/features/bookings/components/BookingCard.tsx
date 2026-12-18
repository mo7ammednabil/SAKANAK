import { useState } from "react";
import { Lock, Phone } from "lucide-react";
import { StudentBooking } from "../../../types";
import { Pill } from "../../../components/ui";
import { PropertyCover } from "../../../components/shared/PropertyCover";
import { ConfirmDialog } from "../../../components/shared/ConfirmDialog";
import { Button } from "../../../components/ui";
import { bookingEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";
import { BOOKING_LABEL, contactUnlocked } from "../../../utils/occupancy";
import { formatDate, money } from "../../../utils/format";

export function BookingCard({ booking: b, onChanged }: { booking: StudentBooking; onChanged: () => void }) {
    const [confirm, setConfirm] = useState(false);
    const { run, loading } = useMutation(bookingEndpoints.cancel, "Booking cancelled");
    const unlocked = contactUnlocked(b.status);
    const cancellable = b.status === "pending" || b.status === "approved";

    const cancel = async () => {
        if (await run(b._id)) {
            setConfirm(false);
            onChanged();
        }
    };

    return (
        <div className="card space-y-3">
            <div className="flex justify-between items-center">
                <Pill status={b.status} label={BOOKING_LABEL[b.status]} />
                <span className="text-sm text-slate-500">#{b.code}</span>
            </div>
            <div className="flex gap-3">
                <PropertyCover photo={b.property?.cover} alt={b.property?.title ?? "Property"} className="w-24 h-20 object-cover rounded-xl" />
                <div className="min-w-0">
                    <b className="block truncate">{b.property?.title ?? "Removed property"}</b>
                    <div className="text-sm text-slate-500">
                        {b.bed ? `${b.bed.roomName ? `${b.bed.roomName} • ` : ""}Bed ${b.bed.label}` : ""}
                    </div>
                    <div className="text-sm">{money(b.pricePerMonth)} /mo</div>
                </div>
            </div>
            <div className="bg-lb rounded-xl p-2 text-sm">Move-in {formatDate(b.moveInDate)} • {b.durationMonths} months</div>
            {b.status === "rejected" && b.rejectReason && <p className="text-sm text-red-700">Reason: {b.rejectReason}</p>}

            {unlocked && b.owner && (
                <div className="flex gap-2">
                    {b.owner.phone && <a href={`tel:${b.owner.phone}`} className="btn w-full"><Phone size={16} /> Call Owner</a>}
                </div>
            )}
            {b.status === "pending" && <p className="text-sm flex gap-1 items-center text-slate-600"><Lock size={14} /> Contact locked until the owner approves</p>}
            {cancellable && <Button variant="danger" className="py-2 w-full" onClick={() => setConfirm(true)}>Cancel request</Button>}

            <ConfirmDialog open={confirm} title="Cancel this booking?" text="The bed will be released and the owner will be notified." confirmLabel="Yes, cancel" loading={loading} onConfirm={cancel} onClose={() => setConfirm(false)} />
        </div>
    );
}
