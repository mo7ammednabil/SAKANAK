import { Link } from "react-router-dom";
import { AuthLayout } from "../../components/shared/AuthLayout";
import { ForgotForm } from "../../features/auth/components/ForgotForm";

export const ForgotPasswordPage = () => (
    <AuthLayout title="Reset Password">
        <ForgotForm />
        <Link to="/login" className="text-center text-navy text-sm">Back to Login</Link>
    </AuthLayout>
);
