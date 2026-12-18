import { useRef } from "react";
import { ImagePlus, Trash2 } from "lucide-react";
import { PropertyDetails } from "../../../../types";
import { Button } from "../../../../components/ui";
import { AuthImage } from "../../../../components/shared/AuthImage";
import { propertyEndpoints } from "../../../../services/endpoints";
import { useMutation } from "../../../../hooks/useMutation";
import { useToast } from "../../../../store/ToastContext";

const MAX_PHOTOS = 10;
export const MIN_PHOTOS = 3;
const MAX_SIZE = 5 * 1024 * 1024;

interface Props { property: PropertyDetails; onChanged: () => void; onNext: () => void }

export function PhotosStep({ property: p, onChanged, onNext }: Props) {
    const toast = useToast();
    const picker = useRef<HTMLInputElement>(null);
    const upload = useMutation((files: File[]) => propertyEndpoints.uploadPhotos(p._id, files), "Photos uploaded");
    const remove = useMutation((key: string) => propertyEndpoints.deletePhotos(p._id, [key]), "Photo removed");

    const pick = async (list: FileList | null) => {
        if (!list?.length) return;
        const room = MAX_PHOTOS - p.photos.length;
        const files = Array.from(list).filter((f) => {
            if (!f.type.startsWith("image/")) { toast.error(`${f.name} is not an image`); return false; }
            if (f.size > MAX_SIZE) { toast.error(`${f.name} is bigger than 5MB`); return false; }
            return true;
        }).slice(0, room);
        if (picker.current) picker.current.value = "";
        if (files.length && (await upload.run(files))) onChanged();
    };

    return (
        <div className="space-y-4 max-w-xl">
            <p className="text-sm text-slate-600">{p.photos.length}/{MAX_PHOTOS} photos. At least {MIN_PHOTOS} are needed to submit. The first one is the cover.</p>
            <div className="grid grid-cols-3 gap-2">
                {p.photos.map((key, i) => (
                    <div key={key} className="relative">
                        <AuthImage imageKey={key} alt={`Photo ${i + 1}`} className="w-full h-24 object-cover rounded-xl" />
                        {i === 0 && <span className="absolute bottom-1 start-1 text-[10px] bg-navy text-white px-2 rounded-full">Cover</span>}
                        <button aria-label="Delete photo" disabled={remove.loading} onClick={async () => (await remove.run(key)) && onChanged()} className="absolute top-1 end-1 bg-white rounded-full p-1"><Trash2 size={12} /></button>
                    </div>
                ))}
            </div>
            <input ref={picker} type="file" accept="image/*" multiple hidden onChange={(e) => pick(e.target.files)} />
            <Button variant="secondary" className="w-full" loading={upload.loading} disabled={p.photos.length >= MAX_PHOTOS} onClick={() => picker.current?.click()}><ImagePlus size={16} /> Add photos</Button>
            <Button className="w-full" disabled={p.photos.length < MIN_PHOTOS} onClick={onNext}>Continue</Button>
        </div>
    );
}
