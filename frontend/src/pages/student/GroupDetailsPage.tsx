import { useParams } from "react-router-dom";
import { GroupDetailsView } from "../../features/community/components/GroupDetailsView";
export function GroupDetailsPage() {
    const { id } = useParams();
    return id ? <GroupDetailsView key={id} groupId={id} /> : null;
}
