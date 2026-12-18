import { useState } from "react";
import { Link } from "react-router-dom";
import { EmptyState, ErrorState, Pagination, Spinner } from "../../../components/ui";
import { PageHeader } from "../../../components/shared/PageHeader";
import { UNIVERSITIES, University } from "../../../types";
import { useDebounce } from "../../../hooks/useDebounce";
import { universityLabel } from "../../../utils/universities";
import { useGroups } from "../hooks/useGroup";
import { GroupCard } from "./GroupCard";

export function CommunityView() {
    const [search, setSearch] = useState("");
    const [university, setUniversity] = useState<University | "">("");
    const debounced = useDebounce(search, 300);
    const { data, loading, error, reload, setData, setPage } = useGroups(debounced, university);

    return (
        <div className="space-y-4">
            <PageHeader title="Community" action={<Link to="/student/community/new" className="btn">+ Create Group</Link>} />
            <div className="flex gap-2 flex-wrap">
                <input className="inp flex-1 min-w-48" placeholder="Search by name, area or vibe..." value={search} onChange={(e) => setSearch(e.target.value)} />
                <select className="inp w-auto max-w-56" value={university} onChange={(e) => setUniversity(e.target.value as University | "")}>
                    <option value="">Any university</option>
                    {UNIVERSITIES.map((u) => <option key={u} value={u}>{universityLabel(u)}</option>)}
                </select>
            </div>
            {loading && !data && <Spinner />}
            {error && <ErrorState message={error} onRetry={reload} />}
            {data && !data.data.length && <EmptyState text="No groups found." />}
            <div className="grid md:grid-cols-2 gap-4">
                {data?.data.map((g) => (
                    <GroupCard key={g._id} group={g} onChanged={(updated) => setData((prev) => (prev ? { ...prev, data: prev.data.map((x) => (x._id === updated._id ? updated : x)) } : prev))} />
                ))}
            </div>
            <Pagination info={data?.dataInfo} onPage={setPage} />
        </div>
    );
}
