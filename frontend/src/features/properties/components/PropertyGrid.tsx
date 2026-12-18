import { PropertyCard as Card } from "../../../types";
import { PropertyCard } from "./PropertyCard";

interface Props { items: Card[]; basePath: string; onFavoriteChange?: (id: string, isFavorite: boolean) => void; columns?: string }

export function PropertyGrid({ items, basePath, onFavoriteChange, columns = "sm:grid-cols-2 lg:grid-cols-3" }: Props) {
    return (
        <div className={`grid gap-4 ${columns}`}>
            {items.map((p) => (
                <PropertyCard key={p._id} property={p} to={`${basePath}/${p._id}`} {...(onFavoriteChange ? { onFavoriteChange } : {})} />
            ))}
        </div>
    );
}
