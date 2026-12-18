import { Star } from "lucide-react";

interface Props { value: number; onChange?: (value: number) => void; size?: number }

export function StarRating({ value, onChange, size = 16 }: Props) {
    return (
        <span className="inline-flex gap-0.5">
            {[1, 2, 3, 4, 5].map((n) => {
                const filled = n <= Math.round(value);
                const star = <Star size={size} className={filled ? "text-amber-500" : "text-slate-300"} fill={filled ? "currentColor" : "none"} />;
                return onChange ? (
                    <button key={n} type="button" onClick={() => onChange(n)} aria-label={`${n} stars`}>{star}</button>
                ) : (
                    <span key={n}>{star}</span>
                );
            })}
        </span>
    );
}
