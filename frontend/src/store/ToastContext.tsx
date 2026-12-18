import { createContext, ReactNode, useCallback, useContext, useMemo, useState } from "react";
import { CheckCircle2, Info, XCircle } from "lucide-react";

type ToastKind = "success" | "error" | "info";
interface ToastItem { id: number; kind: ToastKind; text: string }

interface ToastApi {
    success: (text: string) => void;
    error: (text: string) => void;
    info: (text: string) => void;
}

const ToastCtx = createContext<ToastApi | null>(null);

export function ToastProvider({ children }: { children: ReactNode }) {
    const [items, setItems] = useState<ToastItem[]>([]);

    const push = useCallback((kind: ToastKind, text: string) => {
        const id = Date.now() + Math.random();
        setItems((prev) => [...prev, { id, kind, text }]);
        setTimeout(() => setItems((prev) => prev.filter((item) => item.id !== id)), 4000);
    }, []);

    const api = useMemo<ToastApi>(
        () => ({
            success: (text) => push("success", text),
            error: (text) => push("error", text),
            info: (text) => push("info", text),
        }),
        [push]
    );

    const icon = { success: <CheckCircle2 size={18} />, error: <XCircle size={18} />, info: <Info size={18} /> };
    const color = { success: "bg-mint text-teal", error: "bg-red text-red-800", info: "bg-sel text-navy" };

    return (
        <ToastCtx.Provider value={api}>
            {children}
            <div className="fixed top-4 inset-x-0 z-50 flex flex-col items-center gap-2 px-4 pointer-events-none" role="status">
                {items.map((item) => (
                    <div key={item.id} className={`pointer-events-auto flex items-center gap-2 rounded-2xl px-4 py-3 shadow ${color[item.kind]}`}>
                        {icon[item.kind]}
                        <span className="text-sm">{item.text}</span>
                    </div>
                ))}
            </div>
        </ToastCtx.Provider>
    );
}

export const useToast = (): ToastApi => {
    const ctx = useContext(ToastCtx);
    if (!ctx) throw new Error("useToast must be used inside ToastProvider");
    return ctx;
};
