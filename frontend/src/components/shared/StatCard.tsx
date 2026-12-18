export function StatCard({ value, label }: { value: string | number; label: string }) {
    return (
        <div className="card">
            <div className="text-3xl font-bold">{value}</div>
            <div className="text-sm text-slate-600">{label}</div>
        </div>
    );
}
