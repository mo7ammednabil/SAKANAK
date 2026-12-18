import { ErrorState, Spinner, Avatar } from "../../../components/ui";
import { useGroup } from "../hooks/useGroup";
import { GroupCard } from "./GroupCard";
import { JoinRequests } from "./JoinRequests";

export function GroupDetailsView({ groupId }: { groupId: string }) {
    const { data, loading, error, reload, setData } = useGroup(groupId);
    if (loading && !data) return <Spinner />;
    if (error) return <ErrorState message={error} onRetry={reload} />;
    if (!data) return null;

    return (
        <div className="space-y-4">
            <GroupCard group={data} onChanged={setData} />
            <div className="card space-y-2">
                <b>Members</b>
                {data.members.map((m) => (
                    <div key={m._id} className="flex items-center gap-2"><Avatar name={m.fullName} image={m.image} size={32} />{m.fullName}{m._id === data.creatorId && <span className="text-xs text-slate-500">(creator)</span>}</div>
                ))}
            </div>
            {data.membership === "creator" && <JoinRequests group={data} onChanged={setData} />}
        </div>
    );
}
