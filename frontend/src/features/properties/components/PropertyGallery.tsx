import { useState } from "react";
import { AuthImage } from "../../../components/shared/AuthImage";

export function PropertyGallery({ photos, title }: { photos: string[]; title: string }) {
    const [index, setIndex] = useState(0);
    if (!photos.length) return <div className="w-full h-64 rounded-2xl bg-sel flex items-center justify-center text-slate-500">No photos yet</div>;
    return (
        <div className="space-y-2">
            <AuthImage imageKey={photos[index]} alt={title} className="w-full h-64 md:h-80 object-cover rounded-2xl" />
            {photos.length > 1 && (
                <div className="flex gap-2 overflow-x-auto">
                    {photos.map((key, i) => (
                        <button key={key} onClick={() => setIndex(i)} className={`rounded-xl overflow-hidden border-2 ${i === index ? "border-navy" : "border-transparent"}`}>
                            <AuthImage imageKey={key} alt={`${title} ${i + 1}`} className="w-20 h-14 object-cover" />
                        </button>
                    ))}
                </div>
            )}
        </div>
    );
}
