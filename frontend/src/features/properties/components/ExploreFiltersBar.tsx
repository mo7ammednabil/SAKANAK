import { Search } from "lucide-react";
import { AMENITIES, Amenity, PropertySort, PropertyType, UNIVERSITIES, University } from "../../../types";
import { Button } from "../../../components/ui";
import { ExploreFilters } from "../hooks/useExploreFilters";
import { humanize } from "../../../utils/format";
import { universityLabel } from "../../../utils/universities";
import { useT } from "../../../store/LangContext";

interface Props { filters: ExploreFilters; onChange: (patch: Partial<ExploreFilters>) => void; onReset: () => void }

const PRICES = [3000, 4000, 5000, 7000];

export function ExploreFiltersBar({ filters, onChange, onReset }: Props) {
    const { t } = useT();
    const toggleAmenity = (a: Amenity) =>
        onChange({ amenities: filters.amenities.includes(a) ? filters.amenities.filter((x) => x !== a) : [...filters.amenities, a] });

    return (
        <div className="space-y-3">
            <div className="relative">
                <Search className="absolute top-3.5 start-4 text-slate-400" size={18} />
                <input className="inp ps-11" placeholder={`${t("Search")} area, title...`} value={filters.search} onChange={(e) => onChange({ search: e.target.value })} />
            </div>
            <div className="flex gap-2 flex-wrap text-sm">
                <select className="inp w-auto" value={filters.type} onChange={(e) => onChange({ type: e.target.value as PropertyType | "" })}>
                    <option value="">All types</option>
                    <option value="apartment">Apartment</option>
                    <option value="sharedRoom">Shared room</option>
                </select>
                <select className="inp w-auto" value={filters.university} onChange={(e) => onChange({ university: e.target.value as University | "" })}>
                    <option value="">Any university</option>
                    {UNIVERSITIES.map((u) => <option key={u} value={u}>{universityLabel(u)}</option>)}
                </select>
                <select className="inp w-auto" value={filters.maxPrice} onChange={(e) => onChange({ maxPrice: e.target.value ? Number(e.target.value) : "" })}>
                    <option value="">Any price</option>
                    {PRICES.map((p) => <option key={p} value={p}>Under {p.toLocaleString()}</option>)}
                </select>
                <select className="inp w-auto" value={filters.sort} onChange={(e) => onChange({ sort: e.target.value as PropertySort })}>
                    <option value="recommended">Recommended</option>
                    <option value="priceAsc">Price ↑</option>
                    <option value="priceDesc">Price ↓</option>
                    <option value="newest">Newest</option>
                </select>
                <Button variant="secondary" className="py-2" onClick={onReset}>Reset</Button>
            </div>
            <div className="flex gap-2 flex-wrap">
                {AMENITIES.map((a) => (
                    <button key={a} onClick={() => toggleAmenity(a)} className={`text-sm px-3 py-1 rounded-full ${filters.amenities.includes(a) ? "bg-navy text-white" : "bg-lb text-navy"}`}>
                        {humanize(a)}
                    </button>
                ))}
            </div>
        </div>
    );
}
