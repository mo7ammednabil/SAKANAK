import { useState } from "react";
import { Gender, Profile, UNIVERSITIES, University, UpdateProfileInput } from "../../../types";
import { Button, Input, Select } from "../../../components/ui";
import { ApiError } from "../../../services/api/errors";
import { userEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";
import { useAuth } from "../../../store/AuthContext";
import { Errors, validateName, validatePhone } from "../../../utils/validators";
import { universityLabel } from "../../../utils/universities";

// sends only the fields that changed (the backend rejects an empty body)
export function ProfileForm({ profile, onSaved }: { profile: Profile; onSaved: () => void }) {
    const { patchUser } = useAuth();
    const [form, setForm] = useState({
        fullName: profile.fullName, phone: profile.phone ?? "", gender: (profile.gender ?? "") as Gender | "",
        university: (profile.university ?? "") as University | "", faculty: profile.faculty ?? "", studentId: profile.studentId ?? "",
    });
    const [errors, setErrors] = useState<Errors>({});
    const { run, loading } = useMutation(userEndpoints.updateProfile, "Profile saved");
    const isStudent = profile.role === "student";

    const save = async () => {
        const found: Errors = {};
        const nameError = validateName(form.fullName);
        if (nameError) found.fullName = nameError;
        if (form.phone && form.phone !== profile.phone) {
            const phoneError = validatePhone(form.phone);
            if (phoneError) found.phone = phoneError;
        }
        setErrors(found);
        if (Object.keys(found).length) return;

        const diff: UpdateProfileInput = {};
        if (form.fullName.trim() !== profile.fullName) diff.fullName = form.fullName.trim();
        if (form.phone && form.phone !== profile.phone) diff.phone = form.phone.replace(/[\s-]/g, "");
        if (form.gender && form.gender !== profile.gender) diff.gender = form.gender;
        if (isStudent) {
            if (form.university && form.university !== profile.university) diff.university = form.university;
            if (form.faculty.trim() && form.faculty.trim() !== profile.faculty) diff.faculty = form.faculty.trim();
            if (form.studentId.trim() && form.studentId.trim() !== profile.studentId) diff.studentId = form.studentId.trim();
        }
        if (!Object.keys(diff).length) return;

        const result = await run(diff);
        if (result) {
            patchUser({ fullName: result.data.fullName });
            onSaved();
        }
    };

    return (
        <div className="card space-y-3">
            <Input label="Full name" value={form.fullName} error={errors.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
            <Input label="Phone" value={form.phone} error={errors.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
            <Select label="Gender" value={form.gender} onChange={(e) => setForm({ ...form, gender: e.target.value as Gender })}>
                <option value="">Not set</option>
                <option value="male">Male</option>
                <option value="female">Female</option>
            </Select>
            {isStudent && (
                <>
                    <Select label="University" value={form.university} onChange={(e) => setForm({ ...form, university: e.target.value as University })}>
                        <option value="">Not set</option>
                        {UNIVERSITIES.map((u) => <option key={u} value={u}>{universityLabel(u)}</option>)}
                    </Select>
                    <Input label="Faculty" value={form.faculty} onChange={(e) => setForm({ ...form, faculty: e.target.value })} />
                    <Input label="Student ID" value={form.studentId} onChange={(e) => setForm({ ...form, studentId: e.target.value })} hint="Changing the university or the ID needs verification again" />
                </>
            )}
            <Button className="w-full" loading={loading} onClick={save}>Save</Button>
        </div>
    );
}

export const profileApiError = (e: unknown) => e instanceof ApiError;
