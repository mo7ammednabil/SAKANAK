import { AuthImage } from "./AuthImage";

export function PropertyCover({ photo, alt, className = "h-44 w-full object-cover" }: { photo: string | null | undefined; alt: string; className?: string }) {
    if (!photo) return <div className={`bg-sel flex items-center justify-center text-slate-500 text-sm ${className}`}>No photo</div>;
    return <AuthImage imageKey={photo} alt={alt} className={className} />;
}
