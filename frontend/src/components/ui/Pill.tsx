const COLORS: Record<string, string> = {
    approved: "bg-mint text-teal", active: "bg-mint text-teal", available: "bg-mint text-teal", movedIn: "bg-mint text-teal",
    pending: "bg-amber text-amber-900", underReview: "bg-amber text-amber-900", draft: "bg-lb text-navy",
    rejected: "bg-red text-red-800", cancelled: "bg-red text-red-800",
    occupied: "bg-sel text-navy", movedOut: "bg-sel text-navy",
};

export function Pill({ status, label }: { status: string; label?: string }) {
    const text = label ?? status.replace(/([A-Z])/g, " $1").toLowerCase();
    return <span className={`text-xs px-2 py-1 rounded-full capitalize whitespace-nowrap ${COLORS[status] ?? "bg-lb"}`}>{text}</span>;
}
