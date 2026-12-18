import { useNavigate } from "react-router-dom";
import { CheckCircle2, Circle } from "lucide-react";
import { PropertyDetails } from "../../../../types";
import { Button } from "../../../../components/ui";
import { propertyEndpoints } from "../../../../services/endpoints";
import { useMutation } from "../../../../hooks/useMutation";
import { MIN_PHOTOS } from "./PhotosStep";

// the same checks as PropertyService.submit of the backend, so the owner sees what is missing first
export const checklistOf = (p: PropertyDetails): { label: string; done: boolean }[] => [
    { label: "University", done: !!p.university },
    { label: "Area and city", done: !!p.area && !!p.city },
    { label: "Street address", done: !!p.address },
    { label: "Map location", done: !!p.location },
    { label: "At least one room with one bed", done: p.rooms.length > 0 && p.bedsTotal > 0 },
    { label: `At least ${MIN_PHOTOS} photos`, done: p.photos.length >= MIN_PHOTOS },
];

export function SubmitStep({ property: p }: { property: PropertyDetails }) {
    const navigate = useNavigate();
    const { run, loading } = useMutation(propertyEndpoints.submit, "Sent for review");
    const list = checklistOf(p);
    const ready = list.every((item) => item.done);
    const canSubmit = p.status === "draft" || p.status === "rejected";

    const submit = async () => {
        if (await run(p._id)) navigate("/owner/properties");
    };

    return (
        <div className="space-y-4 max-w-xl">
            {p.status === "rejected" && p.rejectReason && <p className="card bg-red text-red-800 text-sm">Rejected: {p.rejectReason}</p>}
            <div className="card space-y-2">
                {list.map((item) => (
                    <div key={item.label} className="flex items-center gap-2 text-sm">
                        {item.done ? <CheckCircle2 size={18} className="text-teal" /> : <Circle size={18} className="text-slate-400" />}
                        {item.label}
                    </div>
                ))}
            </div>
            {canSubmit ? (
                <Button className="w-full" loading={loading} disabled={!ready} onClick={submit}>Submit for review</Button>
            ) : (
                <p className="card text-sm text-slate-600">This property is {p.status === "active" ? "live" : "under review"}. Your changes are saved.</p>
            )}
        </div>
    );
}
