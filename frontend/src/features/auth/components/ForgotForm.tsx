import { FormEvent, useState } from "react";
import { useNavigate } from "react-router-dom";
import { Button, Input } from "../../../components/ui";
import { authEndpoints } from "../../../services/endpoints";
import { ApiError, errorMessage } from "../../../services/api/errors";
import { useToast } from "../../../store/ToastContext";
import { Errors, clean, validateEmail, validateOtp, validatePassword } from "../../../utils/validators";

// two steps: 1) ask for the code, 2) send code + the new password
export function ForgotForm() {
    const navigate = useNavigate();
    const toast = useToast();
    const [step, setStep] = useState<1 | 2>(1);
    const [email, setEmail] = useState("");
    const [otp, setOtp] = useState("");
    const [password, setPassword] = useState("");
    const [errors, setErrors] = useState<Errors>({});
    const [loading, setLoading] = useState(false);

    const sendCode = async (e: FormEvent) => {
        e.preventDefault();
        const found = clean({ email: validateEmail(email) });
        setErrors(found);
        if (Object.keys(found).length) return;
        setLoading(true);
        try {
            // the backend answers the same way for unknown emails, so we show the same message
            await authEndpoints.forgotSendOtp(email.trim().toLowerCase());
            toast.info("If the email is registered, a code was sent");
            setStep(2);
        } catch (err) {
            toast.error(errorMessage(err));
        } finally {
            setLoading(false);
        }
    };

    const reset = async (e: FormEvent) => {
        e.preventDefault();
        const found = clean({ otp: validateOtp(otp), password: validatePassword(password) });
        setErrors(found);
        if (Object.keys(found).length) return;
        setLoading(true);
        try {
            await authEndpoints.resetPassword(email.trim().toLowerCase(), otp, password);
            toast.success("Password updated, log in with the new one");
            navigate("/login");
        } catch (err) {
            if (err instanceof ApiError && Object.keys(err.fieldErrors).length) setErrors(err.fieldErrors);
            else toast.error(errorMessage(err));
        } finally {
            setLoading(false);
        }
    };

    if (step === 1) {
        return (
            <form onSubmit={sendCode} className="space-y-3">
                <Input placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} error={errors.email} />
                <Button type="submit" loading={loading} className="w-full">Send Reset Code</Button>
            </form>
        );
    }
    return (
        <form onSubmit={reset} className="space-y-3">
            <Input placeholder="6-digit code" value={otp} onChange={(e) => setOtp(e.target.value.replace(/\D/g, "").slice(0, 6))} error={errors.otp ?? errors.newPassword} inputMode="numeric" />
            <Input type="password" placeholder="New password" value={password} onChange={(e) => setPassword(e.target.value)} error={errors.password} autoComplete="new-password" />
            <Button type="submit" loading={loading} className="w-full">Update password</Button>
        </form>
    );
}
