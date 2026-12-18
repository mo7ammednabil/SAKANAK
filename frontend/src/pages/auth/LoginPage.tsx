import { AuthLayout } from "../../components/shared/AuthLayout";
import { LoginForm } from "../../features/auth/components/LoginForm";

export const LoginPage = () => (
    <AuthLayout title="Welcome back">
        <LoginForm />
    </AuthLayout>
);
