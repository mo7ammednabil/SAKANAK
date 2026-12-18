import { Group } from "../../../types";
import { Avatar, Button } from "../../../components/ui";
import { communityEndpoints } from "../../../services/endpoints";
import { useToast } from "../../../store/ToastContext";
import { errorMessage } from "../../../services/api/errors";

export function JoinRequests({ group, onChanged }: { group: Group; onChanged: (group: Group) => void }) {
    const toast = useToast();
    const requests = group.requests ?? [];

    const decide = async (userId: string, accept: boolean) => {
        try {
            const { data } = accept ? await communityEndpoints.accept(group._id, userId) : await communityEndpoints.decline(group._id, userId);
            onChanged(data);
        } catch (e) {
            toast.error(errorMessage(e));
        }
    };

    return (
        <div className="card space-y-2">
            <b>Join requests</b>
            {!requests.length && <p className="text-sm text-slate-500">No pending requests.</p>}
            {requests.map((r) => (
                <div key={r._id} className="flex justify-between items-center gap-2">
                    <span className="flex items-center gap-2"><Avatar name={r.fullName} image={r.image} size={32} /> {r.fullName}</span>
                    <div className="flex gap-2">
                        <Button variant="secondary" className="py-2" onClick={() => decide(r._id, false)}>Decline</Button>
                        <Button className="py-2" disabled={group.isFull} onClick={() => decide(r._id, true)}>Accept</Button>
                    </div>
                </div>
            ))}
        </div>
    );
}
