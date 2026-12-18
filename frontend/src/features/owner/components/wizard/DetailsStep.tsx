import { useState } from "react";
import { AMENITIES, Amenity, GenderPolicy, HOUSE_RULES, HouseRule, PropertyDetails, UNIVERSITIES, University, UpdatePropertyInput } from "../../../../types";
import { Button, Input, Select, Textarea } from "../../../../components/ui";
import { propertyEndpoints } from "../../../../services/endpoints";
import { ApiError } from "../../../../services/api/errors";
import { useMutation } from "../../../../hooks/useMutation";
import { useToast } from "../../../../store/ToastContext";
import { Errors } from "../../../../utils/validators";
import { humanize } from "../../../../utils/format";
import { universityLabel } from "../../../../utils/universities";

interface Props { property: PropertyDetails; onSaved: () => void }

const toggle = <T,>(list: T[], item: T): T[] => (list.includes(item) ? list.filter((x) => x !== item) : [...list, item]);

export function DetailsStep({ property: p, onSaved }: Props) {
    const toast = useToast();
    const [form, setForm] = useState({
        description: p.description ?? "", university: (p.university ?? "") as University | "", area: p.area ?? "", city: p.city ?? "",
        distanceMinutes: p.distanceMinutes ?? 10, address: p.address ?? "", lat: p.location?.lat?.toString() ?? "", lng: p.location?.lng?.toString() ?? "",
        genderPolicy: p.genderPolicy as GenderPolicy, bathrooms: p.bathrooms, amenities: p.amenities as Amenity[], houseRules: p.houseRules as HouseRule[], quietHoursFrom: p.quietHoursFrom ?? "22:00",
    });
    const [errors, setErrors] = useState<Errors>({});
    const { run, loading } = useMutation((input: UpdatePropertyInput) => propertyEndpoints.update(p._id, input), "Details saved");

    const useMyLocation = () =>
        navigator.geolocation?.getCurrentPosition(
            (pos) => setForm((f) => ({ ...f, lat: pos.coords.latitude.toFixed(6), lng: pos.coords.longitude.toFixed(6) })),
            () => toast.error("Could not read your location")
        );

    const save = async () => {
        const found: Errors = {};
        if (!form.university) found.university = "Choose a university";
        if (form.area.trim().length < 2) found.area = "Area is required";
        if (form.city.trim().length < 2) found.city = "City is required";
        if (form.address.trim().length < 5) found.address = "Enter the street address (5+ characters)";
        const lat = Number(form.lat), lng = Number(form.lng);
        if (!form.lat || !form.lng || Number.isNaN(lat) || Number.isNaN(lng) || Math.abs(lat) > 90 || Math.abs(lng) > 180) found.lat = "Enter a valid latitude / longitude";
        setErrors(found);
        if (Object.keys(found).length) return;

        const input: UpdatePropertyInput = {
            university: form.university as University, area: form.area.trim(), city: form.city.trim(), address: form.address.trim(),
            distanceMinutes: form.distanceMinutes, location: { lat, lng }, genderPolicy: form.genderPolicy, bathrooms: form.bathrooms,
            amenities: form.amenities, houseRules: form.houseRules,
            ...(form.description.trim() ? { description: form.description.trim() } : {}),
            ...(form.houseRules.includes("quietHours") ? { quietHoursFrom: form.quietHoursFrom } : {}),
        };
        if (await run(input)) onSaved();
    };

    return (
        <div className="space-y-3 max-w-xl">
            <Textarea label="Description" value={form.description} maxLength={2000} onChange={(e) => setForm({ ...form, description: e.target.value })} />
            <Select label="University" value={form.university} error={errors.university} onChange={(e) => setForm({ ...form, university: e.target.value as University })}>
                <option value="">Choose...</option>
                {UNIVERSITIES.map((u) => <option key={u} value={u}>{universityLabel(u)}</option>)}
            </Select>
            <div className="grid grid-cols-2 gap-3">
                <Input label="Area" value={form.area} error={errors.area} onChange={(e) => setForm({ ...form, area: e.target.value })} />
                <Input label="City" value={form.city} error={errors.city} onChange={(e) => setForm({ ...form, city: e.target.value })} />
            </div>
            <Input label="Street address (shown only after approval)" value={form.address} error={errors.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
            <div className="grid grid-cols-2 gap-3">
                <Input label="Latitude" value={form.lat} error={errors.lat} onChange={(e) => setForm({ ...form, lat: e.target.value })} />
                <Input label="Longitude" value={form.lng} onChange={(e) => setForm({ ...form, lng: e.target.value })} />
            </div>
            <Button variant="secondary" onClick={useMyLocation}>Use my current location</Button>
            <div className="grid grid-cols-2 gap-3">
                <Input label="Minutes to campus" type="number" min={0} max={120} value={form.distanceMinutes} onChange={(e) => setForm({ ...form, distanceMinutes: Number(e.target.value) })} />
                <Input label="Bathrooms" type="number" min={0} max={10} value={form.bathrooms} onChange={(e) => setForm({ ...form, bathrooms: Number(e.target.value) })} />
            </div>
            <Select label="Who can book" value={form.genderPolicy} onChange={(e) => setForm({ ...form, genderPolicy: e.target.value as GenderPolicy })}>
                <option value="any">Anyone</option>
                <option value="male">Male students only</option>
                <option value="female">Female students only</option>
            </Select>
            <div className="space-y-2">
                <b className="text-sm">Amenities</b>
                <div className="flex gap-2 flex-wrap">
                    {AMENITIES.map((a) => <button key={a} type="button" onClick={() => setForm({ ...form, amenities: toggle(form.amenities, a) })} className={`text-sm px-3 py-1 rounded-full ${form.amenities.includes(a) ? "bg-navy text-white" : "bg-lb text-navy"}`}>{humanize(a)}</button>)}
                </div>
            </div>
            <div className="space-y-2">
                <b className="text-sm">House rules</b>
                <div className="flex gap-2 flex-wrap">
                    {HOUSE_RULES.map((r) => <button key={r} type="button" onClick={() => setForm({ ...form, houseRules: toggle(form.houseRules, r) })} className={`text-sm px-3 py-1 rounded-full ${form.houseRules.includes(r) ? "bg-navy text-white" : "bg-lb text-navy"}`}>{humanize(r)}</button>)}
                </div>
                {form.houseRules.includes("quietHours") && <Input label="Quiet hours start" type="time" value={form.quietHoursFrom} onChange={(e) => setForm({ ...form, quietHoursFrom: e.target.value })} />}
            </div>
            <Button className="w-full" loading={loading} onClick={save}>Save & continue</Button>
        </div>
    );
}

export const isApiError = (e: unknown): e is ApiError => e instanceof ApiError;
