import { Link } from "react-router-dom";
import { Group, MembershipState } from "../../../types";
import { Button } from "../../../components/ui";
import { money } from "../../../utils/format";
import { universityLabel } from "../../../utils/universities";
import { communityEndpoints } from "../../../services/endpoints";
import { useMutation } from "../../../hooks/useMutation";

const LABEL: Record<MembershipState, string> = { creator: "You created this", member: "Member", requested: "Request sent", full: "Full", none: "" };

export function GroupCard({ group, onChanged }: { group: Group; onChanged: (group: Group) => void }) {
    const join = useMutation(() => communityEndpoints.join(group._id), "Request sent");
    const leave = useMutation(() => communityEndpoints.leave(group._id));

    const doJoin = async () => {
        const result = await join.run();
        if (result) onChanged(result.data);
    };
    const doLeave = async () => {
        const result = await leave.run();
        if (result) onChanged(result.data);
    };

    return (
        <div className="card space-y-2">
            <div className="flex justify-between gap-2">
                <Link to={`/student/community/${group._id}`} className="font-semibold">{group.name}</Link>
                <b className="shrink-0">{money(group.rentPerPerson)}</b>
            </div>
            <div className="text-sm text-slate-500">{universityLabel(group.university)} • {group.area} • {group.members.length}/{group.maxMembers} members</div>
            {group.description && <p className="text-sm">{group.description}</p>}
            <div className="flex items-center gap-3">
                {group.membership === "none" && <Button className="py-2" loading={join.loading} onClick={doJoin}>Request to Join</Button>}
                {group.membership !== "none" && <span className="text-sm text-teal">{LABEL[group.membership]}</span>}
                {(group.membership === "member" || group.membership === "requested") && (
                    <Button variant="secondary" className="py-1" loading={leave.loading} onClick={doLeave}>{group.membership === "member" ? "Leave" : "Cancel request"}</Button>
                )}
            </div>
        </div>
    );
}
