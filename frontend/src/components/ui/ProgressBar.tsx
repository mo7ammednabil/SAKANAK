export function ProgressBar({ value, max = 100 }: { value: number; max?: number }) {
    const percent = max ? Math.min(100, Math.max(0, (value / max) * 100)) : 0;
    return (
        <div className="h-3 bg-lb rounded-full overflow-hidden">
            <div className="h-3 bg-navy rounded-full" style={{ width: `${percent}%` }} />
        </div>
    );
}
