import { OccupancyView } from "../../../types";
import { ProgressBar } from "../../../components/ui";

export function OccupancySummary({ view }: { view: OccupancyView }) {
    const s = view.summary;
    return (
        <div className="card bg-navy text-white space-y-2">
            <div>{view.property.title}</div>
            <div className="text-2xl font-bold">{s.occupied} / {s.total} Beds</div>
            <div className="text-sm text-mint">{s.available} available • {s.pending} reserved • {s.occupancyRate}% occupied</div>
            <div className="bg-white/20 rounded-full"><ProgressBar value={s.occupancyRate} /></div>
        </div>
    );
}
