import { RoomOption } from "../../../types";
import { money } from "../../../utils/format";

interface Props { rooms: RoomOption[]; value: string; onChange: (bedId: string) => void }

export function BedPicker({ rooms, value, onChange }: Props) {
    return (
        <div className="card space-y-3">
            <b>Select a bed to book</b>
            {rooms.map((room) => (
                <div key={room._id} className="space-y-2">
                    <div className="text-sm font-medium text-slate-600">{room.name}{room.label ? ` • ${room.label}` : ""}</div>
                    {room.beds.map((bed) => (
                        <button
                            key={bed._id}
                            disabled={!bed.isAvailable}
                            onClick={() => onChange(bed._id)}
                            className={`w-full flex justify-between p-3 rounded-xl text-start disabled:opacity-50 ${value === bed._id ? "bg-sel" : "bg-lb"}`}
                        >
                            <span>Bed {bed.label}</span>
                            <span>{bed.isAvailable ? money(bed.price) : "Taken"}</span>
                        </button>
                    ))}
                </div>
            ))}
        </div>
    );
}
