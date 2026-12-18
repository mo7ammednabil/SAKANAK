import { PropertyDetails } from "../../../types";
import { Pill } from "../../../components/ui";
import { humanize, money } from "../../../utils/format";
import { universityLabel } from "../../../utils/universities";

export function PropertyInfo({ property: p }: { property: PropertyDetails }) {
    return (
        <>
            <div className="card space-y-1">
                <div className="flex justify-between items-start gap-2">
                    <div><b className="text-2xl">{money(p.price)}</b> /mo</div>
                    <Pill status={p.isVerified ? "approved" : "pending"} label={p.isVerified ? "Verified" : "Not verified"} />
                </div>
                <h1 className="text-xl font-semibold">{p.title}</h1>
                <p className="text-slate-500 text-sm">
                    {p.address ?? `${[p.area, p.city].filter(Boolean).join(", ")} — exact address after approval`}
                </p>
                <p className="text-xs text-slate-500">
                    {humanize(p.type)} • {p.bedrooms} bedrooms • {p.bathrooms} bathrooms • {p.bedsAvailable}/{p.bedsTotal} beds available
                    {p.distanceMinutes !== null && ` • ${p.distanceMinutes} min to ${p.university ? universityLabel(p.university) : "campus"}`}
                    {p.genderPolicy !== "any" && ` • ${humanize(p.genderPolicy)} only`}
                </p>
                {p.description && <p className="pt-2 text-sm">{p.description}</p>}
            </div>
            <div className="card space-y-2">
                <b>Amenities</b>
                <div className="flex gap-2 flex-wrap">
                    {p.amenities.length ? p.amenities.map((a) => <span key={a} className="bg-lb rounded-full px-3 py-1 text-sm">{humanize(a)}</span>) : <span className="text-sm text-slate-500">Not listed</span>}
                </div>
                {p.houseRules.length > 0 && (
                    <>
                        <b className="block pt-2">House rules</b>
                        <div className="flex gap-2 flex-wrap">
                            {p.houseRules.map((r) => (
                                <span key={r} className="bg-amber text-amber-900 rounded-full px-3 py-1 text-sm">
                                    {humanize(r)}{r === "quietHours" && p.quietHoursFrom ? ` from ${p.quietHoursFrom}` : ""}
                                </span>
                            ))}
                        </div>
                    </>
                )}
            </div>
        </>
    );
}
