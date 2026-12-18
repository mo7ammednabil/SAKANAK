import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { Logo } from "../../components/shared/AuthLayout";
import { useAuth } from "../../store/AuthContext";
import { useT } from "../../store/LangContext";

export function SplashPage() {
    const navigate = useNavigate();
    const { user } = useAuth();
    const { t } = useT();

    useEffect(() => {
        const id = setTimeout(() => navigate(user ? `/${user.role}` : "/onboarding", { replace: true }), 1000);
        return () => clearTimeout(id);
    }, [navigate, user]);

    return (
        <div className="min-h-screen flex flex-col items-center justify-center gap-3">
            <Logo />
            <h1 className="text-3xl font-bold text-dark">SAKANAK</h1>
            <p>{t("Trusted Student Housing in Egypt")}</p>
        </div>
    );
}
