import { initials } from "../../utils/format";
import { AuthImage } from "../shared/AuthImage";

export function Avatar({ name, image, size = 40 }: { name: string; image?: string | null | undefined; size?: number }) {
    const style = { width: size, height: size };
    if (image) return <AuthImage imageKey={image} alt={name} className="rounded-full object-cover shrink-0" style={style} />;
    return (
        <span className="rounded-full bg-sel text-navy font-semibold flex items-center justify-center shrink-0" style={{ ...style, fontSize: size / 2.6 }}>
            {initials(name)}
        </span>
    );
}
