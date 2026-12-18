import { ReactNode } from "react";

export function EmptyState({ text, action }: { text: string; action?: ReactNode }) {
    return (
        <div className="card text-center text-slate-500 space-y-3 py-8">
            <p>{text}</p>
            {action}
        </div>
    );
}
