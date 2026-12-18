import { CSSProperties, useEffect, useState } from "react";
import { requestBlob } from "../../services/api/client";
import { imagePath } from "../../utils/images";

// small cache so the same key is downloaded once per session
const cache = new Map<string, Promise<string>>();

const load = (key: string): Promise<string> => {
    let promise = cache.get(key);
    if (!promise) {
        promise = requestBlob(imagePath(key)).then(({ blob }) => URL.createObjectURL(blob));
        promise.catch(() => cache.delete(key));
        cache.set(key, promise);
    }
    return promise;
};

interface Props { imageKey: string | null | undefined; alt: string; className?: string; style?: CSSProperties }

// the image route needs the bearer token, so we fetch it as a blob instead of <img src="url">
export function AuthImage({ imageKey, alt, className = "", style }: Props) {
    const [src, setSrc] = useState<string | null>(null);
    const [failed, setFailed] = useState(false);

    useEffect(() => {
        let alive = true;
        setSrc(null);
        setFailed(false);
        if (!imageKey) return;
        load(imageKey)
            .then((url) => alive && setSrc(url))
            .catch(() => alive && setFailed(true));
        return () => {
            alive = false;
        };
    }, [imageKey]);

    if (!imageKey || failed || !src) {
        return <div className={`bg-sel ${className}`} style={style} aria-label={alt} />;
    }
    return <img src={src} alt={alt} className={className} style={style} />;
}
