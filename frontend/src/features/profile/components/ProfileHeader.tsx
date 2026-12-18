import { useRef } from "react";
import { BadgeCheck, Camera } from "lucide-react";
import { Profile } from "../../../types";
import { Avatar } from "../../../components/ui";
import { userEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";
import { useAuth } from "../../../store/AuthContext";
import { useToast } from "../../../store/ToastContext";

const MAX_SIZE = 5 * 1024 * 1024;

export function ProfileHeader({ profile, onChanged }: { profile: Profile; onChanged: () => void }) {
    const { patchUser } = useAuth();
    const toast = useToast();
    const picker = useRef<HTMLInputElement>(null);
    const upload = useMutation(userEndpoints.uploadImage, "Photo updated");

    const pick = async (file: File | undefined) => {
        if (picker.current) picker.current.value = "";
        if (!file) return;
        if (!file.type.startsWith("image/")) return toast.error("Choose an image");
        if (file.size > MAX_SIZE) return toast.error("The image is bigger than 5MB");
        const result = await upload.run(file);
        if (result) {
            patchUser({ image: result.data });
            onChanged();
        }
    };

    return (
        <div className="card flex items-center gap-4">
            <button className="relative" onClick={() => picker.current?.click()} aria-label="Change photo" disabled={upload.loading}>
                <Avatar name={profile.fullName} image={profile.image} size={72} />
                <span className="absolute bottom-0 end-0 bg-navy text-white rounded-full p-1"><Camera size={12} /></span>
            </button>
            <input ref={picker} type="file" accept="image/*" hidden onChange={(e) => pick(e.target.files?.[0])} />
            <div>
                <h1 className="text-xl font-bold flex items-center gap-1">{profile.fullName}{profile.isVerified && <BadgeCheck size={18} className="text-teal" />}</h1>
                <p className="text-slate-500 text-sm">{profile.email} • {profile.role}</p>
            </div>
        </div>
    );
}
