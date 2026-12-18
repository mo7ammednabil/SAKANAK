export const money = (value: number): string => `${value.toLocaleString("en-US")} EGP`;

export const formatDate = (iso: string): string =>
    new Date(iso).toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" });

export const formatTime = (iso: string): string =>
    new Date(iso).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });

export const timeAgo = (iso: string): string => {
    const seconds = Math.max(0, Math.floor((Date.now() - new Date(iso).getTime()) / 1000));
    if (seconds < 60) return "just now";
    const minutes = Math.floor(seconds / 60);
    if (minutes < 60) return `${minutes}m ago`;
    const hours = Math.floor(minutes / 60);
    if (hours < 24) return `${hours}h ago`;
    const days = Math.floor(hours / 24);
    if (days < 7) return `${days}d ago`;
    return formatDate(iso);
};

export const initials = (name: string): string =>
    name
        .split(" ")
        .filter(Boolean)
        .slice(0, 2)
        .map((part) => part[0]?.toUpperCase() ?? "")
        .join("");

// "washingMachine" -> "Washing machine"
export const humanize = (value: string): string => {
    const spaced = value.replace(/([A-Z])/g, " $1").toLowerCase();
    return spaced.charAt(0).toUpperCase() + spaced.slice(1);
};

export const todayISO = (): string => new Date().toISOString().slice(0, 10);

export const fileSize = (bytes: number): string =>
    bytes < 1024 ? `${bytes} B` : bytes < 1024 * 1024 ? `${(bytes / 1024).toFixed(0)} KB` : `${(bytes / 1024 / 1024).toFixed(1)} MB`;
