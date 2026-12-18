import { ReactNode, useEffect } from "react";
import { X } from "lucide-react";

interface Props { open: boolean; onClose: () => void; title?: string; children: ReactNode; wide?: boolean }

export function Modal({ open, onClose, title, children, wide }: Props) {
    useEffect(() => {
        if (!open) return;
        const onKey = (e: KeyboardEvent) => e.key === "Escape" && onClose();
        window.addEventListener("keydown", onKey);
        return () => window.removeEventListener("keydown", onKey);
    }, [open, onClose]);

    if (!open) return null;
    return (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-40 p-4" onClick={onClose}>
            <div className={`card w-full max-h-[90vh] overflow-y-auto space-y-3 ${wide ? "max-w-xl" : "max-w-sm"}`} onClick={(e) => e.stopPropagation()}>
                <div className="flex justify-between items-center">
                    <h2 className="font-semibold text-lg">{title}</h2>
                    <button onClick={onClose} aria-label="Close"><X size={18} /></button>
                </div>
                {children}
            </div>
        </div>
    );
}
