import { ReactNode } from "react";

export function PageHeader({ title, action }: { title: string; action?: ReactNode }) {
    return (
        <div className="flex justify-between items-center gap-3">
            <h1 className="text-2xl font-bold">{title}</h1>
            {action}
        </div>
    );
}
