import { OccupancyRoom } from "../../../types";
import { BedRow } from "./BedRow";

interface Props { room: OccupancyRoom; onChanged: () => void }

export function RoomBeds({ room, ...rest }: Props) {
    return (
        <div className="space-y-2">
            <div className="flex justify-between">
                <b>{room.name}{room.label ? ` • ${room.label}` : ""}</b>
                <span className="text-sm text-slate-500">{room.summary.occupied}/{room.summary.total} occupied</span>
            </div>
            {room.beds.map((bed) => <BedRow key={bed._id} bed={bed} {...rest} />)}
        </div>
    );
}
