import { Navigate, useSearchParams } from "react-router-dom";
import { AuthLayout } from "../../components/shared/AuthLayout";
import { OtpForm } from "../../features/auth/components/OtpForm";

export function ConfirmOtpPage() {
    const [params] = useSearchParams();
    const email = params.get("email");
    if (!email) return <Navigate to="/login" replace />;
    return (
        <AuthLayout title="Confirm your email" subtitle={`We sent a 6-digit code to ${email}`}>
            <OtpForm email={email} />
        </AuthLayout>
    );
}
