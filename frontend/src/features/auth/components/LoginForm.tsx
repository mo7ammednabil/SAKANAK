import { FormEvent, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Button, Input } from "../../../components/ui";
import { useAuth } from "../../../store/AuthContext";
import { useT } from "../../../store/LangContext";
import { ApiError, errorMessage } from "../../../services/api/errors";

export function LoginForm() {
    const { login } = useAuth();
    const { t } = useT();
    const navigate = useNavigate();
    const [identifier, setIdentifier] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [needsConfirm, setNeedsConfirm] = useState(false);
    const [loading, setLoading] = useState(false);

    const submit = async (e: FormEvent) => {
        e.preventDefault();
        setError("");
        setNeedsConfirm(false);
        if (identifier.trim().length < 3 || !password) return setError("Enter your email or phone and your password");

        setLoading(true);
        try {
            const user = await login(identifier.trim(), password);
            navigate(`/${user.role}`, { replace: true });
        } catch (err) {
            setError(errorMessage(err));
            // 403 = the email is not confirmed yet
            if (err instanceof ApiError && err.status === 403) setNeedsConfirm(true);
        } finally {
            setLoading(false);
        }
    };

    return (
        <form onSubmit={submit} className="space-y-3">
            <Input placeholder="Email or phone" value={identifier} onChange={(e) => setIdentifier(e.target.value)} autoComplete="username" />
            <Input type="password" placeholder={t("Password")} value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" />
            {error && <p className="text-red-600 text-sm">{error}</p>}
            {needsConfirm && (
                <Link className="text-sm text-navy underline block" to={`/confirm-otp?email=${encodeURIComponent(identifier.trim())}`}>
                    Confirm your email
                </Link>
            )}
            <Link to="/forgot-password" className="text-sm text-navy block text-end">Forgot Password?</Link>
            <Button type="submit" loading={loading} className="w-full">{t("Log In")}</Button>
            <p className="text-center text-sm">
                No account? <Link className="font-semibold text-navy" to="/role-select">{t("Sign Up")}</Link>
            </p>
        </form>
    );
}
