import { NavLink } from "react-router-dom";
import { NavItem } from "./navItems";
import { useT } from "../../store/LangContext";
import logo from "../../assets/logo.png";

export function Sidebar({ items }: { items: NavItem[] }) {
    const { t } = useT();
    return (
        <aside className="hidden md:flex w-60 flex-col gap-1 bg-white p-4 border-e border-sel sticky top-0 h-screen">
            <div className="flex items-center gap-2.5 mb-6 px-1">
                <img src={logo} alt="SAKANAK" className="w-8 h-8 object-contain" />
                <span className="text-xl font-bold text-navy">SAKANAK</span>
            </div>
            {items.map(({ to, label, icon: Icon, end }) => (
                <NavLink
                    key={to}
                    to={to}
                    end={!!end}
                    className={({ isActive }) => `flex gap-3 items-center rounded-xl px-3 py-2 ${isActive ? "bg-sel text-navy font-semibold" : "text-slate-600"}`}
                >
                    <Icon size={18} /> {t(label)}
                </NavLink>
            ))}
        </aside>
    );
}
