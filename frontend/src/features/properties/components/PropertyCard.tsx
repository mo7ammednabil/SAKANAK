import { Link } from "react-router-dom";
import { MapPin } from "lucide-react";
import { PropertyCard as Card } from "../../../types";
import { PropertyCover } from "../../../components/shared/PropertyCover";
import { Pill } from "../../../components/ui";
import { FavoriteButton } from "./FavoriteButton";
import { humanize, money } from "../../../utils/format";

interface Props { property: Card; to: string; showFavorite?: boolean; onFavoriteChange?: (id: string, isFavorite: boolean) => void }

export function PropertyCard({ property: p, to, showFavorite = true, onFavoriteChange }: Props) {
    const available = p.bedsAvailable > 0;
    return (
        <div className="card p-0 overflow-hidden">
            <div className="relative">
                <PropertyCover photo={p.cover} alt={p.title} />
                {showFavorite && <FavoriteButton propertyId={p._id} initial={p.isFavorite} onChange={(v) => onFavoriteChange?.(p._id, v)} />}
                <div className="absolute top-3 start-3 flex gap-1">
                    {p.isVerified && <span className="text-xs bg-mint text-teal px-2 py-1 rounded-full">Verified</span>}
                    {p.isNew && <span className="text-xs bg-amber text-amber-900 px-2 py-1 rounded-full">New</span>}
                </div>
            </div>
            <Link to={to} className="block p-4 space-y-1">
                <div className="flex justify-between items-start gap-2">
                    <b className="text-lg">{money(p.price)}<small className="font-normal text-slate-500"> /mo</small></b>
                    <Pill status={available ? "available" : "occupied"} label={available ? `${p.bedsAvailable} beds left` : "Full"} />
                </div>
                <div className="font-medium">{p.title}</div>
                <div className="text-sm text-slate-500 flex items-center gap-1">
                    <MapPin size={14} /> {[p.area, p.city].filter(Boolean).join(", ") || "Location after approval"}
                    {p.distanceMinutes !== null && ` • ${p.distanceMinutes} min`}
                </div>
                <div className="text-xs text-slate-500">{humanize(p.type)} • {p.bedrooms} bedrooms • {p.amenities.map(humanize).join(" • ")}</div>
            </Link>
        </div>
    );
}
