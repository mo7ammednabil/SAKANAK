import { Building2, ClipboardList, Compass, Home, LayoutDashboard, Sparkles, ShieldCheck, User, Users, LucideIcon } from "lucide-react";
import { Role } from "../../types";

export interface NavItem { to: string; label: string; icon: LucideIcon; end?: boolean }

export const navFor = (role: Role): NavItem[] => {
    const root = `/${role}`;
    if (role === "student") {
        return [
            { to: root, label: "Home", icon: Home, end: true },
            { to: `${root}/explore`, label: "Explore", icon: Compass },
            { to: `${root}/assistant`, label: "Assistant", icon: Sparkles },
            { to: `${root}/community`, label: "Community", icon: Users },
            { to: `${root}/profile`, label: "Profile", icon: User },
        ];
    }
    if (role === "owner") {
        return [
            { to: root, label: "Dashboard", icon: LayoutDashboard, end: true },
            { to: `${root}/properties`, label: "Properties", icon: Building2 },
            { to: `${root}/requests`, label: "Requests", icon: ClipboardList },
            { to: `${root}/profile`, label: "Profile", icon: User },
        ];
    }
    return [
        { to: root, label: "Review queue", icon: ShieldCheck, end: true },
        { to: `${root}/profile`, label: "Profile", icon: User },
    ];
};
