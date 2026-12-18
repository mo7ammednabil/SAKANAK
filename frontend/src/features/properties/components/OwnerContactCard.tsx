import { Lock, Phone } from "lucide-react";
import { PropertyDetails } from "../../../types";
import { Avatar } from "../../../components/ui";

// the phone is null until the owner approves the student (backend rule)
export function OwnerContactCard({ property }: { property: PropertyDetails }) {
    const { owner } = property;
    return (
        <div className="card space-y-3">
            <div className="flex items-center gap-3">
                <Avatar name={owner.fullName ?? "Owner"} image={owner.image} />
                <div>
                    <div className="font-medium">{owner.fullName ?? "Owner"}{owner.isVerified && <span className="ms-2 text-xs bg-mint text-teal px-2 py-0.5 rounded-full">Verified</span>}</div>
                    <div className="text-xs text-slate-500">{owner.responseRate !== null ? `${owner.responseRate}% response rate` : "New host"}</div>
                </div>
            </div>
            {owner.phone ? (
                <div className="flex gap-2">
                    <a href={`tel:${owner.phone}`} className="btn w-full"><Phone size={16} /> {owner.phone}</a>
                </div>
            ) : (
                <p className="flex gap-2 items-center text-sm text-slate-600"><Lock size={16} /> Phone number & exact address unlock after booking approval.</p>
            )}
        </div>
    );
}
