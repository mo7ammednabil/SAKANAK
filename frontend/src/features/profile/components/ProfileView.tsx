import { ErrorState, Spinner } from "../../../components/ui";
import { useQuery } from "../../../hooks/useQuery";
import { userEndpoints } from "../../../services/endpoints";
import { useUser } from "../../../store/AuthContext";
import { ProfileHeader } from "./ProfileHeader";
import { ProfileForm } from "./ProfileForm";
import { ProfileActions } from "./ProfileActions";

export function ProfileView() {
    const user = useUser();
    const { data, loading, error, reload } = useQuery(async () => (await userEndpoints.profile()).data, []);

    if (loading && !data) return <Spinner />;
    if (error) return <ErrorState message={error} onRetry={reload} />;
    if (!data) return null;

    const stats = data.stats;
    return (
        <div className="space-y-4 max-w-lg">
            <ProfileHeader profile={data} onChanged={reload} />
            <div className="grid grid-cols-2 gap-3 text-center">
                {user.role === "student" && (<><div className="card"><b className="text-2xl">{stats.bookings ?? 0}</b><div className="text-xs text-slate-500">Bookings</div></div><div className="card"><b className="text-2xl">{stats.saved ?? 0}</b><div className="text-xs text-slate-500">Saved</div></div></>)}
                {user.role === "owner" && (<><div className="card"><b className="text-2xl">{stats.properties ?? 0}</b><div className="text-xs text-slate-500">Properties</div></div><div className="card"><b className="text-2xl">{stats.responseRate ?? "–"}{stats.responseRate != null && "%"}</b><div className="text-xs text-slate-500">Response rate</div></div></>)}
            </div>
            <ProfileForm profile={data} onSaved={reload} />
            <ProfileActions />
        </div>
    );
}
