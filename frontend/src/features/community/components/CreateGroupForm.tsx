import { FormEvent, useState } from "react";
import { useNavigate } from "react-router-dom";
import { Button, Input, Select, Textarea } from "../../../components/ui";
import { UNIVERSITIES, University } from "../../../types";
import { communityEndpoints } from "../../../services/endpoints";
import { ApiError } from "../../../services/api/errors";
import { useMutation } from "../../../hooks/useMutation";
import { Errors } from "../../../utils/validators";
import { universityLabel } from "../../../utils/universities";

export function CreateGroupForm() {
    const navigate = useNavigate();
    const [form, setForm] = useState({ name: "", university: "cairo_univ" as University, area: "", description: "", rentPerPerson: 2000, maxMembers: 4 });
    const [errors, setErrors] = useState<Errors>({});
    const { run, loading } = useMutation(communityEndpoints.create, "Group created");

    const submit = async (e: FormEvent) => {
        e.preventDefault();
        const found: Errors = {};
        if (form.name.trim().length < 4) found.name = "Group name is too short";
        if (form.area.trim().length < 2) found.area = "Area is required";
        if (form.maxMembers < 2 || form.maxMembers > 8) found.maxMembers = "Members: 2–8";
        if (form.rentPerPerson < 300) found.rentPerPerson = "Enter a valid rent";
        setErrors(found);
        if (Object.keys(found).length) return;

        const result = await run({
            name: form.name.trim(), university: form.university, area: form.area.trim(),
            rentPerPerson: form.rentPerPerson, maxMembers: form.maxMembers,
            ...(form.description.trim() ? { description: form.description.trim() } : {}),
        });
        if (result) navigate(`/student/community/${result.data._id}`);
    };

    return (
        <form onSubmit={submit} className="space-y-3 max-w-xl">
            <Input label="Group name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} error={errors.name} />
            <Select label="University" value={form.university} onChange={(e) => setForm({ ...form, university: e.target.value as University })}>
                {UNIVERSITIES.map((u) => <option key={u} value={u}>{universityLabel(u)}</option>)}
            </Select>
            <Input label="Area" value={form.area} onChange={(e) => setForm({ ...form, area: e.target.value })} error={errors.area} />
            <Textarea label="Description" value={form.description} maxLength={500} onChange={(e) => setForm({ ...form, description: e.target.value })} />
            <Input label="Rent per person (EGP)" type="number" value={form.rentPerPerson} onChange={(e) => setForm({ ...form, rentPerPerson: Number(e.target.value) })} error={errors.rentPerPerson} />
            <Input label="Max members" type="number" value={form.maxMembers} onChange={(e) => setForm({ ...form, maxMembers: Number(e.target.value) })} error={errors.maxMembers} />
            <Button type="submit" loading={loading} className="w-full">Create</Button>
        </form>
    );
}

export const isCommunityError = (e: unknown) => e instanceof ApiError;
