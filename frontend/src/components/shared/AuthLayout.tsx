import { ReactNode } from "react";
import logo from "../../assets/logo.png";

export const Logo = () => (
    <div className="mx-auto w-16 h-16 rounded-2xl bg-white shadow flex items-center justify-center p-2">
        <img src={logo} alt="SAKANAK logo" className="w-full h-full object-contain" />
    </div>
);

export function AuthLayout({ title, subtitle, children }: { title: string; subtitle?: string; children: ReactNode }) {
    return (
        <div className="min-h-screen max-w-md mx-auto p-6 flex flex-col justify-center gap-4">
            <Logo />
            <h1 className="text-2xl font-bold text-center">{title}</h1>
            {subtitle && <p className="text-center text-slate-600 text-sm">{subtitle}</p>}
            {children}
        </div>
    );
}
