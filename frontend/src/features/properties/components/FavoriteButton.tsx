import { Heart } from "lucide-react";
import { useFavoriteToggle } from "../hooks/useFavoriteToggle";

interface Props { propertyId: string; initial: boolean; onChange?: (isFavorite: boolean) => void }

export function FavoriteButton({ propertyId, initial, onChange }: Props) {
    const { isFavorite, toggle, busy } = useFavoriteToggle(propertyId, initial, onChange);
    return (
        <button
            onClick={toggle}
            disabled={busy}
            aria-label={isFavorite ? "Remove from saved" : "Save property"}
            className="absolute top-3 end-3 bg-white rounded-full p-2 shadow"
        >
            <Heart size={18} fill={isFavorite ? "#163A58" : "none"} />
        </button>
    );
}
