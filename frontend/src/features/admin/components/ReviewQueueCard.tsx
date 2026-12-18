import { useState } from "react";
import { ReviewQueueItem } from "../../../types";
import { Button, Modal, Textarea } from "../../../components/ui";
import { PropertyCover } from "../../../components/shared/PropertyCover";
import { propertyEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";
import { humanize, money, timeAgo } from "../../../utils/format";

export function ReviewQueueCard({ item, onDone }: { item: ReviewQueueItem; onDone: () => void }) {
    const [rejecting, setRejecting] = useState(false);
    const [reason, setReason] = useState("");
    const approve = useMutation(() => propertyEndpoints.review(item._id, "approve"), "Property approved");
    const reject = useMutation(() => propertyEndpoints.review(item._id, "reject", reason.trim()), "Property rejected");

    const doReject = async () => {
        if (reason.trim().length < 5) return;
        if (await reject.run()) {
            setRejecting(false);
            onDone();
        }
    };

    return (
        <div className="card space-y-3">
            <div className="flex gap-3">
                <PropertyCover photo={item.photos[0]} alt={item.title} className="w-28 h-24 object-cover rounded-xl" />
                <div className="min-w-0 space-y-1">
                    <b className="block truncate">{item.title}</b>
                    <div className="text-sm text-slate-500">{humanize(item.type)} • {money(item.price)} • {item.bedsTotal} beds • {item.photos.length} photos</div>
                    <div className="text-sm text-slate-500">{[item.area, item.city].filter(Boolean).join(", ")}</div>
                    <div className="text-xs text-slate-500">Owner: {item.owner?.fullName ?? "?"} ({item.owner?.email}) • updated {timeAgo(item.updatedAt)}</div>
                </div>
            </div>
            <div className="flex gap-2">
                <Button variant="danger" className="flex-1" onClick={() => setRejecting(true)}>Reject</Button>
                <Button className="flex-1" loading={approve.loading} onClick={async () => (await approve.run()) && onDone()}>Approve</Button>
            </div>
            <Modal open={rejecting} onClose={() => setRejecting(false)} title="Reject this listing">
                <Textarea placeholder="Reason for the owner (required, 5+ characters)" value={reason} maxLength={500} onChange={(e) => setReason(e.target.value)} />
                <Button variant="danger" className="w-full" loading={reject.loading} disabled={reason.trim().length < 5} onClick={doReject}>Reject</Button>
            </Modal>
        </div>
    );
}
