import { useNavigate, Link } from "react-router-dom";
import { Button } from "../../../components/ui";
import { useAuth } from "../../../store/AuthContext";
import { useT } from "../../../store/LangContext";
import { useMutation } from "../../../hooks/useMutation";

// language, switch role and logout
export function ProfileActions() {
    const { user, logout, switchRole } = useAuth();
    const { lang, setLang, t } = useT();
    const navigate = useNavigate();
    const swap = useMutation(switchRole);

    if (!user) return null;
    const canSwitch = user.role !== "admin";

    const doSwitch = async () => {
        const role = await swap.run();
        if (role) navigate(`/${role}`, { replace: true });
    };

    return (
        <div className="space-y-3">
            <div className="card flex justify-between items-center">
                {t("Language")}
                <div className="flex gap-2">
                    <Button variant={lang === "en" ? "primary" : "secondary"} className="py-1" onClick={() => setLang("en")}>EN</Button>
                    <Button variant={lang === "ar" ? "primary" : "secondary"} className="py-1" onClick={() => setLang("ar")}>عربي</Button>
                </div>
            </div>
            {user.role === "student" && (
                <>
                    <Link to="/student/bookings" className="card block">{t("Bookings")}</Link>
                    <Link to="/student/favorites" className="card block">{t("Favorites")}</Link>
                </>
            )}
            {canSwitch && (
                <Button className="w-full justify-start font-bold" loading={swap.loading} onClick={doSwitch}>
                    {t("Switch Role")} → {user.role === "student" ? "Owner" : "Student"}
                </Button>
            )}
            <Button variant="secondary" className="w-full justify-start" onClick={async () => { await logout(); navigate("/login", { replace: true }); }}>{t("Log Out")}</Button>
        </div>
    );
}
