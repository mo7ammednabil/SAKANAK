import { useState } from "react";
import { Plus, Trash2 } from "lucide-react";
import { PropertyDetails } from "../../../../types";
import { Button, Input } from "../../../../components/ui";
import { propertyEndpoints } from "../../../../services/endpoints";
import { useMutation } from "../../../../hooks/useMutation";
import { money } from "../../../../utils/format";

interface Props { property: PropertyDetails; onChanged: () => void; onNext: () => void }

export function RoomsStep({ property: p, onChanged, onNext }: Props) {
    const [name, setName] = useState("");
    const [prices, setPrices] = useState<number[]>([p.price]);
    const addRoom = useMutation((input: { name: string; beds: { price: number }[] }) => propertyEndpoints.addRoom(p._id, input), "Room added");
    const delRoom = useMutation((roomId: string) => propertyEndpoints.deleteRoom(p._id, roomId), "Room removed");
    const delBed = useMutation((bedId: string) => propertyEndpoints.deleteBed(p._id, bedId), "Bed removed");
    const addBed = useMutation((roomId: string, price: number) => propertyEndpoints.addBed(p._id, roomId, price), "Bed added");

    const submitRoom = async () => {
        if (!name.trim() || prices.some((x) => !Number.isInteger(x) || x < 100)) return;
        if (await addRoom.run({ name: name.trim(), beds: prices.map((price) => ({ price })) })) {
            setName("");
            setPrices([p.price]);
            onChanged();
        }
    };

    return (
        <div className="space-y-4 max-w-xl">
            {!p.rooms.length && <p className="card text-sm text-slate-600">Add at least one room with one bed.</p>}
            {p.rooms.map((room) => (
                <div key={room._id} className="card space-y-2">
                    <div className="flex justify-between items-center">
                        <b>{room.name}{room.label ? ` • ${room.label}` : ""}</b>
                        <Button variant="danger" className="py-1 px-3" loading={delRoom.loading} onClick={async () => (await delRoom.run(room._id)) && onChanged()}><Trash2 size={14} /></Button>
                    </div>
                    {room.beds.map((bed) => (
                        <div key={bed._id} className="flex justify-between items-center bg-lb rounded-xl px-3 py-2 text-sm">
                            <span>Bed {bed.label} • {money(bed.price)}</span>
                            <button aria-label="Delete bed" disabled={delBed.loading} onClick={async () => (await delBed.run(bed._id)) && onChanged()}><Trash2 size={14} /></button>
                        </div>
                    ))}
                    <Button variant="secondary" className="py-2" loading={addBed.loading} onClick={async () => (await addBed.run(room._id, p.price)) && onChanged()}><Plus size={14} /> Add bed ({money(p.price)})</Button>
                </div>
            ))}

            <div className="card space-y-3">
                <b>New room</b>
                <Input placeholder="Room name (e.g. Room 1)" value={name} onChange={(e) => setName(e.target.value)} />
                {prices.map((price, i) => (
                    <div key={i} className="flex gap-2 items-center">
                        <Input type="number" value={price} onChange={(e) => setPrices(prices.map((x, idx) => (idx === i ? Number(e.target.value) : x)))} />
                        {prices.length > 1 && <button aria-label="Remove bed" onClick={() => setPrices(prices.filter((_, idx) => idx !== i))}><Trash2 size={16} /></button>}
                    </div>
                ))}
                {prices.length < 6 && <Button variant="secondary" className="py-2" onClick={() => setPrices([...prices, p.price])}><Plus size={14} /> Add a bed to this room</Button>}
                <Button className="w-full" loading={addRoom.loading} disabled={!name.trim()} onClick={submitRoom}>Save room</Button>
            </div>
            <Button className="w-full" disabled={!p.rooms.length} onClick={onNext}>Continue</Button>
        </div>
    );
}
