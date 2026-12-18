import { useSearchParams } from "react-router-dom";
import { AuthLayout } from "../../components/shared/AuthLayout";
import { SignupForm } from "../../features/auth/components/SignupForm";

export function SignupPage() {
    const [params] = useSearchParams();
    const role = params.get("role") === "owner" ? "owner" : "student";
    return (
        <AuthLayout title="Create your account">
            <SignupForm role={role} />
        </AuthLayout>
    );
}
