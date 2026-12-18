import { FormEvent, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { Button, Input } from "../../../components/ui";
import { authEndpoints } from "../../../services/endpoints";
import { errorMessage } from "../../../services/api/errors";
import { useToast } from "../../../store/ToastContext";
import { validateOtp } from "../../../utils/validators";

const RESEND_WAIT_SECONDS = 30;

export function OtpForm({ email }: { email: string }) {
    const navigate = useNavigate();
    const toast = useToast();
    const [otp, setOtp] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);
    const [wait, setWait] = useState(RESEND_WAIT_SECONDS);

    // the resend button is locked for a moment, the backend enforces the real limits (3 sends / 30 min)
    useEffect(() => {
        if (wait <= 0) return;
        const id = setTimeout(() => setWait(wait - 1), 1000);
        return () => clearTimeout(id);
    }, [wait]);

    const confirm = async (e: FormEvent) => {
        e.preventDefault();
        const problem = validateOtp(otp);
        setError(problem ?? "");
        if (problem) return;
        setLoading(true);
        try {
            await authEndpoints.confirmOtp(email, otp);
            toast.success("Email confirmed, you can log in now");
            navigate("/login");
        } catch (err) {
            setError(errorMessage(err));
        } finally {
            setLoading(false);
        }
    };

    const resend = async () => {
        try {
            await authEndpoints.resendOtp(email);
            toast.success("A new code was sent");
            setWait(RESEND_WAIT_SECONDS);
        } catch (err) {
            toast.error(errorMessage(err));
        }
    };

    return (
        <form onSubmit={confirm} className="space-y-3">
            <Input placeholder="6-digit code" value={otp} onChange={(e) => setOtp(e.target.value.replace(/\D/g, "").slice(0, 6))} inputMode="numeric" error={error} className="text-center tracking-[0.5em] text-lg" />
            <Button type="submit" loading={loading} className="w-full">Confirm</Button>
            <Button type="button" variant="secondary" className="w-full" disabled={wait > 0} onClick={resend}>
                {wait > 0 ? `Resend code in ${wait}s` : "Resend code"}
            </Button>
        </form>
    );
}
