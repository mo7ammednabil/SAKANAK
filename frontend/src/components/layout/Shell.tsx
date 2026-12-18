import { Outlet } from "react-router-dom";
import { Sidebar } from "./Sidebar";
import { MobileNav } from "./MobileNav";
import { Header } from "./Header";
import { navFor } from "./navItems";
import { useUser } from "../../store/AuthContext";

export function Shell() {
    const user = useUser();
    const items = navFor(user.role);
    return (
        <div className="min-h-screen md:flex">
            <Sidebar items={items} />
            <div className="flex-1 pb-20 md:pb-0 min-w-0">
                <Header />
                <main className="max-w-5xl mx-auto px-4 pb-6"><Outlet /></main>
            </div>
            <MobileNav items={items} />
        </div>
    );
}
