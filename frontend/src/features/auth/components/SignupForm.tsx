import { FormEvent, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Button, Input } from "../../../components/ui";
import { authEndpoints } from "../../../services/endpoints";
import { ApiError, errorMessage } from "../../../services/api/errors";
import { useToast } from "../../../store/ToastContext";
import { Errors, clean, validateEmail, validateName, validatePassword, validatePhone } from "../../../utils/validators";

export function SignupForm({ role }: { role: "student" | "owner" }) {
    const navigate = useNavigate();
    const toast = useToast();
    const [form, setForm] = useState({ fullName: "", email: "", phone: "", password: "" });
    const [errors, setErrors] = useState<Errors>({});
    const [loading, setLoading] = useState(false);

    const set = (key: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) => setForm({ ...form, [key]: e.target.value });

    const submit = async (e: FormEvent) => {
        e.preventDefault();
        const found = clean({
            fullName: validateName(form.fullName),
            email: validateEmail(form.email),
            phone: validatePhone(form.phone),
            password: validatePassword(form.password),
        });
        setErrors(found);
        if (Object.keys(found).length) return;

        setLoading(true);
        try {
            await authEndpoints.signup({ role, fullName: form.fullName.trim(), email: form.email.trim().toLowerCase(), phone: form.phone.replace(/[\s-]/g, ""), password: form.password });
            toast.success("Account created, check your email for the code");
            navigate(`/confirm-otp?email=${encodeURIComponent(form.email.trim().toLowerCase())}`);
        } catch (err) {
            // the backend field errors (409 email/phone used, validation) are shown under the inputs
            if (err instanceof ApiError && Object.keys(err.fieldErrors).length) setErrors(err.fieldErrors);
            else toast.error(errorMessage(err));
        } finally {
            setLoading(false);
        }
    };

    return (
        <form onSubmit={submit} className="space-y-3">
            <Input placeholder="Full name" value={form.fullName} onChange={set("fullName")} error={errors.fullName} />
            <Input placeholder="Email" value={form.email} onChange={set("email")} error={errors.email} autoComplete="email" />
            <Input placeholder="Phone (01xxxxxxxxx)" value={form.phone} onChange={set("phone")} error={errors.phone} inputMode="tel" />
            <Input type="password" placeholder="Password" value={form.password} onChange={set("password")} error={errors.password} hint="8+ characters with uppercase, lowercase, a number and a symbol" autoComplete="new-password" />
            <Button type="submit" loading={loading} className="w-full">Create account as {role}</Button>
            <Link to="/login" className="text-center text-navy block text-sm">Back to Login</Link>
        </form>
    );
}
