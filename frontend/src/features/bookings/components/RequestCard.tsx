import { useState } from "react";
import { Link } from "react-router-dom";
import { BadgeCheck } from "lucide-react";
import { OwnerRequest } from "../../../types";
import { Avatar, Button, Pill } from "../../../components/ui";
import { bookingEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";
import { BOOKING_LABEL } from "../../../utils/occupancy";
import { formatDate, money } from "../../../utils/format";
import { universityLabel } from "../../../utils/universities";
import { RejectModal } from "./RejectModal";

export function RequestCard({ request: r, onChanged }: { request: OwnerRequest; onChanged: () => void }) {
    const [rejecting, setRejecting] = useState(false);
    const approve = useMutation(bookingEndpoints.approve, "Request approved");
    const reject = useMutation(bookingEndpoints.reject, "Request rejected");

    const doApprove = async () => {
        if (await approve.run(r._id)) onChanged();
    };
    const doReject = async (reason: string) => {
        if (await reject.run(r._id, reason || undefined)) {
            setRejecting(false);
            onChanged();
        }
    };

    return (
        <div className="card space-y-3">
            <div className="flex items-center gap-3">
                <Avatar name={r.student?.fullName ?? "Student"} image={r.student?.image} />
                <div className="flex-1 min-w-0">
                    <b className="flex items-center gap-1">{r.student?.fullName ?? "Student"}{r.student?.isVerified && <BadgeCheck size={14} className="text-teal" />}</b>
                    <div className="text-xs text-slate-500">{[universityLabel(r.student?.university), r.student?.faculty].filter(Boolean).join(" • ") || "Profile incomplete"}</div>
                </div>
                <Pill status={r.status} label={BOOKING_LABEL[r.status]} />
            </div>
            <div className="bg-lb rounded-xl p-2 text-sm">
                {r.property?.title} • Bed {r.bed?.label} • {money(r.pricePerMonth)}/mo<br />
                Move-in {formatDate(r.moveInDate)} • {r.durationMonths} months • #{r.code}
            </div>
            {r.rejectReason && <p className="text-sm text-red-700">Reason: {r.rejectReason}</p>}

            {r.status === "pending" && (
                <div className="flex gap-2">
                    <Button variant="danger" className="flex-1" onClick={() => setRejecting(true)}>Reject</Button>
                    <Button className="flex-1" loading={approve.loading} onClick={doApprove}>Accept</Button>
                </div>
            )}
            {(r.status === "approved" || r.status === "movedIn" || r.status === "movedOut") && (
                <div className="flex gap-2 flex-wrap">
                    {r.property && <Link className="btn2 flex-1" to={`/owner/properties/${r.property._id}`}>Manage occupancy</Link>}
                </div>
            )}
            <RejectModal open={rejecting} loading={reject.loading} onClose={() => setRejecting(false)} onSubmit={doReject} />
        </div>
    );
}
