import { useState } from "react";
import { Link } from "react-router-dom";
import { PropertyCard } from "../../../types";
import { Button, Pill } from "../../../components/ui";
import { PropertyCover } from "../../../components/shared/PropertyCover";
import { ConfirmDialog } from "../../../components/shared/ConfirmDialog";
import { propertyEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";
import { money } from "../../../utils/format";

const STATUS_LABEL: Record<string, string> = { draft: "Draft", underReview: "Under review", active: "Active", rejected: "Rejected", archived: "Archived" };

export function OwnerPropertyCard({ property: p, onChanged }: { property: PropertyCard; onChanged: () => void }) {
    const [confirm, setConfirm] = useState(false);
    const remove = useMutation(propertyEndpoints.remove, "Property removed");
    const editable = p.status !== "underReview";

    const doRemove = async () => {
        if (await remove.run(p._id)) {
            setConfirm(false);
            onChanged();
        }
    };

    return (
        <div className="card p-0 overflow-hidden">
            <PropertyCover photo={p.cover} alt={p.title} className="h-40 w-full object-cover" />
            <div className="p-4 space-y-2">
                <div className="flex justify-between gap-2">
                    <b className="truncate">{p.title}</b>
                    <b className="shrink-0">{money(p.price)}</b>
                </div>
                <div className="flex justify-between items-center text-sm text-slate-500">
                    <span>{p.bedsAvailable} of {p.bedsTotal} beds available</span>
                    <Pill status={p.status} label={STATUS_LABEL[p.status] ?? p.status} />
                </div>
                <div className="flex gap-2">
                    {editable && <Link className="btn2 flex-1 py-2" to={`/owner/properties/${p._id}/edit`}>{p.status === "draft" || p.status === "rejected" ? "Continue" : "Edit"}</Link>}
                    {p.status === "active" && <Link className="btn2 flex-1 py-2" to={`/owner/properties/${p._id}`}>Occupancy</Link>}
                    <Button variant="danger" className="py-2" onClick={() => setConfirm(true)}>Delete</Button>
                </div>
            </div>
            <ConfirmDialog open={confirm} title="Delete this property?" text="Properties with pending or active bookings cannot be deleted." confirmLabel="Delete" loading={remove.loading} onConfirm={doRemove} onClose={() => setConfirm(false)} />
        </div>
    );
}
