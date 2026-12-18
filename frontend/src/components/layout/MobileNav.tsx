import { NavLink } from "react-router-dom";
import { NavItem } from "./navItems";
import { useT } from "../../store/LangContext";

export function MobileNav({ items }: { items: NavItem[] }) {
    const { t } = useT();
    return (
        <nav className="md:hidden fixed bottom-0 inset-x-0 bg-white border-t flex justify-around py-2 z-30">
            {items.map(({ to, label, icon: Icon, end }) => (
                <NavLink
                    key={to}
                    to={to}
                    end={!!end}
                    className={({ isActive }) => `flex flex-col items-center text-[11px] ${isActive ? "text-navy font-semibold" : "text-slate-500"}`}
                >
                    <Icon size={20} /> {t(label)}
                </NavLink>
            ))}
        </nav>
    );
}
